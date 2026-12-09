package com.example.tradingbot;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView statusText, priceText, balanceText, logText;
    private Spinner pairSpinner, strategySpinner;
    private Button startButton, stopButton;
    private Handler handler = new Handler();
    private Runnable updater;

    private String[] pairs = {"BTCUSDT", "ETHUSDT", "BNBUSDT"};
    private String[] strategies = {"SMA Crossover", "RSI", "MACD", "Bollinger Bands", "EMA Crossover"};

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.statusText);
        priceText = findViewById(R.id.priceText);
        balanceText = findViewById(R.id.balanceText);
        logText = findViewById(R.id.logText);
        pairSpinner = findViewById(R.id.pairSpinner);
        strategySpinner = findViewById(R.id.strategySpinner);
        startButton = findViewById(R.id.startButton);
        stopButton = findViewById(R.id.stopButton);

        pairSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, pairs));
        strategySpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, strategies));

        startButton.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { startBot(); } });
        stopButton.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { stopBot(); } });
        findViewById(R.id.settingsButton).setOnClickListener(new View.OnClickListener() { public void onClick(View v) { startActivity(new Intent(MainActivity.this, SettingsActivity.class)); } });
        findViewById(R.id.clearLogButton).setOnClickListener(new View.OnClickListener() { public void onClick(View v) {
            if (TradingBotService.instance != null) TradingBotService.instance.clearLog();
            logText.setText("");
        } });

        updater = new Runnable() {
            public void run() {
                refresh();
                handler.postDelayed(this, 2000);
            }
        };
    }

    private void startBot() {
        Intent i = new Intent(this, TradingBotService.class);
        i.putExtra("pair", pairs[pairSpinner.getSelectedItemPosition()]);
        i.putExtra("strategy", strategySpinner.getSelectedItemPosition());
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            startForegroundService(i);
        } else {
            startService(i);
        }
        startButton.setEnabled(false);
        stopButton.setEnabled(true);
        statusText.setText(R.string.status_running);
    }

    private void stopBot() {
        if (TradingBotService.instance != null) TradingBotService.instance.stopBot();
        startButton.setEnabled(true);
        stopButton.setEnabled(false);
        statusText.setText(R.string.status_stopped);
    }

    private void refresh() {
        if (TradingBotService.instance != null) {
            ExchangeApi api = TradingBotService.instance.getApi();
            priceText.setText(getString(R.string.price_label) + " " + api.getPrice(TradingBotService.instance.getPair()));
            balanceText.setText(getString(R.string.balance_label) + " " + String.format("%.2f", api.getBalance()));
            StringBuilder sb = new StringBuilder();
            for (String l : TradingBotService.instance.getLog()) sb.append(l).append("\n");
            if (sb.length() == 0) sb.append(getString(R.string.no_trades));
            logText.setText(sb.toString());
            statusText.setText(TradingBotService.isRunning ? R.string.status_running : R.string.status_stopped);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.post(updater);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(updater);
    }
}
