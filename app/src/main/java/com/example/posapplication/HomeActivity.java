package com.example.posapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    TextView tvName, tvToday, tvAllTime, tvProducts, tvOrders, tvLow, tvAiSnippet;
    DatabaseHelper db;
    SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        tvName = findViewById(R.id.tvName);
        tvToday = findViewById(R.id.tvToday);
        tvAllTime = findViewById(R.id.tvAllTime);
        tvProducts = findViewById(R.id.tvProducts);
        tvOrders = findViewById(R.id.tvOrders);
        tvLow = findViewById(R.id.tvLow);
        tvAiSnippet = findViewById(R.id.tvAiSnippet);

        tvName.setText("@" + session.getUsername());

        findViewById(R.id.cardAiInsights).setOnClickListener(v -> {
            String fullReport = AiAssistant.generateSmartBusinessInsight(db);
            new AlertDialog.Builder(this, R.style.SpDialog)
                    .setTitle("✨ AI Business Insights")
                    .setMessage(fullReport)
                    .setPositiveButton("Close", null)
                    .show();
        });

        findViewById(R.id.tileStore).setOnClickListener(v ->
                startActivity(new Intent(this, StoreActivity.class)));
        findViewById(R.id.tileCart).setOnClickListener(v ->
                startActivity(new Intent(this, CartActivity.class)));
        findViewById(R.id.tileInventory).setOnClickListener(v ->
                startActivity(new Intent(this, ProductsActivity.class)));
        findViewById(R.id.tileOrders).setOnClickListener(v ->
                startActivity(new Intent(this, OrdersActivity.class)));

        findViewById(R.id.tileMojiChat).setOnClickListener(v ->
                startActivity(new Intent(this, MojiChatActivity.class)));
        findViewById(R.id.tileBusinessSector).setOnClickListener(v ->
                startActivity(new Intent(this, BusinessSectorActivity.class)));
        findViewById(R.id.tileAppearance).setOnClickListener(v ->
                startActivity(new Intent(this, AppearanceSettingsActivity.class)));
        findViewById(R.id.tileSuperAdmin).setOnClickListener(v ->
                startActivity(new Intent(this, SuperAdminActivity.class)));

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            session.logout();
            CartManager.clear();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    // Numbers & AI Insights refresh every time we come back to this screen
    @Override
    protected void onResume() {
        super.onResume();
        tvToday.setText(Utils.money(db.getTodayRevenue()));
        tvAllTime.setText("All-time revenue: " + Utils.money(db.getTotalRevenue()));
        tvProducts.setText(String.valueOf(db.getProductCount()));
        tvOrders.setText(String.valueOf(db.getOrderCount()));
        tvLow.setText(String.valueOf(db.getLowStockCount()));

        String insight = AiAssistant.generateSmartBusinessInsight(db);
        String snippet = insight.replace("🤖 AI Business Assistant Insights:\n\n", "").replace("\n\n", " • ");
        tvAiSnippet.setText(snippet);
    }
}
