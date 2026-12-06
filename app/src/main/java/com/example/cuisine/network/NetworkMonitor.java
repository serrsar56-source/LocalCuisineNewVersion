package com.example.cuisine.network;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

/** Complément moderne du BroadcastReceiver : NetworkCallback exposé en LiveData. */
public class NetworkMonitor {
    private final MutableLiveData<Boolean> online = new MutableLiveData<>();
    private final ConnectivityManager cm;
    private final ConnectivityManager.NetworkCallback callback = new ConnectivityManager.NetworkCallback() {
        @Override public void onAvailable(Network network) { online.postValue(true); }
        @Override public void onLost(Network network) { online.postValue(false); }
    };

    public NetworkMonitor(Context context) {
        cm = (ConnectivityManager) context.getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        online.setValue(NetworkReceiver.isOnline(context));
    }

    public LiveData<Boolean> isOnline() { return online; }
    public void start() { cm.registerDefaultNetworkCallback(callback); }
    public void stop() { cm.unregisterNetworkCallback(callback); }
}
