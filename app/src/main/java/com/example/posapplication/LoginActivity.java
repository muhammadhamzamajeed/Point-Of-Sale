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

public class LoginActivity extends AppCompatActivity {

    EditText etUsername, etPassword;
    Button btnLogin, btnGoRegister, btnGoogleSignIn;
    TextView btnTogglePassword;
    DatabaseHelper db;
    SessionManager session;

    private GoogleSignInClient googleSignInClient;
    private ActivityResultLauncher<Intent> googleSignInLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);
        if (session.isLoggedIn()) {      // already logged in? skip this screen
            goHome();
            return;
        }

        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnTogglePassword = findViewById(R.id.btnTogglePassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoRegister = findViewById(R.id.btnGoRegister);
        btnGoogleSignIn = findViewById(R.id.btnGoogleSignIn);
        db = new DatabaseHelper(this);

        // Google Sign-In options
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

        final Typeface originalTypeface = etPassword.getTypeface();
        btnTogglePassword.setOnClickListener(v -> {
            int selectionStart = etPassword.getSelectionStart();
            int selectionEnd = etPassword.getSelectionEnd();
            int inputType = etPassword.getInputType();
            if ((inputType & InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD) == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD) {
                etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                btnTogglePassword.setAlpha(0.5f);
            } else {
                etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                btnTogglePassword.setAlpha(1.0f);
            }
            etPassword.setTypeface(originalTypeface);
            if (selectionStart >= 0 && selectionEnd >= 0) {
                etPassword.setSelection(selectionStart, selectionEnd);
            }
        });

        btnLogin.setOnClickListener(v -> login());
        btnGoRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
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
                    goHome();
                }
            }
        } catch (ApiException e) {
            Toast.makeText(this, "Google Sign-In error (Code: " + e.getStatusCode() + ")", Toast.LENGTH_SHORT).show();
        }
    }

    private void login() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Enter your username and password", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] user = db.loginUser(username, password);
        if (user == null) {
            Toast.makeText(this, "Wrong username or password", Toast.LENGTH_SHORT).show();
        } else {
            session.login(Integer.parseInt(user[0]), user[1], user[2], user[3]);
            goHome();
        }
    }

    private void goHome() {
        startActivity(new Intent(this, HomeActivity.class));
        finish();
    }
}
