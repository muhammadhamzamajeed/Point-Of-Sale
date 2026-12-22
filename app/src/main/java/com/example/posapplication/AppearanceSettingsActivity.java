package com.example.posapplication;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AppearanceSettingsActivity extends AppCompatActivity {

    private SessionManager session;
    private String selectedTheme = "DARK";
    private float selectedFontScale = 1.0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appearance_settings);

        session = new SessionManager(this);
        selectedTheme = session.getThemePreset();
        selectedFontScale = session.getFontScale();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnThemeDark).setOnClickListener(v -> {
            selectedTheme = "DARK";
            Toast.makeText(this, "Theme set to Dark", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnThemeLight).setOnClickListener(v -> {
            selectedTheme = "LIGHT";
            Toast.makeText(this, "Theme set to Light", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnThemeSlate).setOnClickListener(v -> {
            selectedTheme = "SLATE";
            Toast.makeText(this, "Theme set to Slate", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnFontSmall).setOnClickListener(v -> {
            selectedFontScale = 0.9f;
            Toast.makeText(this, "Font Scale: Small (0.9x)", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnFontNormal).setOnClickListener(v -> {
            selectedFontScale = 1.0f;
            Toast.makeText(this, "Font Scale: Normal (1.0x)", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnFontLarge).setOnClickListener(v -> {
            selectedFontScale = 1.15f;
            Toast.makeText(this, "Font Scale: Large (1.15x)", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnSaveAppearance).setOnClickListener(v -> {
            session.setThemePreset(selectedTheme);
            session.setFontScale(selectedFontScale);
            Toast.makeText(this, "Preferences Saved!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
