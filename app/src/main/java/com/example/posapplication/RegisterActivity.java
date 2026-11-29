package com.example.posapplication;

import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    EditText etFirstName, etLastName, etUsername, etPassword, etConfirm;
    TextView btnTogglePassword, btnToggleConfirm;
    Button btnRegister, btnBack;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        btnTogglePassword = findViewById(R.id.btnTogglePassword);
        btnToggleConfirm = findViewById(R.id.btnToggleConfirm);
        btnRegister = findViewById(R.id.btnRegister);
        btnBack = findViewById(R.id.btnBackToLogin);
        db = new DatabaseHelper(this);

        setupPasswordToggle(etPassword, btnTogglePassword);
        setupPasswordToggle(etConfirm, btnToggleConfirm);

        btnRegister.setOnClickListener(v -> register());
        btnBack.setOnClickListener(v -> finish());
    }

    private void setupPasswordToggle(EditText editText, TextView toggleBtn) {
        final Typeface originalTypeface = editText.getTypeface();
        toggleBtn.setOnClickListener(v -> {
            int selectionStart = editText.getSelectionStart();
            int selectionEnd = editText.getSelectionEnd();
            int inputType = editText.getInputType();
            if ((inputType & InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD) == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD) {
                editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                toggleBtn.setAlpha(0.5f);
            } else {
                editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                toggleBtn.setAlpha(1.0f);
            }
            editText.setTypeface(originalTypeface);
            if (selectionStart >= 0 && selectionEnd >= 0) {
                editText.setSelection(selectionStart, selectionEnd);
            }
        });
    }

    private void register() {
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirm = etConfirm.getText().toString();

        if (firstName.isEmpty() || lastName.isEmpty() || username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Username small letters condition check
        if (!username.matches("^[a-z0-9_.]+$")) {
            Toast.makeText(this, "Username must contain only small letters, numbers, _ or .", Toast.LENGTH_LONG).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirm)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        if (db.registerUser(firstName, lastName, username, password)) {
            Toast.makeText(this, "Account created! Please log in.", Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, "This username is already taken", Toast.LENGTH_SHORT).show();
        }
    }
}
