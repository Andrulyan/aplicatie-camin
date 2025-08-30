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
            
            OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(new AuthInterceptor(context))
                .addInterceptor(logging)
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
    
    private RetrofitProvider() {}
}
