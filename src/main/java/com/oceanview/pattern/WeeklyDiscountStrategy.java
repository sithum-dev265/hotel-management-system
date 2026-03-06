package com.oceanview.pattern;

public class WeeklyDiscountStrategy implements BillingStrategy {
    @Override
    public double calculateDiscount(double baseAmount, int nights) {
        if (nights >= 7) return baseAmount * 0.05; // 5% for 7+ nights
        return 0.0;
    }
    @Override
    public String getStrategyName() { return "Weekly Discount (5%)"; }
}
