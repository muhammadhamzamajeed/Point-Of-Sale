package com.example.posapplication;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class StoreActivity extends AppCompatActivity {

    DatabaseHelper db;
    GridView grid;
    EditText etSearch;
    LinearLayout chipContainer, cartBar;
    TextView tvCartCount, tvCartTotal;

    ArrayList<Product> products = new ArrayList<>();
    ProductAdapter adapter;
    String selectedCategory = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_store);

        db = new DatabaseHelper(this);
        grid = findViewById(R.id.grid);
        etSearch = findViewById(R.id.etSearch);
        chipContainer = findViewById(R.id.chipContainer);
        cartBar = findViewById(R.id.cartBar);
        tvCartCount = findViewById(R.id.tvCartCount);
        tvCartTotal = findViewById(R.id.tvCartTotal);

        adapter = new ProductAdapter(this, products);
        grid.setAdapter(adapter);
        grid.setEmptyView(findViewById(R.id.tvEmpty));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        cartBar.setOnClickListener(v -> startActivity(new Intent(this, CartActivity.class)));

        // Tap a product card = add it to the cart
        grid.setOnItemClickListener((parent, view, position, id) -> {
            Product p = products.get(position);
            if (CartManager.add(p)) {
                updateCartBar();
            } else {
                Toast.makeText(this, p.name + ": no more stock", Toast.LENGTH_SHORT).show();
            }
        });

        // Search as you type
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                loadProducts();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        buildChips();
        loadProducts();
        updateCartBar();
    }

    private void loadProducts() {
        products.clear();
        products.addAll(db.searchProducts(etSearch.getText().toString().trim(), selectedCategory));
        adapter.notifyDataSetChanged();
    }

    private void updateCartBar() {
        int n = CartManager.count();
        cartBar.setVisibility(n > 0 ? View.VISIBLE : View.GONE);
        tvCartCount.setText("🛒  " + n + (n == 1 ? " item" : " items"));
        tvCartTotal.setText(Utils.money(CartManager.total()) + "  →");
    }

    // Category buttons (All, Electronics, Fashion...) made from the database
    private void buildChips() {
        chipContainer.removeAllViews();

        ArrayList<String> categories = new ArrayList<>();
        categories.add("All");
        categories.addAll(db.getCategories());
        if (!categories.contains(selectedCategory)) {
            selectedCategory = "All";
        }

        for (String category : categories) {
            boolean selected = category.equals(selectedCategory);

            TextView chip = new TextView(this);
            chip.setText(category);
            chip.setTextSize(14);
            chip.setTypeface(null, Typeface.BOLD);
            chip.setTextColor(selected ? Color.WHITE : 0xFF9AA4C2);
            chip.setBackgroundResource(selected ? R.drawable.bg_chip_selected : R.drawable.bg_chip);
            chip.setPadding(Utils.dp(this, 18), Utils.dp(this, 9), Utils.dp(this, 18), Utils.dp(this, 9));

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, Utils.dp(this, 8), 0);
            chip.setLayoutParams(lp);

            chip.setOnClickListener(v -> {
                selectedCategory = category;
                buildChips();
                loadProducts();
            });
            chipContainer.addView(chip);
        }
    }
}