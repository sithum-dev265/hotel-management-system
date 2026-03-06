package com.oceanview.pattern;

public class LongStayDiscountStrategy implements BillingStrategy {
    @Override
    public double calculateDiscount(double baseAmount, int nights) {
        if (nights >= 30) return baseAmount * 0.15; // 15% for 30+ nights
        if (nights >= 14) return baseAmount * 0.10; // 10% for 14+ nights
        if (nights >= 7) return baseAmount * 0.05;  // 5% for 7+ nights
        return 0.0;
    }
    @Override
    public String getStrategyName() { return "Long Stay Discount"; }
}
