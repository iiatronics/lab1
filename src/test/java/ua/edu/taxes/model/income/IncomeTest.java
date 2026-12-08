package ua.edu.taxes.model.income;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;

import org.junit.Test;

import ua.edu.taxes.TestData;
import ua.edu.taxes.config.TaxSettings;
import ua.edu.taxes.model.Taxpayer;

public class IncomeTest {
    private final TaxSettings settings = TestData.settings();
    private final Taxpayer taxpayer = new Taxpayer("Леся", 2);

    @Test
    public void storesDescriptionAndAmount() {
        Income income = new RoyaltyIncome("  Книга ", new BigDecimal("35000"));

        assertEquals("Книга", income.getDescription());
        assertEquals(new BigDecimal("35000"), income.getAmount());
        assertEquals(IncomeType.ROYALTY, income.getType());
    }

    @Test
    public void wholeAmountIsTaxedWithBasicRateByDefault() {
        Income income = new RoyaltyIncome("Книга", new BigDecimal("35000"));

        assertEquals(new BigDecimal("35000"), income.getTaxableAmount(settings, taxpayer));
        assertEquals(settings.getIncomeTaxRate(), income.getIncomeTaxRate(settings));
        assertTrue(income.isSubjectToMilitaryLevy());
    }

    @Test
    public void toStringContainsTypeDescriptionAndAmount() {
        String text = new RoyaltyIncome("Книга", new BigDecimal("35000")).toString();

        assertEquals("Авторська винагорода: Книга (35000)", text);
    }

    @Test
    public void rejectsNullArguments() {
        assertThrows(NullPointerException.class,
                () -> new RoyaltyIncome(null, BigDecimal.ONE));
        assertThrows(NullPointerException.class, () -> new RoyaltyIncome("Книга", null));
    }

    @Test
    public void rejectsBlankDescription() {
        assertThrows(IllegalArgumentException.class,
                () -> new RoyaltyIncome("   ", BigDecimal.ONE));
    }

    @Test
    public void rejectsZeroAndNegativeAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> new RoyaltyIncome("Книга", BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> new RoyaltyIncome("Книга", new BigDecimal("-1")));
    }

    @Test
    public void everyTypeAndPropertyTypeHasTitle() {
        for (IncomeType type : IncomeType.values()) {
            assertTrue(!type.getTitle().isEmpty());
        }
        for (PropertyType type : PropertyType.values()) {
            assertTrue(!type.getTitle().isEmpty());
        }
    }
}
