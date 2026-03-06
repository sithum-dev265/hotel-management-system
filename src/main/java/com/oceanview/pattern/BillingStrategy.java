package com.oceanview.pattern;

/**
 * STRATEGY DESIGN PATTERN - Interface
 * Defines a family of billing algorithms (discount strategies).
 * Allows the billing calculation to vary independently from clients that use it.
 */
public interface BillingStrategy {
    double calculateDiscount(double baseAmount, int nights);
    String getStrategyName();
}
