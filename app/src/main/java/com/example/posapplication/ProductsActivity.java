package com.example.posapplication;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

// Inventory screen: add, edit and delete products with image/media support
public class ProductsActivity extends AppCompatActivity {

    DatabaseHelper db;
    ListView listProducts;
    TextView tvEmpty;
    ArrayList<Product> products = new ArrayList<>();
    ManageAdapter adapter;

    private String selectedImageUri = "";
    private ImageView activeDialogPreview;
    private ActivityResultLauncher<String> imagePickerLauncher;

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

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        try {
                            getContentResolver().takePersistableUriPermission(
                                    uri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            );
                        } catch (Exception ignored) {
                        }
                        selectedImageUri = uri.toString();
                        if (activeDialogPreview != null) {
                            activeDialogPreview.setImageURI(uri);
                            activeDialogPreview.setVisibility(View.VISIBLE);
                        }
                    }
                }
        );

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

        activeDialogPreview = view.findViewById(R.id.ivProductPreview);
        Button btnSelectImage = view.findViewById(R.id.btnSelectImage);
        Button btnAiSuggest = view.findViewById(R.id.btnAiSuggest);

        if (existing != null) {
            etName.setText(existing.name);
            etCategory.setText(existing.category);
            etEmoji.setText(existing.emoji);
            etPrice.setText(String.valueOf(existing.price));
            etStock.setText(String.valueOf(existing.stock));
            selectedImageUri = existing.imageUri != null ? existing.imageUri : "";
            if (!selectedImageUri.isEmpty()) {
                try {
                    activeDialogPreview.setImageURI(Uri.parse(selectedImageUri));
                } catch (Exception ignored) {
                }
            }
        } else {
            selectedImageUri = "";
        }

        btnSelectImage.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));
        btnAiSuggest.setOnClickListener(v -> {
            String pName = etName.getText().toString().trim();
            if (pName.isEmpty()) {
                Toast.makeText(this, "Enter a product name first", Toast.LENGTH_SHORT).show();
                return;
            }
            AiAssistant.Suggestion sug = AiAssistant.suggestProductDetails(pName);
            etCategory.setText(sug.category);
            etEmoji.setText(sug.emoji);
            if (etPrice.getText().toString().trim().isEmpty()) {
                etPrice.setText(String.valueOf((int) sug.estimatedPrice));
            }
            Toast.makeText(this, "AI Auto-Filled details!", Toast.LENGTH_SHORT).show();
        });

        AlertDialog dialog = new AlertDialog.Builder(this, R.style.SpDialog)
                .setTitle(existing == null ? "Add product" : "Edit product")
                .setView(view)
                .setPositiveButton("Save", null)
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
                    db.addProduct(name, category, emoji, price, stock, selectedImageUri);
                } else {
                    db.updateProduct(existing.id, name, category, emoji, price, stock, selectedImageUri);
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

            ImageView ivProductImage = convertView.findViewById(R.id.ivProductImage);
            TextView tvEmoji = convertView.findViewById(R.id.tvEmoji);

            if (p != null && p.imageUri != null && !p.imageUri.isEmpty() && ivProductImage != null) {
                try {
                    ivProductImage.setImageURI(Uri.parse(p.imageUri));
                    ivProductImage.setVisibility(View.VISIBLE);
                    if (tvEmoji != null) tvEmoji.setVisibility(View.GONE);
                } catch (Exception e) {
                    if (ivProductImage != null) ivProductImage.setVisibility(View.GONE);
                    if (tvEmoji != null) {
                        tvEmoji.setVisibility(View.VISIBLE);
                        tvEmoji.setText(p.emoji);
                    }
                }
            } else {
                if (ivProductImage != null) ivProductImage.setVisibility(View.GONE);
                if (tvEmoji != null && p != null) {
                    tvEmoji.setVisibility(View.VISIBLE);
                    tvEmoji.setText(p.emoji);
                }
            }

            if (p != null) {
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
            }
            return convertView;
        }
    }
}
