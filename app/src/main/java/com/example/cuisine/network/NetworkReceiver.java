package com.example.cuisine.network;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

/** BroadcastReceiver enregistré dynamiquement dans MainActivity (onStart / onStop). */
public class NetworkReceiver extends BroadcastReceiver {
    public interface Listener { void onNetworkChanged(boolean online); }

    private final Listener listener;
    public NetworkReceiver(Listener listener) { this.listener = listener; }

    @Override public void onReceive(Context context, Intent intent) {
        listener.onNetworkChanged(isOnline(context));
    }

    public static IntentFilter filter() {
        return new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
    }

    public static boolean isOnline(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        Network n = cm.getActiveNetwork();
        if (n == null) return false;
        NetworkCapabilities caps = cm.getNetworkCapabilities(n);
        return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }
}
