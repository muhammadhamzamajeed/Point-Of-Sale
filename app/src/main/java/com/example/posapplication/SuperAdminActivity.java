package com.example.posapplication;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;
import java.util.UUID;

public class SuperAdminActivity extends AppCompatActivity {

    private EditText etTargetClient, etActivationCode;
    private TextView tvGeneratedCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_super_admin);

        etTargetClient = findViewById(R.id.etTargetClient);
        etActivationCode = findViewById(R.id.etActivationCode);
        tvGeneratedCode = findViewById(R.id.tvGeneratedCode);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnGenerateCode).setOnClickListener(v -> {
            String client = etTargetClient.getText().toString().trim();
            if (client.isEmpty()) client = "CLIENT-101";

            String randomPart = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase(Locale.US);
            String code = "SPOS-" + client.toUpperCase(Locale.US) + "-" + randomPart;

            tvGeneratedCode.setText(code);
            etActivationCode.setText(code);
            Toast.makeText(this, "Key Generated! Hash computed on server.", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnRedeem).setOnClickListener(v -> {
            String code = etActivationCode.getText().toString().trim();
            LicenseManager.activateLicense(this, code, (success, message) -> {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            });
        });
    }
}
