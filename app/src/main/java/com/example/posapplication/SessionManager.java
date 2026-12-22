package com.example.posapplication;

import android.content.Context;
import android.content.SharedPreferences;

// Remembers session, sector profile, theme, license status, and roles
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

    public void setBusinessSector(String sectorName) {
        prefs.edit().putString("business_sector", sectorName).apply();
    }

    public String getBusinessSector() {
        return prefs.getString("business_sector", "GENERAL");
    }

    public void setThemePreset(String theme) {
        prefs.edit().putString("theme_preset", theme).apply();
    }

    public String getThemePreset() {
        return prefs.getString("theme_preset", "DARK");
    }

    public void setFontScale(float scale) {
        prefs.edit().putFloat("font_scale", scale).apply();
    }

    public float getFontScale() {
        return prefs.getFloat("font_scale", 1.0f);
    }

    public void setUserRole(String role) {
        prefs.edit().putString("user_role", role).apply();
    }

    public String getUserRole() {
        return prefs.getString("user_role", "STORE_OWNER");
    }

    public void setLicenseActive(boolean active) {
        prefs.edit().putBoolean("license_active", active).apply();
    }

    public boolean isLicenseActive() {
        return prefs.getBoolean("license_active", true);
    }

    public void setWorkspaceId(String id) {
        prefs.edit().putString("workspace_id", id).apply();
    }

    public String getWorkspaceId() {
        return prefs.getString("workspace_id", "default_workspace");
    }

    public void logout() {
        prefs.edit().clear().apply();
    }
}
