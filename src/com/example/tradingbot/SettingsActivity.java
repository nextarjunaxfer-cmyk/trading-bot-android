package com.example.tradingbot;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

public class SettingsActivity extends Activity {
    private EditText apiKeyInput, apiSecretInput, passphraseInput;
    private CheckBox demoToggle;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_settings);

        apiKeyInput = findViewById(R.id.apiKeyInput);
        apiSecretInput = findViewById(R.id.apiSecretInput);
        passphraseInput = findViewById(R.id.passphraseInput);
        demoToggle = findViewById(R.id.demoToggle);

        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        apiKeyInput.setText(prefs.getString("api_key", ""));
        apiSecretInput.setText(prefs.getString("api_secret", ""));
        passphraseInput.setText(prefs.getString("passphrase", ""));
        demoToggle.setChecked(prefs.getBoolean("demo_mode", true));

        Button save = findViewById(R.id.saveButton);
        save.setOnClickListener(new android.view.View.OnClickListener() {
            public void onClick(android.view.View v) {
                prefs.edit()
                    .putString("api_key", apiKeyInput.getText().toString())
                    .putString("api_secret", apiSecretInput.getText().toString())
                    .putString("passphrase", passphraseInput.getText().toString())
                    .putBoolean("demo_mode", demoToggle.isChecked())
                    .apply();
                Toast.makeText(SettingsActivity.this, R.string.settings_saved, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}
