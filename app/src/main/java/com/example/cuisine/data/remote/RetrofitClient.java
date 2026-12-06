package com.example.cuisine.data.remote;

import android.content.Context;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import com.example.cuisine.util.*;

public final class RetrofitClient {
    private static ApiService api;
    private RetrofitClient() {}

    public static synchronized void init(Context context) {
        if (api != null) return;
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(new AuthInterceptor(new SessionManager(context)))
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build();
        api = new Retrofit.Builder()
                .baseUrl(Constants.BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService.class);
    }

    public static ApiService getApi() {
        if (api == null) throw new IllegalStateException("RetrofitClient.init() non appelé");
        return api;
    }
}
