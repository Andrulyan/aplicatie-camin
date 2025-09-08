package com.proiect.camin.network;

import com.proiect.camin.utils.Constants;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    
    private static Retrofit retrofit;
    private static StudentApi studentApi;
    
    public static Retrofit getRetrofit() {
        if (retrofit == null) {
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
            
            // Create a custom Gson instance with custom date handling
            Gson gson = new GsonBuilder()
                    .setLenient()
                    .setDateFormat("yyyy-MM-dd'T'HH:mm:ss")
                    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                    .create();
                    
            retrofit = new Retrofit.Builder()
                    .baseUrl(Constants.getBaseUrl())
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create(gson))
                    .build();
        }
        return retrofit;
    }
    
    public static StudentApi getStudentApi() {
        if (studentApi == null) {
            studentApi = getRetrofit().create(StudentApi.class);
        }
        return studentApi;
    }
    
    public static String getBaseUrl() {
        return Constants.getBaseUrl();
    }
}
