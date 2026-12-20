package com.example.posapplication;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;

public class RegisterActivity extends AppCompatActivity {

    EditText etFirstName, etLastName, etUsername, etPassword, etConfirm;
    TextView btnTogglePassword, btnToggleConfirm;
    Button btnRegister, btnBack, btnGoogleSignIn;
    DatabaseHelper db;
    SessionManager session;

    private GoogleSignInClient googleSignInClient;
    private ActivityResultLauncher<Intent> googleSignInLauncher;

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
        btnGoogleSignIn = findViewById(R.id.btnGoogleSignIn);
        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestProfile()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);

        googleSignInLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getData() != null) {
                        Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                        handleGoogleSignInResult(task);
                    }
                }
        );

        btnGoogleSignIn.setOnClickListener(v -> {
            Intent signInIntent = googleSignInClient.getSignInIntent();
            googleSignInLauncher.launch(signInIntent);
        });

        setupPasswordToggle(etPassword, btnTogglePassword);
        setupPasswordToggle(etConfirm, btnToggleConfirm);

        btnRegister.setOnClickListener(v -> register());
        btnBack.setOnClickListener(v -> finish());
    }

    private void handleGoogleSignInResult(Task<GoogleSignInAccount> completedTask) {
        try {
            GoogleSignInAccount account = completedTask.getResult(ApiException.class);
            if (account != null) {
                String email = account.getEmail();
                String name = account.getDisplayName();
                String firstName = account.getGivenName() != null ? account.getGivenName() : "Google";
                String lastName = account.getFamilyName() != null ? account.getFamilyName() : "User";

                String baseUsername = (email != null && email.contains("@"))
                        ? email.split("@")[0].toLowerCase().replaceAll("[^a-z0-9_.]", "")
                        : "guser";
                if (baseUsername.isEmpty()) baseUsername = "guser";

                String[] user = db.loginUser(baseUsername, "google_auth_pass");
                if (user == null) {
                    db.registerUser(firstName, lastName, baseUsername, "google_auth_pass");
                    user = db.loginUser(baseUsername, "google_auth_pass");
                }

                if (user != null) {
                    session.login(Integer.parseInt(user[0]), user[1], user[2], user[3]);
                    Toast.makeText(this, "Signed in as " + (name != null ? name : baseUsername), Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, HomeActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                }
            }
        } catch (ApiException e) {
            Toast.makeText(this, "Google Sign-In error (Code: " + e.getStatusCode() + ")", Toast.LENGTH_SHORT).show();
        }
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
