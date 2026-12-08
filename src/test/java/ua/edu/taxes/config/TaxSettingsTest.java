package ua.edu.taxes.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.math.BigDecimal;

import org.junit.Test;

public class TaxSettingsTest {
    private static final BigDecimal RATE = new BigDecimal("0.18");
    private static final BigDecimal AMOUNT = new BigDecimal("1000");

    @Test
    public void storesAllValues() {
        TaxSettings settings = new TaxSettings(new BigDecimal("0.18"), new BigDecimal("0.05"),
                new BigDecimal("0.015"), new BigDecimal("18168"), new BigDecimal("4240"));

        assertEquals(new BigDecimal("0.18"), settings.getIncomeTaxRate());
        assertEquals(new BigDecimal("0.05"), settings.getReducedIncomeTaxRate());
        assertEquals(new BigDecimal("0.015"), settings.getMilitaryLevyRate());
        assertEquals(new BigDecimal("18168"), settings.getAnnualChildBenefit());
        assertEquals(new BigDecimal("4240"), settings.getFinancialAidExemption());
    }

    @Test
    public void rejectsNullValue() {
        assertThrows(NullPointerException.class,
                () -> new TaxSettings(null, RATE, RATE, AMOUNT, AMOUNT));
    }

    @Test
    public void rejectsNegativeRate() {
        assertThrows(IllegalArgumentException.class,
                () -> new TaxSettings(RATE, new BigDecimal("-0.01"), RATE, AMOUNT, AMOUNT));
    }

    @Test
    public void rejectsRateGreaterThanOne() {
        assertThrows(IllegalArgumentException.class,
                () -> new TaxSettings(RATE, RATE, new BigDecimal("1.5"), AMOUNT, AMOUNT));
    }

    @Test
    public void rejectsNegativeBenefit() {
        assertThrows(IllegalArgumentException.class,
                () -> new TaxSettings(RATE, RATE, RATE, new BigDecimal("-1"), AMOUNT));
    }

    @Test
    public void rejectsNegativeExemption() {
        assertThrows(IllegalArgumentException.class,
                () -> new TaxSettings(RATE, RATE, RATE, AMOUNT, new BigDecimal("-1")));
    }
}
