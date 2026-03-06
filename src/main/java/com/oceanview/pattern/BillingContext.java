package com.oceanview.pattern;

/**
 * STRATEGY PATTERN - Context
 * Uses a BillingStrategy to calculate bills. Strategy can be changed at runtime.
 */
public class BillingContext {
    private BillingStrategy strategy;

    public BillingContext(BillingStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(BillingStrategy strategy) {
        this.strategy = strategy;
    }

    public double calculateTotal(double pricePerNight, int nights) {
        double base = pricePerNight * nights;
        double discount = strategy.calculateDiscount(base, nights);
        double tax = base * 0.10; // 10% VAT
        return base - discount + tax;
    }

    public double getDiscount(double pricePerNight, int nights) {
        double base = pricePerNight * nights;
        return strategy.calculateDiscount(base, nights);
    }

    public String getStrategyName() {
        return strategy.getStrategyName();
    }
}
