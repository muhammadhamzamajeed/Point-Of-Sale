package com.example.posapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    TextView tvName, tvToday, tvAllTime, tvProducts, tvOrders, tvLow;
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

        tvName.setText("@" + session.getUsername());

        findViewById(R.id.tileStore).setOnClickListener(v ->
                startActivity(new Intent(this, StoreActivity.class)));
        findViewById(R.id.tileCart).setOnClickListener(v ->
                startActivity(new Intent(this, CartActivity.class)));
        findViewById(R.id.tileInventory).setOnClickListener(v ->
                startActivity(new Intent(this, ProductsActivity.class)));
        findViewById(R.id.tileOrders).setOnClickListener(v ->
                startActivity(new Intent(this, OrdersActivity.class)));

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            session.logout();
            CartManager.clear();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    // Numbers must refresh every time we come back to this screen
    @Override
    protected void onResume() {
        super.onResume();
        tvToday.setText(Utils.money(db.getTodayRevenue()));
        tvAllTime.setText("All-time revenue: " + Utils.money(db.getTotalRevenue()));
        tvProducts.setText(String.valueOf(db.getProductCount()));
        tvOrders.setText(String.valueOf(db.getOrderCount()));
        tvLow.setText(String.valueOf(db.getLowStockCount()));
    }
}