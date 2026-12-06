package com.example.cuisine.util;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import androidx.core.content.ContextCompat;
import com.google.android.gms.location.*;
import com.google.android.gms.tasks.CancellationTokenSource;

public class LocationHelper {
    public interface Callback {
        void onLocation(double latitude, double longitude);
        void onError(String message);
    }

    private final FusedLocationProviderClient client;

    public LocationHelper(Context context) {
        client = LocationServices.getFusedLocationProviderClient(context);
    }

    public static boolean hasPermission(Context c) {
        return ContextCompat.checkSelfPermission(c, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
            || ContextCompat.checkSelfPermission(c, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    @SuppressLint("MissingPermission")
    public void getCurrent(Callback callback) {
        client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                        new CancellationTokenSource().getToken())
                .addOnSuccessListener(loc -> {
                    if (loc != null) callback.onLocation(loc.getLatitude(), loc.getLongitude());
                    else callback.onError("Position indisponible");
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }
}
