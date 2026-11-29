package com.example.posapplication;

import android.content.Context;
import android.content.SharedPreferences;

// Remembers who is logged in, even after the app is closed
public class SessionManager {

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences("smartpos_session", Context.MODE_PRIVATE);
    }

    public void login(int id, String firstName, String lastName, String username) {
        prefs.edit()
                .putBoolean("logged_in", true)
                .putInt("id", id)
                .putString("first_name", firstName)
                .putString("last_name", lastName)
                .putString("username", username)
                .apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean("logged_in", false);
    }

    public String getUsername() {
        return prefs.getString("username", "user");
    }

    public String getFullName() {
        String fn = prefs.getString("first_name", "");
        String ln = prefs.getString("last_name", "");
        return (fn + " " + ln).trim();
    }

    public String getName() {
        return getUsername();
    }

    public void logout() {
        prefs.edit().clear().apply();
    }
}
