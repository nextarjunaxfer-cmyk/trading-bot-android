package com.example.tradingbot;

import android.content.Context;
import android.content.SharedPreferences;

public class TradingStrategy {
    public interface Strategy {
        String name();
        // returns: "BUY", "SELL", or "HOLD"
        String evaluate(double[] prices);
    }

    public static class SmaCrossover implements Strategy {
        public String name() { return "SMA Crossover"; }
        public String evaluate(double[] prices) {
            if (prices.length < 20) return "HOLD";
            double shortSma = 0, longSma = 0;
            int n = prices.length;
            for (int i = n - 5; i < n; i++) shortSma += prices[i];
            shortSma /= 5;
            for (int i = n - 20; i < n; i++) longSma += prices[i];
            longSma /= 20;
            if (shortSma > longSma * 1.001) return "BUY";
            if (shortSma < longSma * 0.999) return "SELL";
            return "HOLD";
        }
    }

    public static class RsiStrategy implements Strategy {
        public String name() { return "RSI"; }
        public String evaluate(double[] prices) {
            if (prices.length < 15) return "HOLD";
            int n = prices.length;
            double gain = 0, loss = 0;
            for (int i = n - 14; i < n; i++) {
                double diff = prices[i] - prices[i - 1];
                if (diff > 0) gain += diff; else loss -= diff;
            }
            if (loss == 0) return "BUY";
            double rs = gain / loss;
            double rsi = 100 - (100 / (1 + rs));
            if (rsi < 30) return "BUY";
            if (rsi > 70) return "SELL";
            return "HOLD";
        }
    }

    public static Strategy[] all() {
        return new Strategy[] { new SmaCrossover(), new RsiStrategy() };
    }
}
