package com.proiect.camin.network;

import android.content.Context;
import com.proiect.camin.BuildConfig;
import com.proiect.camin.data.TokenStore;
import com.proiect.camin.utils.Constants;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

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
            
            retrofit = new Retrofit.Builder()
                .baseUrl(Constants.BASE_URL) // Folosește Constants.BASE_URL în loc de hardcodat
                .addConverterFactory(GsonConverterFactory.create())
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
    
    // Create AuthApi without authenticator to avoid circular dependency
    private static AuthApi createAuthApiWithoutAuthenticator(Context context) {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        
        OkHttpClient client = new OkHttpClient.Builder()
            .addInterceptor(new AuthInterceptor(context))
            .addInterceptor(logging)
            .build();
        
        Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build();
        
        return retrofit.create(AuthApi.class);
    }
    
    private RetrofitProvider() {}
}
