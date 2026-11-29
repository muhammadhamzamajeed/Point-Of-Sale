package com.example.posapplication;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class OrdersActivity extends AppCompatActivity {

    DatabaseHelper db;
    ArrayList<Order> orders = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

        db = new DatabaseHelper(this);
        orders.addAll(db.getAllOrders());

        ((TextView) findViewById(R.id.tvRevenue)).setText(Utils.money(db.getTotalRevenue()));
        ((TextView) findViewById(R.id.tvOrderCount)).setText(orders.size() + " orders");
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        ListView listOrders = findViewById(R.id.listOrders);
        listOrders.setAdapter(new OrderAdapter());
        listOrders.setEmptyView(findViewById(R.id.tvEmpty));

        // Tap an order = see what was in it
        listOrders.setOnItemClickListener((parent, view, position, id) -> {
            Order o = orders.get(position);
            new AlertDialog.Builder(this, R.style.SpDialog)
                    .setTitle("Order #" + o.id)
                    .setMessage(db.getOrderItemsText(o.id) + "\n\nTotal: " + Utils.money(o.total))
                    .setPositiveButton("Close", null)
                    .show();
        });
    }

    class OrderAdapter extends ArrayAdapter<Order> {

        OrderAdapter() {
            super(OrdersActivity.this, 0, orders);
        }

        @NonNull
        @Override
        public View getView(int position, View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(R.layout.item_order, parent, false);
            }
            Order o = getItem(position);

            ((TextView) convertView.findViewById(R.id.tvOrderId)).setText("Order #" + o.id);
            ((TextView) convertView.findViewById(R.id.tvDate)).setText(o.date);
            ((TextView) convertView.findViewById(R.id.tvTotal)).setText(Utils.money(o.total));
            ((TextView) convertView.findViewById(R.id.tvItems)).setText(o.itemCount + (o.itemCount == 1 ? " item" : " items"));
            return convertView;
        }
    }
}