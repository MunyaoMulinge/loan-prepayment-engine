package com.presta.loanengine.service.strategy;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public final class EmiCalculator {

    public static final int MONETARY_SCALE = 2;
    public static final int INTERMEDIATE_SCALE = 20;
    public static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_EVEN;
    private static final MathContext MC = new MathContext(INTERMEDIATE_SCALE, ROUNDING_MODE);

    private EmiCalculator() {
    }

    public static BigDecimal monthlyRate(BigDecimal annualInterestRate) {
        return annualInterestRate
                .divide(BigDecimal.valueOf(12), INTERMEDIATE_SCALE, ROUNDING_MODE)
                .divide(BigDecimal.valueOf(100), INTERMEDIATE_SCALE, ROUNDING_MODE);
    }

    public static BigDecimal calculateEmi(BigDecimal principal, BigDecimal monthlyRate, int tenorMonths) {
        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(BigDecimal.valueOf(tenorMonths), MONETARY_SCALE, ROUNDING_MODE);
        }

        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
        BigDecimal onePlusRN = onePlusR.pow(tenorMonths, MC);

        BigDecimal numerator = principal.multiply(monthlyRate).multiply(onePlusRN);
        BigDecimal denominator = onePlusRN.subtract(BigDecimal.ONE);

        return numerator.divide(denominator, MONETARY_SCALE, ROUNDING_MODE);
    }

    public static int calculateTenor(BigDecimal principal, BigDecimal emi, BigDecimal monthlyRate) {
        int months = 0;
        BigDecimal balance = principal;

        while (balance.compareTo(BigDecimal.ZERO) > 0 && months < 1000) {
            BigDecimal interest = balance.multiply(monthlyRate)
                    .setScale(MONETARY_SCALE, ROUNDING_MODE);
            BigDecimal principalComponent = emi.subtract(interest);

            if (principalComponent.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("EMI does not cover interest; tenor cannot be calculated");
            }

            balance = balance.subtract(principalComponent);
            months++;
        }

        return months;
    }
}
