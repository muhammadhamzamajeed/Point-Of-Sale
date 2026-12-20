package com.example.posapplication;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;

// Fills the product grid in the store with product cards
public class ProductAdapter extends BaseAdapter {

    private final Context context;
    private final ArrayList<Product> list;

    public ProductAdapter(Context context, ArrayList<Product> list) {
        this.context = context;
        this.list = list;
    }

    @Override
    public int getCount() {
        return list.size();
    }

    @Override
    public Object getItem(int position) {
        return list.get(position);
    }

    @Override
    public long getItemId(int position) {
        return list.get(position).id;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_product_card, parent, false);
        }
        Product p = list.get(position);

        ImageView ivProductImage = convertView.findViewById(R.id.ivProductImage);
        TextView tvEmoji = convertView.findViewById(R.id.tvEmoji);

        if (p.imageUri != null && !p.imageUri.isEmpty() && ivProductImage != null) {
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
            if (tvEmoji != null) {
                tvEmoji.setVisibility(View.VISIBLE);
                tvEmoji.setText(p.emoji);
            }
        }

        ((TextView) convertView.findViewById(R.id.tvName)).setText(p.name);
        ((TextView) convertView.findViewById(R.id.tvCategory)).setText(p.category);
        ((TextView) convertView.findViewById(R.id.tvPrice)).setText(Utils.money(p.price));

        TextView tvStock = convertView.findViewById(R.id.tvStock);
        if (p.stock == 0) {
            tvStock.setText("Out of stock");
            tvStock.setTextColor(0xFFFF5252);
        } else if (p.stock <= 5) {
            tvStock.setText("Only " + p.stock + " left");
            tvStock.setTextColor(0xFFFFC400);
        } else {
            tvStock.setText(p.stock + " in stock");
            tvStock.setTextColor(0xFF00E676);
        }
        return convertView;
    }
}
