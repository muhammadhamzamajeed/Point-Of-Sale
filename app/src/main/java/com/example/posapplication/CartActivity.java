package com.example.posapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class CartActivity extends AppCompatActivity {

    ListView listCart;
    TextView tvEmpty, tvItems, tvTotal, tvClear;
    View summaryCard;
    Button btnCheckout;
    CartAdapter adapter;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        db = new DatabaseHelper(this);
        listCart = findViewById(R.id.listCart);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvItems = findViewById(R.id.tvItems);
        tvTotal = findViewById(R.id.tvTotal);
        tvClear = findViewById(R.id.tvClear);
        summaryCard = findViewById(R.id.summaryCard);
        btnCheckout = findViewById(R.id.btnCheckout);

        adapter = new CartAdapter(this, this::refresh);
        listCart.setAdapter(adapter);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        tvClear.setOnClickListener(v -> {
            CartManager.clear();
            adapter.notifyDataSetChanged();
            refresh();
        });

        btnCheckout.setOnClickListener(v -> checkout());

        refresh();
    }

    // Shows/hides things depending on whether the cart is empty
    private void refresh() {
        boolean empty = CartManager.items.isEmpty();
        listCart.setVisibility(empty ? View.GONE : View.VISIBLE);
        summaryCard.setVisibility(empty ? View.GONE : View.VISIBLE);
        tvClear.setVisibility(empty ? View.GONE : View.VISIBLE);
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);

        int n = CartManager.count();
        tvItems.setText(n + (n == 1 ? " item" : " items"));
        tvTotal.setText(Utils.money(CartManager.total()));
    }

    private void checkout() {
        if (CartManager.items.isEmpty()) {
            return;
        }
        double total = CartManager.total();

        if (db.saveOrder(CartManager.items, total)) {
            CartManager.clear();
            adapter.notifyDataSetChanged();
            refresh();

            new AlertDialog.Builder(this, R.style.SpDialog)
                    .setTitle("Order placed ✅")
                    .setMessage("Payment received: " + Utils.money(total))
                    .setCancelable(false)
                    .setPositiveButton("Done", (dialog, which) -> finish())
                    .show();
        } else {
            Toast.makeText(this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
        }
    }
}