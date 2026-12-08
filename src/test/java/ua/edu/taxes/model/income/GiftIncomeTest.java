package ua.edu.taxes.model.income;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;

import org.junit.Test;

import ua.edu.taxes.TestData;
import ua.edu.taxes.config.TaxSettings;

public class GiftIncomeTest {
    private static final BigDecimal VALUE = new BigDecimal("50000");

    private final TaxSettings settings = TestData.settings();

    @Test
    public void giftFromCloseRelativeIsNotTaxed() {
        GiftIncome income = new MoneyGiftIncome("Від батьків", VALUE, true);

        assertEquals(BigDecimal.ZERO, income.getIncomeTaxRate(settings));
        assertFalse(income.isSubjectToMilitaryLevy());
        assertTrue(income.isFromCloseRelative());
    }

    @Test
    public void giftFromOtherPersonIsTaxedWithReducedRateAndLevy() {
        GiftIncome income = new MoneyGiftIncome("Від друга", VALUE, false);

        assertEquals(settings.getReducedIncomeTaxRate(), income.getIncomeTaxRate(settings));
        assertTrue(income.isSubjectToMilitaryLevy());
        assertFalse(income.isFromCloseRelative());
    }

    @Test
    public void moneyGiftHasItsType() {
        assertEquals(IncomeType.MONEY_GIFT,
                new MoneyGiftIncome("Від друга", VALUE, false).getType());
    }

    @Test
    public void propertyGiftFollowsTheSameRules() {
        PropertyGiftIncome fromRelative =
                new PropertyGiftIncome("Ділянка", VALUE, PropertyType.LAND, true);
        PropertyGiftIncome fromFriend =
                new PropertyGiftIncome("Ділянка", VALUE, PropertyType.LAND, false);

        assertEquals(BigDecimal.ZERO, fromRelative.getIncomeTaxRate(settings));
        assertEquals(settings.getReducedIncomeTaxRate(), fromFriend.getIncomeTaxRate(settings));
        assertEquals(IncomeType.PROPERTY_GIFT, fromFriend.getType());
        assertEquals(PropertyType.LAND, fromFriend.getPropertyType());
    }

    @Test
    public void propertyGiftRejectsNullPropertyType() {
        assertThrows(NullPointerException.class,
                () -> new PropertyGiftIncome("Ділянка", VALUE, null, true));
    }
}
