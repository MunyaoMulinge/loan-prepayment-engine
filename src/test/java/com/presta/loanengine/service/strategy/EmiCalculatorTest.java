package com.presta.loanengine.service.strategy;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class EmiCalculatorTest {

    @Test
    void shouldCalculateEmiForBaseLoan() {
        BigDecimal principal = new BigDecimal("1000000");
        BigDecimal annualRate = new BigDecimal("12");
        int tenorMonths = 60;

        BigDecimal monthlyRate = EmiCalculator.monthlyRate(annualRate);
        BigDecimal emi = EmiCalculator.calculateEmi(principal, monthlyRate, tenorMonths);

        assertEquals(0, monthlyRate.compareTo(new BigDecimal("0.01")));
        assertTrue(emi.compareTo(new BigDecimal("22244")) >= 0);
        assertTrue(emi.compareTo(new BigDecimal("22245")) <= 0);
    }

    @Test
    void shouldCalculateTenorIteratively() {
        BigDecimal principal = new BigDecimal("480000");
        BigDecimal emi = new BigDecimal("22244.45");
        BigDecimal monthlyRate = new BigDecimal("0.01");

        int tenor = EmiCalculator.calculateTenor(principal, emi, monthlyRate);

        assertTrue(tenor >= 20 && tenor <= 30,
                "Expected tenor to be approximately 22-25 months, but was " + tenor);
    }
}
