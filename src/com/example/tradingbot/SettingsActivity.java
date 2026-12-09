package com.example.tradingbot;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class SettingsActivity extends Activity {
    private EditText apiKeyInput, apiSecretInput, passphraseInput;
    private CheckBox demoToggle, showSecretToggle;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_settings);

        apiKeyInput = findViewById(R.id.apiKeyInput);
        apiSecretInput = findViewById(R.id.apiSecretInput);
        passphraseInput = findViewById(R.id.passphraseInput);
        demoToggle = findViewById(R.id.demoToggle);
        showSecretToggle = findViewById(R.id.showSecretToggle);

        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        apiKeyInput.setText(prefs.getString("api_key", ""));
        apiSecretInput.setText(prefs.getString("api_secret", ""));
        passphraseInput.setText(prefs.getString("passphrase", ""));
        demoToggle.setChecked(prefs.getBoolean("demo_mode", true));

        showSecretToggle.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(android.widget.CompoundButton cb, boolean checked) {
                apiSecretInput.setInputType(checked ? android.text.InputType.TYPE_CLASS_TEXT : android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
            }
        });

        Button save = findViewById(R.id.saveButton);
        save.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                String key = apiKeyInput.getText().toString().trim();
                String secret = apiSecretInput.getText().toString().trim();
                if (key.isEmpty()) {
                    Toast.makeText(SettingsActivity.this, "API Key tidak boleh kosong", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!demoToggle.isChecked() && secret.isEmpty()) {
                    Toast.makeText(SettingsActivity.this, "API Secret wajib untuk mode Live", Toast.LENGTH_SHORT).show();
                    return;
                }
                prefs.edit()
                    .putString("api_key", key)
                    .putString("api_secret", secret)
                    .putString("passphrase", passphraseInput.getText().toString().trim())
                    .putBoolean("demo_mode", demoToggle.isChecked())
                    .apply();
                Toast.makeText(SettingsActivity.this, R.string.settings_saved, Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        Button test = findViewById(R.id.testButton);
        test.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                new Thread(new Runnable() {
                    public void run() {
                        final boolean ok = testConnection();
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            public void run() {
                                Toast.makeText(SettingsActivity.this, ok ? "Koneksi Bitget OK" : "Koneksi gagal", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                }).start();
            }
        });
    }

    private boolean testConnection() {
        try {
            URL url = new URL("https://api.bitget.com/api/v2/spot/market/tickers?symbol=BTCUSDT");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            int code = conn.getResponseCode();
            if (code == 200) {
                BufferedReader rd = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = rd.readLine()) != null) sb.append(line);
                rd.close();
                JSONObject json = new JSONObject(sb.toString());
                return json.has("data");
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }
}
