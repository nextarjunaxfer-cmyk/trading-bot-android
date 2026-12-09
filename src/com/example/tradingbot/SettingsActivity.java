package com.example.tradingbot;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.view.View;
import android.widget.Toast;

public class SettingsActivity extends Activity {
    private EditText apiKeyInput, apiSecretInput;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_settings);

        apiKeyInput = findViewById(R.id.apiKeyInput);
        apiSecretInput = findViewById(R.id.apiSecretInput);

        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        apiKeyInput.setText(prefs.getString("api_key", ""));
        apiSecretInput.setText(prefs.getString("api_secret", ""));

        Button save = findViewById(R.id.saveButton);
        save.setOnClickListener(new View.OnClickListener() { public void onClick(View v) {
            prefs.edit()
                .putString("api_key", apiKeyInput.getText().toString())
                .putString("api_secret", apiSecretInput.getText().toString())
                .apply();
            Toast.makeText(SettingsActivity.this, R.string.settings_saved, Toast.LENGTH_SHORT).show();
            finish();
        } });
    }
}
