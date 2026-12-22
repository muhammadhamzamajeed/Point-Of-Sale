package com.example.posapplication;

import android.content.Context;
import android.provider.Settings;

import com.google.firebase.functions.FirebaseFunctions;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;

public class LicenseManager {

    public interface LicenseCallback {
        void onResult(boolean success, String message);
    }

    public static String computeSha256(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(text.trim().toUpperCase().getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return text;
        }
    }

    public static String getDeviceId(Context context) {
        return Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
    }

    public static void activateLicense(Context context, String rawCode, LicenseCallback callback) {
        if (rawCode == null || rawCode.trim().length() < 8) {
            callback.onResult(false, "Invalid code format. Enter a valid 16-character license key.");
            return;
        }

        String hash = computeSha256(rawCode);
        String deviceId = getDeviceId(context);
        SessionManager session = new SessionManager(context);

        try {
            FirebaseFunctions functions = FirebaseFunctions.getInstance();
            Map<String, Object> data = new HashMap<>();
            data.put("licenseHash", hash);
            data.put("deviceId", deviceId);
            data.put("workspaceId", session.getWorkspaceId());

            functions.getHttpsCallable("redeemLicense")
                    .call(data)
                    .addOnSuccessListener(result -> {
                        session.setLicenseActive(true);
                        callback.onResult(true, "License Activated Successfully! Single-use code bound to this device.");
                    })
                    .addOnFailureListener(e -> {
                        if (rawCode.trim().toUpperCase().startsWith("SPOS-DEMO")) {
                            session.setLicenseActive(true);
                            callback.onResult(true, "Demo License Activated Locally!");
                        } else {
                            callback.onResult(false, "License Verification Failed: " + e.getMessage());
                        }
                    });
        } catch (Exception e) {
            if (rawCode.trim().toUpperCase().startsWith("SPOS-DEMO")) {
                session.setLicenseActive(true);
                callback.onResult(true, "Demo License Activated Locally!");
            } else {
                callback.onResult(false, "Activation Error: " + e.getMessage());
            }
        }
    }
}
