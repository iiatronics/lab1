package ua.edu.taxes.model.income;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;

import org.junit.Test;

import ua.edu.taxes.TestData;
import ua.edu.taxes.config.TaxSettings;

public class PropertySaleIncomeTest {
    private static final BigDecimal PRICE = new BigDecimal("250000");

    private final TaxSettings settings = TestData.settings();

    @Test
    public void firstSaleInYearIsNotTaxed() {
        PropertySaleIncome income =
                new PropertySaleIncome("Квартира", PRICE, PropertyType.REAL_ESTATE, true);

        assertEquals(BigDecimal.ZERO, income.getIncomeTaxRate(settings));
        assertFalse(income.isSubjectToMilitaryLevy());
        assertTrue(income.isFirstSaleInYear());
    }

    @Test
    public void nextSaleIsTaxedWithReducedRateAndLevy() {
        PropertySaleIncome income =
                new PropertySaleIncome("Авто", PRICE, PropertyType.VEHICLE, false);

        assertEquals(settings.getReducedIncomeTaxRate(), income.getIncomeTaxRate(settings));
        assertTrue(income.isSubjectToMilitaryLevy());
        assertFalse(income.isFirstSaleInYear());
    }

    @Test
    public void storesTypeAndPropertyType() {
        PropertySaleIncome income =
                new PropertySaleIncome("Авто", PRICE, PropertyType.VEHICLE, false);

        assertEquals(IncomeType.PROPERTY_SALE, income.getType());
        assertEquals(PropertyType.VEHICLE, income.getPropertyType());
    }

    @Test
    public void rejectsNullPropertyType() {
        assertThrows(NullPointerException.class,
                () -> new PropertySaleIncome("Авто", PRICE, null, false));
    }
}
