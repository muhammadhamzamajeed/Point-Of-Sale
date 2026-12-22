package com.example.posapplication;

import android.content.Context;

import com.google.firebase.functions.FirebaseFunctions;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MojiManager {

    public interface MojiCallback {
        void onResponse(String answer);
    }

    public static void askMoji(Context context, String prompt, DatabaseHelper db, MojiCallback callback) {
        if (prompt == null || prompt.trim().isEmpty()) {
            callback.onResponse("I'm Moji, your Smart POS AI assistant! Ask me about sales, stock, receipts, or business settings.");
            return;
        }

        SessionManager session = new SessionManager(context);
        String sector = session.getBusinessSector();
        String workspaceId = session.getWorkspaceId();

        try {
            FirebaseFunctions functions = FirebaseFunctions.getInstance();
            Map<String, Object> data = new HashMap<>();
            data.put("prompt", prompt);
            data.put("sector", sector);
            data.put("workspaceId", workspaceId);

            functions.getHttpsCallable("mojiProxy")
                    .call(data)
                    .addOnSuccessListener(result -> {
                        if (result != null && result.getData() != null) {
                            String response = String.valueOf(result.getData());
                            callback.onResponse(sanitizeText(response));
                        } else {
                            callback.onResponse(generateLocalFallback(context, prompt, db, session));
                        }
                    })
                    .addOnFailureListener(e -> callback.onResponse(generateLocalFallback(context, prompt, db, session)));
        } catch (Exception e) {
            callback.onResponse(generateLocalFallback(context, prompt, db, session));
        }
    }

    private static String generateLocalFallback(Context context, String prompt, DatabaseHelper db, SessionManager session) {
        String p = prompt.toLowerCase(Locale.US);
        BusinessSector.SectorType st = BusinessSector.fromName(session.getBusinessSector());

        if (p.contains("sales") || p.contains("revenue") || p.contains("summary") || p.contains("today")) {
            double today = db.getTodayRevenue();
            double total = db.getTotalRevenue();
            int orders = db.getOrderCount();
            return "🤖 Moji [Offline Mode]: Today's sales for " + st.title + " is " + Utils.money(today) +
                    " across " + orders + " orders. Total all-time revenue: " + Utils.money(total) + ".";
        }

        if (p.contains("stock") || p.contains("low") || p.contains("inventory")) {
            int low = db.getLowStockCount();
            int totalProd = db.getProductCount();
            return "🤖 Moji [Offline Mode]: You have " + totalProd + " items in inventory. " +
                    (low > 0 ? "⚠️ " + low + " items are low on stock (<= 5 pcs)!" : "✅ All items are well stocked.");
        }

        if (p.contains("receipt") || p.contains("tax") || p.contains("bill")) {
            return "🤖 Moji Help: For " + st.title + ", default tax rate is " + st.defaultTaxRate + "%." +
                    " Custom field on receipts: '" + st.customFieldLabel + "'.";
        }

        if (p.contains("setup") || p.contains("field") || p.contains("sector")) {
            return "🤖 Moji Config: Current business profile: " + st.emoji + " " + st.title +
                    ". Preset feature: " + st.presetNote + ". Tap 'Appearance' or 'Select Business Field' to modify.";
        }

        return "🤖 Moji AI: " + AiAssistant.generateSmartBusinessInsight(db);
    }

    public static String sanitizeText(String text) {
        if (text == null) return "";
        return text.replaceAll("<[^>]*>", "").trim();
    }
}
