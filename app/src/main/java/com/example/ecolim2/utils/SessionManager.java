package com.example.ecolim2.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME     = "EcolimSession";
    private static final String KEY_LOGGED    = "is_logged_in";
    private static final String KEY_USER_ID   = "user_id";
    private static final String KEY_NAME      = "user_name";
    private static final String KEY_EMAIL     = "user_email";
    private static final String KEY_SPECIALTY = "user_specialty";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        prefs  = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public void createSession(int id, String name, String email, String specialty) {
        editor.putBoolean(KEY_LOGGED,    true);
        editor.putInt(KEY_USER_ID,       id);
        editor.putString(KEY_NAME,       name);
        editor.putString(KEY_EMAIL,      email);
        editor.putString(KEY_SPECIALTY,  specialty);
        editor.apply();
    }

    public void updateSession(String name, String email, String specialty) {
        editor.putString(KEY_NAME,      name);
        editor.putString(KEY_EMAIL,     email);
        editor.putString(KEY_SPECIALTY, specialty);
        editor.apply();
    }

    public boolean isLoggedIn()     { return prefs.getBoolean(KEY_LOGGED,    false); }
    public int    getUserId()       { return prefs.getInt(KEY_USER_ID,        -1);   }
    public String getUserName()     { return prefs.getString(KEY_NAME,        "");   }
    public String getUserEmail()    { return prefs.getString(KEY_EMAIL,       "");   }
    public String getUserSpecialty(){ return prefs.getString(KEY_SPECIALTY,   "");   }

    public void logout() {
        editor.clear();
        editor.apply();
    }
}