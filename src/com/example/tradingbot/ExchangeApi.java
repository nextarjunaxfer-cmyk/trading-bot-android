package com.example.tradingbot;

import java.util.ArrayList;
import java.util.List;

public class ExchangeApi {
    // Mock exchange API for demo. Replace with real Binance REST calls.
    private double basePrice = 65000.0;
    private double balance = 1000.0; // USDT

    public double getPrice(String pair) {
        // Simulate small price movement
        basePrice += (Math.random() - 0.5) * 200;
        return Math.round(basePrice * 100.0) / 100.0;
    }

    public double getBalance() { return balance; }

    public String marketBuy(String pair, double amount) {
        double price = getPrice(pair);
        balance -= amount;
        return "BUY " + pair + " @ " + price + " amt=" + amount;
    }

    public String marketSell(String pair, double amount) {
        double price = getPrice(pair);
        balance += amount * price;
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
