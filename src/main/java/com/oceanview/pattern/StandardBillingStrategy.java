package com.oceanview.pattern;

public class StandardBillingStrategy implements BillingStrategy {
    @Override
    public double calculateDiscount(double baseAmount, int nights) {
        return 0.0; // No discount
    }
    @Override
    public String getStrategyName() { return "Standard Rate"; }
}
