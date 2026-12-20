package com.example.posapplication;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

// Fills the cart list. Has + and - buttons on every row.
public class CartAdapter extends BaseAdapter {

    public interface OnCartChanged {
        void onChanged();
    }

    private final Context context;
    private final OnCartChanged listener;

    public CartAdapter(Context context, OnCartChanged listener) {
        this.context = context;
        this.listener = listener;
    }

    @Override
    public int getCount() {
        return CartManager.items.size();
    }

    @Override
    public Object getItem(int position) {
        return CartManager.items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        }
        CartItem item = CartManager.items.get(position);

        ImageView ivProductImage = convertView.findViewById(R.id.ivProductImage);
        TextView tvEmoji = convertView.findViewById(R.id.tvEmoji);

        if (item.product.imageUri != null && !item.product.imageUri.isEmpty() && ivProductImage != null) {
            try {
                ivProductImage.setImageURI(Uri.parse(item.product.imageUri));
                ivProductImage.setVisibility(View.VISIBLE);
                if (tvEmoji != null) tvEmoji.setVisibility(View.GONE);
            } catch (Exception e) {
                if (ivProductImage != null) ivProductImage.setVisibility(View.GONE);
                if (tvEmoji != null) {
                    tvEmoji.setVisibility(View.VISIBLE);
                    tvEmoji.setText(item.product.emoji);
                }
            }
        } else {
            if (ivProductImage != null) ivProductImage.setVisibility(View.GONE);
            if (tvEmoji != null) {
                tvEmoji.setVisibility(View.VISIBLE);
                tvEmoji.setText(item.product.emoji);
            }
        }

        ((TextView) convertView.findViewById(R.id.tvName)).setText(item.product.name);
        ((TextView) convertView.findViewById(R.id.tvPrice)).setText(Utils.money(item.product.price) + " each");
        ((TextView) convertView.findViewById(R.id.tvSubtotal)).setText(Utils.money(item.getSubtotal()));
        ((TextView) convertView.findViewById(R.id.tvQty)).setText(String.valueOf(item.qty));

        convertView.findViewById(R.id.btnPlus).setOnClickListener(v -> {
            if (item.qty < item.product.stock) {
                item.qty++;
                notifyDataSetChanged();
                listener.onChanged();
            } else {
                Toast.makeText(context, "No more stock available", Toast.LENGTH_SHORT).show();
            }
        });

        convertView.findViewById(R.id.btnMinus).setOnClickListener(v -> {
            item.qty--;
            if (item.qty <= 0) {
                CartManager.items.remove(item);
            }
            notifyDataSetChanged();
            listener.onChanged();
        });

        return convertView;
    }
}
