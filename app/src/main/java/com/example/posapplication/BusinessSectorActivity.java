package com.example.posapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class BusinessSectorActivity extends AppCompatActivity {

    private GridView gridSectors;
    private SessionManager session;
    private BusinessSector.SectorType selectedSector = BusinessSector.SectorType.GENERAL;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_business_sector);

        session = new SessionManager(this);
        gridSectors = findViewById(R.id.gridSectors);

        List<BusinessSector.SectorType> sectors = BusinessSector.getAllSectors();
        SectorAdapter adapter = new SectorAdapter(sectors);
        gridSectors.setAdapter(adapter);

        findViewById(R.id.btnConfirmSector).setOnClickListener(v -> {
            session.setBusinessSector(selectedSector.name());
            Toast.makeText(this, "Profile set to: " + selectedSector.title, Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private class SectorAdapter extends BaseAdapter {
        private final List<BusinessSector.SectorType> list;

        SectorAdapter(List<BusinessSector.SectorType> list) {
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
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(BusinessSectorActivity.this)
                        .inflate(R.layout.item_sector_card, parent, false);
            }

            BusinessSector.SectorType st = list.get(position);
            TextView tvEmoji = convertView.findViewById(R.id.tvSectorEmoji);
            TextView tvTitle = convertView.findViewById(R.id.tvSectorTitle);
            View container = convertView.findViewById(R.id.cardContainer);

            tvEmoji.setText(st.emoji);
            tvTitle.setText(st.title);

            boolean isSelected = st == selectedSector;
            container.setBackgroundResource(isSelected ? R.drawable.bg_chip_selected : R.drawable.bg_card);

            convertView.setOnClickListener(v -> {
                selectedSector = st;
                notifyDataSetChanged();
            });

            return convertView;
        }
    }
}
