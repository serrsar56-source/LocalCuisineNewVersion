package com.example.cuisine.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String KEY_TOKEN = "token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_ROLE = "role";
    private static final String KEY_NAME = "name";
    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void save(String token, long userId, String role) { save(token, userId, role, null); }

    public void save(String token, long userId, String role, String name) {
        prefs.edit().putString(KEY_TOKEN, token).putLong(KEY_USER_ID, userId)
                .putString(KEY_ROLE, role).putString(KEY_NAME, name).apply();
    }
    public String getToken() { return prefs.getString(KEY_TOKEN, null); }
    public long getUserId() { return prefs.getLong(KEY_USER_ID, -1); }
    public String getName() { return prefs.getString(KEY_NAME, null); }
    public boolean isCook() { return "COOK".equals(prefs.getString(KEY_ROLE, "CLIENT")); }
    public boolean isLoggedIn() { return getToken() != null; }
    public void logout() { prefs.edit().clear().apply(); }
}
