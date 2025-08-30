package com.proiect.camin.network;

import android.content.Context;
import com.proiect.camin.data.TokenStore;
import java.io.IOException;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthInterceptor implements Interceptor {
    private final TokenStore tokenStore;
    
    public AuthInterceptor(Context context) {
        this.tokenStore = TokenStore.getInstance(context);
    }
    
    @Override
    public Response intercept(Chain chain) throws IOException {
        Request originalRequest = chain.request();
        
        String token = tokenStore.getAccessToken();
        if (token != null) {
            Request authenticatedRequest = originalRequest.newBuilder()
                .header("Authorization", "Bearer " + token)
                .build();
            return chain.proceed(authenticatedRequest);
        }
        
        return chain.proceed(originalRequest);
    }
}
