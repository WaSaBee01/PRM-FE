package com.example.myapplication.common;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "app_prefs";
    private static final String KEY_TOKEN = "jwt_token";
    private static final String KEY_REMEMBER = "remember_me";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveToken(String token, boolean remember) {
        SharedPreferences.Editor e = prefs.edit();
        e.putString(KEY_TOKEN, token);
        e.putBoolean(KEY_REMEMBER, remember);
        e.apply();
    }

    public String getToken() { return prefs.getString(KEY_TOKEN, null); }

    public boolean isRemembered() { return prefs.getBoolean(KEY_REMEMBER, false); }

    public void clear() { prefs.edit().clear().apply(); }
}
