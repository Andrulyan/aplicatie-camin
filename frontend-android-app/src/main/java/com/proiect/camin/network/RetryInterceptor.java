package com.proiect.camin.network;

import android.util.Log;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

public class RetryInterceptor implements Interceptor {
    private static final String TAG = "RetryInterceptor";
    private static final int MAX_RETRY_COUNT = 3;
    private static final int RETRY_DELAY_MS = 1000;

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        Response response = null;
        IOException lastException = null;
        
        for (int attempt = 0; attempt < MAX_RETRY_COUNT; attempt++) {
            try {
                // Add retry attempt header for debugging
                if (attempt > 0) {
                    request = request.newBuilder()
                            .addHeader("X-Retry-Attempt", String.valueOf(attempt))
                            .build();
                }
                
                response = chain.proceed(request);
                
                // If response is successful or client error (4xx), don't retry
                if (response.isSuccessful() || (response.code() >= 400 && response.code() < 500)) {
                    return response;
                }
                
                // Server errors (5xx) - retry
                if (attempt < MAX_RETRY_COUNT - 1) {
                    Log.w(TAG, String.format("Request failed with code %d, retrying... (attempt %d/%d)", 
                            response.code(), attempt + 1, MAX_RETRY_COUNT));
                    response.close(); // Close the response to free resources
                    
                    // Wait before retry with exponential backoff
                    try {
                        Thread.sleep(RETRY_DELAY_MS * (attempt + 1));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new IOException("Retry interrupted", e);
                    }
                } else {
                    Log.e(TAG, String.format("Request failed after %d attempts with code %d", 
                            MAX_RETRY_COUNT, response.code()));
                    return response;
                }
                
            } catch (IOException e) {
                lastException = e;
                
                // Only retry for certain types of exceptions
                if (shouldRetry(e) && attempt < MAX_RETRY_COUNT - 1) {
                    Log.w(TAG, String.format("Network error, retrying... (attempt %d/%d): %s", 
                            attempt + 1, MAX_RETRY_COUNT, e.getMessage()));
                    
                    // Wait before retry
                    try {
                        Thread.sleep(RETRY_DELAY_MS * (attempt + 1));
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new IOException("Retry interrupted", ie);
                    }
                } else {
                    Log.e(TAG, String.format("Request failed after %d attempts", MAX_RETRY_COUNT), e);
                    throw e;
                }
            }
        }
        
        // This should not be reached, but throw the last exception if it happens
        if (lastException != null) {
            throw lastException;
        }
        
        return response;
    }

    private boolean shouldRetry(IOException e) {
        // Retry for network timeouts and connection issues
        return e instanceof SocketTimeoutException ||
               e instanceof UnknownHostException ||
               e.getMessage() != null && (
                   e.getMessage().contains("timeout") ||
                   e.getMessage().contains("connection") ||
                   e.getMessage().contains("network")
               );
    }
}
