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

    public static class MacdStrategy implements Strategy {
        public String name() { return "MACD"; }
        public String evaluate(double[] prices) {
            if (prices.length < 26) return "HOLD";
            double ema12 = ema(prices, 12);
            double ema26 = ema(prices, 26);
            double macd = ema12 - ema26;
            double signal = macd * 0.9; // simplified signal line
            if (macd > signal && macd > 0) return "BUY";
            if (macd < signal && macd < 0) return "SELL";
            return "HOLD";
        }
        private double ema(double[] p, int period) {
            double k = 2.0 / (period + 1);
            double e = p[0];
            for (int i = 1; i < p.length; i++) e = p[i] * k + e * (1 - k);
            return e;
        }
    }

    public static class BollingerStrategy implements Strategy {
        public String name() { return "Bollinger Bands"; }
        public String evaluate(double[] prices) {
            if (prices.length < 20) return "HOLD";
            int n = prices.length;
            double sum = 0;
            for (int i = n - 20; i < n; i++) sum += prices[i];
            double sma = sum / 20;
            double var = 0;
            for (int i = n - 20; i < n; i++) var += (prices[i] - sma) * (prices[i] - sma);
            double std = Math.sqrt(var / 20);
            double upper = sma + 2 * std;
            double lower = sma - 2 * std;
            double last = prices[n - 1];
            if (last < lower) return "BUY";
            if (last > upper) return "SELL";
            return "HOLD";
        }
    }

    public static class EmaCrossoverStrategy implements Strategy {
        public String name() { return "EMA Crossover"; }
        public String evaluate(double[] prices) {
            if (prices.length < 21) return "HOLD";
            double ema9 = ema(prices, 9);
            double ema21 = ema(prices, 21);
            if (ema9 > ema21 * 1.001) return "BUY";
            if (ema9 < ema21 * 0.999) return "SELL";
            return "HOLD";
        }
        private double ema(double[] p, int period) {
            double k = 2.0 / (period + 1);
            double e = p[0];
            for (int i = 1; i < p.length; i++) e = p[i] * k + e * (1 - k);
            return e;
        }
    }

    public static Strategy[] all() {
        return new Strategy[] { new SmaCrossover(), new RsiStrategy(), new MacdStrategy(), new BollingerStrategy(), new EmaCrossoverStrategy() };
    }
}
