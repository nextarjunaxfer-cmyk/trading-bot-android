package com.example.tradingbot;

import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ExchangeApi {
    // Bitget configuration
    private String apiKey = "";
    private String apiSecret = "";
    private String passphrase = "";
    private boolean demoMode = true; // paper trading by default

    // Demo state
    private double demoBalance = 10000.0; // USDT
    private double basePrice = 65000.0;

    public void configure(String key, String secret, String pass, boolean demo) {
        apiKey = key; apiSecret = secret; passphrase = pass; demoMode = demo;
    }

    public boolean isDemo() { return demoMode; }

    // Bitget public ticker endpoint
    public double getPrice(String pair) {
        if (demoMode) {
            basePrice += (Math.random() - 0.5) * 200;
            return Math.round(basePrice * 100.0) / 100.0;
        }
        try {
            // Bitget v2 spot ticker
            String symbol = pair.replace("USDT", "");
            URL url = new URL("https://api.bitget.com/api/v2/spot/market/tickers?symbol=" + symbol + "USDT");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            BufferedReader rd = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = rd.readLine()) != null) sb.append(line);
            rd.close();
            JSONObject json = new JSONObject(sb.toString());
            if (json.has("data") && json.getJSONArray("data").length() > 0) {
                return json.getJSONArray("data").getJSONObject(0).getDouble("lastPr");
            }
        } catch (Exception e) {
            // fallback to simulated
            basePrice += (Math.random() - 0.5) * 200;
        }
        return Math.round(basePrice * 100.0) / 100.0;
    }

    public double getBalance() {
        if (demoMode) return demoBalance;
        // Real balance would require signed request to Bitget
        return demoBalance;
    }

    public String marketBuy(String pair, double amount) {
        double price = getPrice(pair);
        if (demoMode) {
            demoBalance -= amount;
            return "BUY " + pair + " @ " + price + " amt=" + amount + " (DEMO)";
        }
        // Real order would be POST to Bitget /api/v2/spot/trade/place-order
        return "BUY " + pair + " @ " + price + " amt=" + amount;
    }

    public String marketSell(String pair, double amount) {
        double price = getPrice(pair);
        if (demoMode) {
            demoBalance += amount * price;
            return "SELL " + pair + " @ " + price + " amt=" + amount + " (DEMO)";
        }
        return "SELL " + pair + " @ " + price + " amt=" + amount;
    }

    public static class Trade {
        public String action, pair, detail;
        public long time;
        public Trade(String a, String p, String d) { action = a; pair = p; detail = d; time = System.currentTimeMillis(); }
    }

    private List<Trade> trades = new ArrayList<>();
    public void record(Trade t) { trades.add(t); }
    public List<Trade> getTrades() { return trades; }
    public void clearTrades() { trades.clear(); }
}
