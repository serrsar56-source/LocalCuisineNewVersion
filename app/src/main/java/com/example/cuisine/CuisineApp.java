package com.example.cuisine;

import android.app.Application;
import com.example.cuisine.data.remote.RetrofitClient;

public class CuisineApp extends Application {
    @Override public void onCreate() {
        super.onCreate();
        RetrofitClient.init(this);
    }
}
