package ua.edu.taxes;

import java.math.BigDecimal;

import ua.edu.taxes.config.TaxSettings;

public final class TestData {
    private TestData() {
    }

    public static TaxSettings settings() {
        return new TaxSettings(new BigDecimal("0.18"), new BigDecimal("0.05"),
                new BigDecimal("0.05"), new BigDecimal("10000"), new BigDecimal("4000"));
    }

    public static BigDecimal money(String value) {
        return new BigDecimal(value);
    }
}
