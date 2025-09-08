package com.proiect.camin.services;

import com.proiect.camin.utils.Constants;
import com.proiect.camin.network.LoggingInterceptor;
import com.proiect.camin.network.RetryInterceptor;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.util.concurrent.TimeUnit;

public class RetrofitClient {
    
    private static RetrofitClient instance;
    private static Retrofit retrofit;
    
    private RetrofitClient() {
        // Create custom logging interceptor with token redaction
        LoggingInterceptor loggingInterceptor = new LoggingInterceptor();
        
        // Create retry interceptor for transient failures
        RetryInterceptor retryInterceptor = new RetryInterceptor();
        
        // Create OkHttpClient with interceptors
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(retryInterceptor)
                .addInterceptor(loggingInterceptor)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
        
        // Create a custom Gson instance with lenient parsing
        Gson gson = new GsonBuilder()
                .setLenient()
                .create();
                
        retrofit = new Retrofit.Builder()
                .baseUrl(Constants.getBaseUrl())
                .client(client)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
    }
    
    public static synchronized RetrofitClient getInstance() {
        if (instance == null) {
            instance = new RetrofitClient();
        }
        return instance;
    }
    
    public static ApiService getApiService() {
        return retrofit.create(ApiService.class);
    }
    
    public Retrofit getRetrofit() {
        return retrofit;
    }
}
