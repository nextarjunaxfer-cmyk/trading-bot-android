package com.example.tradingbot;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class TradingBotService extends Service {
    private static final String CHANNEL_ID = "trading_bot_channel";
    private boolean running = false;
    private Thread worker;
    private ExchangeApi api = new ExchangeApi();
    private void loadSettings() {
        android.content.SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        api.configure(
            prefs.getString("api_key", ""),
            prefs.getString("api_secret", ""),
            prefs.getString("passphrase", ""),
            prefs.getBoolean("demo_mode", true)
        );
    }
    private TradingStrategy.Strategy strategy = new TradingStrategy.SmaCrossover();
    private String pair = "BTCUSDT";
    private List<String> log = new ArrayList<>();
    public static TradingBotService instance;
    public static boolean isRunning = false;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        loadSettings();
        createChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String p = intent.getStringExtra("pair");
            if (p != null) pair = p;
            int si = intent.getIntExtra("strategy", 0);
            TradingStrategy.Strategy[] all = TradingStrategy.all();
            if (si >= 0 && si < all.length) strategy = all[si];
        }
        if (running) return START_STICKY;
        running = true;
        isRunning = true;
        startForeground(1, buildNotification("Bot berjalan..."));
        worker = new Thread(new Runnable() { public void run() { runLoop(); } });
        worker.start();
        return START_STICKY;
    }

    private void runLoop() {
        List<Double> prices = new ArrayList<>();
        while (running) {
            try {
                double price = api.getPrice(pair);
                prices.add(price);
                if (prices.size() > 30) prices.remove(0);
                double[] arr = new double[prices.size()];
                for (int i = 0; i < prices.size(); i++) arr[i] = prices.get(i);
                String signal = strategy.evaluate(arr);
                log.add(String.format("%.2f | %s | bal=%.2f", price, signal, api.getBalance()));
                if (signal.equals("BUY")) {
                    ExchangeApi.Trade t = new ExchangeApi.Trade("BUY", pair, api.marketBuy(pair, 50));
                    api.record(t);
                    log.add("  -> " + t.detail);
                } else if (signal.equals("SELL")) {
                    ExchangeApi.Trade t = new ExchangeApi.Trade("SELL", pair, api.marketSell(pair, 0.001));
                    api.record(t);
                    log.add("  -> " + t.detail);
                }
                updateNotification("Harga: " + price + " | " + signal);
                Thread.sleep(5000);
            } catch (Exception e) {
                log.add("Error: " + e.getMessage());
                try { Thread.sleep(5000); } catch (InterruptedException ignored) {}
            }
        }
    }

    public void stopBot() {
        running = false;
        isRunning = false;
        if (worker != null) worker.interrupt();
        stopForeground(true);
        stopSelf();
    }

    public List<String> getLog() { return new ArrayList<>(log); }
    public void clearLog() { log.clear(); api.clearTrades(); }
    public ExchangeApi getApi() { return api; }
    public String getPair() { return pair; }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(CHANNEL_ID, "Trading Bot", NotificationManager.IMPORTANCE_LOW);
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(ch);
        }
    }

    private Notification buildNotification(String text) {
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            b = new Notification.Builder(this, CHANNEL_ID);
        } else {
            b = new Notification.Builder(this);
        }
        return b.setContentTitle("Trading Bot").setContentText(text).setSmallIcon(android.R.drawable.ic_menu_info_details).build();
    }

    private void updateNotification(String text) {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm != null) nm.notify(1, buildNotification(text));
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public void onDestroy() {
        running = false;
        isRunning = false;
        instance = null;
        super.onDestroy();
    }
}
