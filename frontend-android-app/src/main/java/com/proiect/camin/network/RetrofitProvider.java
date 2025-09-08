package com.proiect.camin.network;

import android.content.Context;
import com.proiect.camin.BuildConfig;
import com.proiect.camin.data.TokenStore;
import com.proiect.camin.utils.Constants;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class RetrofitProvider {
    private static Retrofit retrofit;
    
    public static Retrofit get(Context context) {
        if (retrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);
            
            // Create AuthApi for TokenAuthenticator
            AuthApi authApi = createAuthApiWithoutAuthenticator(context);
            
            OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(new AuthInterceptor(context))
                .addInterceptor(logging)
                .authenticator(new TokenAuthenticator(context, authApi))
                .build();
                
            // 🔧 FIX: Add custom GSON with LocalDate/LocalDateTime adapters
            Gson gson = new GsonBuilder()
                .setLenient()
                .setDateFormat("yyyy-MM-dd'T'HH:mm:ss")
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
            
            retrofit = new Retrofit.Builder()
                .baseUrl(Constants.getBaseUrl()) // Detectare automata emulator vs dispozitiv fizic
                .addConverterFactory(GsonConverterFactory.create(gson)) // Use custom GSON
                .client(client)
                .build();
        }
        return retrofit;
    }
    
    public static AdminApi getAdminApi(Context context) {
        return get(context).create(AdminApi.class);
    }

    public static FeedApi getFeedApi(Context context) {
        return get(context).create(FeedApi.class);
    }
    
    public static StudentApi getStudentApi(Context context) {
        return get(context).create(StudentApi.class);
    }

    public static ChatApi getChatApi(Context context) {
        return get(context).create(ChatApi.class);
    }
    
    // Create AuthApi without authenticator to avoid circular dependency
    private static AuthApi createAuthApiWithoutAuthenticator(Context context) {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        
        OkHttpClient client = new OkHttpClient.Builder()
            .addInterceptor(new AuthInterceptor(context))
            .addInterceptor(logging)
            .build();
            
        // 🔧 FIX: Use same GSON configuration for consistency
        Gson gson = new GsonBuilder()
            .setLenient()
            .setDateFormat("yyyy-MM-dd'T'HH:mm:ss")
            .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .create();
        
        Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(Constants.getBaseUrl())
            .addConverterFactory(GsonConverterFactory.create(gson)) // Use custom GSON
            .client(client)
            .build();
        
        return retrofit.create(AuthApi.class);
    }
    
    private RetrofitProvider() {}
}
