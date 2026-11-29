package com.example.posapplication;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

// Inventory screen: add, edit and delete products
public class ProductsActivity extends AppCompatActivity {

    DatabaseHelper db;
    ListView listProducts;
    TextView tvEmpty;
    ArrayList<Product> products = new ArrayList<>();
    ManageAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);

        db = new DatabaseHelper(this);
        listProducts = findViewById(R.id.listProducts);
        tvEmpty = findViewById(R.id.tvEmpty);

        adapter = new ManageAdapter();
        listProducts.setAdapter(adapter);
        listProducts.setEmptyView(tvEmpty);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnAdd).setOnClickListener(v -> showProductDialog(null));

        // Tap = edit
        listProducts.setOnItemClickListener((parent, view, position, id) ->
                showProductDialog(products.get(position)));

        // Long press = delete
        listProducts.setOnItemLongClickListener((parent, view, position, id) -> {
            Product p = products.get(position);
            new AlertDialog.Builder(this, R.style.SpDialog)
                    .setTitle("Delete product?")
                    .setMessage(p.emoji + "  " + p.name)
                    .setPositiveButton("Delete", (dialog, which) -> {
                        db.deleteProduct(p.id);
                        loadProducts();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        });

        loadProducts();
    }

    private void loadProducts() {
        products.clear();
        products.addAll(db.getAllProducts());
        adapter.notifyDataSetChanged();
    }

    // One dialog used for both "Add" (existing = null) and "Edit"
    private void showProductDialog(Product existing) {
        View view = getLayoutInflater().inflate(R.layout.dialog_product, null);
        EditText etName = view.findViewById(R.id.etName);
        EditText etCategory = view.findViewById(R.id.etCategory);
        EditText etEmoji = view.findViewById(R.id.etEmoji);
        EditText etPrice = view.findViewById(R.id.etPrice);
        EditText etStock = view.findViewById(R.id.etStock);

        if (existing != null) {
            etName.setText(existing.name);
            etCategory.setText(existing.category);
            etEmoji.setText(existing.emoji);
            etPrice.setText(String.valueOf(existing.price));
            etStock.setText(String.valueOf(existing.stock));
        }

        AlertDialog dialog = new AlertDialog.Builder(this, R.style.SpDialog)
                .setTitle(existing == null ? "Add product" : "Edit product")
                .setView(view)
                .setPositiveButton("Save", null)   // set below so the dialog stays open on errors
                .setNegativeButton("Cancel", null)
                .create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String category = etCategory.getText().toString().trim();
            String emoji = etEmoji.getText().toString().trim();
            String priceText = etPrice.getText().toString().trim();
            String stockText = etStock.getText().toString().trim();

            if (name.isEmpty() || priceText.isEmpty() || stockText.isEmpty()) {
                Toast.makeText(this, "Name, price and stock are required", Toast.LENGTH_SHORT).show();
                return;
            }
            if (category.isEmpty()) category = "General";
            if (emoji.isEmpty()) emoji = "📦";

            try {
                double price = Double.parseDouble(priceText);
                int stock = Integer.parseInt(stockText);

                if (existing == null) {
                    db.addProduct(name, category, emoji, price, stock);
                } else {
                    db.updateProduct(existing.id, name, category, emoji, price, stock);
                }
                dialog.dismiss();
                loadProducts();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Enter a valid price and stock", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Row design for the inventory list
    class ManageAdapter extends ArrayAdapter<Product> {

        ManageAdapter() {
            super(ProductsActivity.this, 0, products);
        }

        @NonNull
        @Override
        public View getView(int position, View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(R.layout.item_manage_product, parent, false);
            }
            Product p = getItem(position);

            ((TextView) convertView.findViewById(R.id.tvEmoji)).setText(p.emoji);
            ((TextView) convertView.findViewById(R.id.tvName)).setText(p.name);
            ((TextView) convertView.findViewById(R.id.tvInfo)).setText(p.category + "  •  " + Utils.money(p.price));

            TextView tvStock = convertView.findViewById(R.id.tvStock);
            tvStock.setText(p.stock + " pcs");
            if (p.stock == 0) {
                tvStock.setTextColor(0xFFFF5252);
            } else if (p.stock <= 5) {
                tvStock.setTextColor(0xFFFFC400);
            } else {
                tvStock.setTextColor(0xFF00E676);
            }
            return convertView;
        }
    }
}
