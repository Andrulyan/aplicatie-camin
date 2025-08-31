package com.proiect.camin.network;

import android.content.Context;
import android.util.Log;
import com.proiect.camin.data.TokenStore;
import com.proiect.camin.model.dto.TokenRes;
import okhttp3.Authenticator;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.Route;
import retrofit2.Call;
import java.io.IOException;
import java.util.concurrent.locks.ReentrantLock;

public class TokenAuthenticator implements Authenticator {
    private static final String TAG = "TokenAuthenticator";
    private final TokenStore tokenStore;
    private final AuthApi authApi;
    private final ReentrantLock refreshLock = new ReentrantLock();
    
    public TokenAuthenticator(Context context, AuthApi authApi) {
        this.tokenStore = TokenStore.getInstance(context);
        this.authApi = authApi;
    }
    
    @Override
    public Request authenticate(Route route, Response response) throws IOException {
        Log.d(TAG, "Authentication challenge received. Response code: " + response.code());
        
        // Check if this is a 401 Unauthorized response
        if (response.code() != 401) {
            Log.d(TAG, "Not a 401 response, not handling");
            return null;
        }
        
        // Check if we already tried to authenticate this request
        if (responseCount(response) >= 2) {
            Log.d(TAG, "Already tried to authenticate this request twice, giving up");
            return null;
        }
        
        // Get current tokens
        String currentAccessToken = tokenStore.getAccessToken();
        String refreshToken = tokenStore.getRefreshToken();
        
        if (refreshToken == null) {
            Log.d(TAG, "No refresh token available, cannot refresh");
            return null;
        }
        
        // Use lock to ensure only one thread tries to refresh at a time (single-flight)
        refreshLock.lock();
        try {
            // Check if another thread already refreshed the token
            String newAccessToken = tokenStore.getAccessToken();
            if (newAccessToken != null && !newAccessToken.equals(currentAccessToken)) {
                Log.d(TAG, "Token was already refreshed by another thread");
                return buildRequestWithNewToken(response.request(), newAccessToken);
            }
            
            // Try to refresh the token
            Log.d(TAG, "Attempting to refresh token");
            TokenRes tokenResponse = refreshToken();
            
            if (tokenResponse != null && tokenResponse.getAccessToken() != null) {
                Log.d(TAG, "Token refresh successful");
                // Save new tokens
                tokenStore.saveTokens(tokenResponse.getAccessToken(), tokenResponse.getRefreshToken());
                
                // Return the request with the new token
                return buildRequestWithNewToken(response.request(), tokenResponse.getAccessToken());
            } else {
                Log.e(TAG, "Token refresh failed");
                // Clear tokens and return null to stop retrying
                tokenStore.clearAll();
                return null;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error during token refresh", e);
            // Clear tokens on error
            tokenStore.clearAll();
            return null;
        } finally {
            refreshLock.unlock();
        }
    }
    
    private Request buildRequestWithNewToken(Request originalRequest, String newToken) {
        return originalRequest.newBuilder()
                .header("Authorization", "Bearer " + newToken)
                .build();
    }
    
    private TokenRes refreshToken() throws IOException {
        try {
            Call<TokenRes> call = authApi.refresh();
            retrofit2.Response<TokenRes> response = call.execute();
            
            if (response.isSuccessful() && response.body() != null) {
                return response.body();
            } else {
                Log.e(TAG, "Refresh token call failed: " + response.code() + " " + response.message());
                return null;
            }
        } catch (IOException e) {
            Log.e(TAG, "Network error during token refresh", e);
            throw e;
        }
    }
    
    private int responseCount(Response response) {
        int result = 1;
        while ((response = response.priorResponse()) != null) {
            result++;
        }
        return result;
    }
}
