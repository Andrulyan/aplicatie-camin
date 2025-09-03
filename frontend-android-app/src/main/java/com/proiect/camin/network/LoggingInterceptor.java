package com.proiect.camin.network;

import android.util.Log;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.Buffer;
import java.io.IOException;

public class LoggingInterceptor implements Interceptor {
    private static final String TAG = "HTTP_LOG";

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        long startTime = System.currentTimeMillis();

        // Log request
        String requestBody = getRequestBody(request);
        Log.d(TAG, String.format("Request: %s %s", request.method(), request.url()));
        Log.d(TAG, String.format("Headers: %s", sanitizeHeaders(request.headers().toString())));
        if (requestBody != null && !requestBody.isEmpty()) {
            Log.d(TAG, String.format("Body: %s", sanitizeRequestBody(requestBody)));
        }

        // Execute request
        Response response = chain.proceed(request);
        long endTime = System.currentTimeMillis();

        // Log response
        String responseBodyString = null;
        if (response.body() != null) {
            ResponseBody responseBody = response.body();
            String contentType = responseBody.contentType() != null ? responseBody.contentType().toString() : "";
            
            // Only log body for JSON responses to avoid binary data
            if (contentType.contains("json")) {
                responseBodyString = responseBody.string();
                // Recreate response with new body since we consumed it
                response = response.newBuilder()
                        .body(ResponseBody.create(responseBody.contentType(), responseBodyString))
                        .build();
            }
        }

        Log.d(TAG, String.format("Response: %d %s (took %dms)", 
                response.code(), response.message(), (endTime - startTime)));
        
        if (responseBodyString != null) {
            Log.d(TAG, String.format("Response Body: %s", sanitizeResponseBody(responseBodyString)));
        }

        return response;
    }

    private String getRequestBody(Request request) {
        try {
            if (request.body() == null) return null;
            
            Buffer buffer = new Buffer();
            request.body().writeTo(buffer);
            return buffer.readUtf8();
        } catch (Exception e) {
            Log.w(TAG, "Failed to read request body", e);
            return null;
        }
    }

    private String sanitizeHeaders(String headers) {
        // Redact Authorization headers and other sensitive headers
        return headers.replaceAll("(?i)authorization:.*", "Authorization: [REDACTED]")
                     .replaceAll("(?i)x-api-key:.*", "X-API-Key: [REDACTED]")
                     .replaceAll("(?i)cookie:.*", "Cookie: [REDACTED]");
    }

    private String sanitizeRequestBody(String body) {
        // Redact sensitive fields in request body
        return body.replaceAll("\"password\"\\s*:\\s*\"[^\"]*\"", "\"password\":\"[REDACTED]\"")
                  .replaceAll("\"token\"\\s*:\\s*\"[^\"]*\"", "\"token\":\"[REDACTED]\"")
                  .replaceAll("\"refreshToken\"\\s*:\\s*\"[^\"]*\"", "\"refreshToken\":\"[REDACTED]\"")
                  .replaceAll("\"accessToken\"\\s*:\\s*\"[^\"]*\"", "\"accessToken\":\"[REDACTED]\"");
    }

    private String sanitizeResponseBody(String body) {
        // Redact sensitive fields in response body
        return body.replaceAll("\"accessToken\"\\s*:\\s*\"[^\"]*\"", "\"accessToken\":\"[REDACTED]\"")
                  .replaceAll("\"refreshToken\"\\s*:\\s*\"[^\"]*\"", "\"refreshToken\":\"[REDACTED]\"")
                  .replaceAll("\"token\"\\s*:\\s*\"[^\"]*\"", "\"token\":\"[REDACTED]\"");
    }
}
