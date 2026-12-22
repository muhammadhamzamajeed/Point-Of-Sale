package com.example.posapplication;

import android.content.Context;

import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AuditLogManager {

    public static void logAction(Context context, DatabaseHelper db, String action, String details) {
        SessionManager session = new SessionManager(context);
        String username = session.getUsername();
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());

        db.addAuditLog(username, action, details, timestamp);

        try {
            FirebaseFirestore firestore = FirebaseFirestore.getInstance();
            Map<String, Object> log = new HashMap<>();
            log.put("username", username);
            log.put("action", action);
            log.put("details", details);
            log.put("timestamp", timestamp);

            firestore.collection("workspaces")
                    .document(session.getWorkspaceId())
                    .collection("audit_logs")
                    .add(log);
        } catch (Exception ignored) {
        }
    }
}
