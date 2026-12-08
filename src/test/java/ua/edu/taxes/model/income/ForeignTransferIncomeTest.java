package ua.edu.taxes.model.income;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;

import org.junit.Test;

import ua.edu.taxes.TestData;
import ua.edu.taxes.config.TaxSettings;
import ua.edu.taxes.model.Taxpayer;

public class ForeignTransferIncomeTest {
    private static final BigDecimal AMOUNT = new BigDecimal("60000");

    private final TaxSettings settings = TestData.settings();

    @Test
    public void storesCountry() {
        ForeignTransferIncome income = new ForeignTransferIncome("Переклад", AMOUNT, " Польща ");

        assertEquals("Польща", income.getCountry());
        assertEquals(IncomeType.FOREIGN_TRANSFER, income.getType());
    }

    @Test
    public void isTaxedInFull() {
        ForeignTransferIncome income = new ForeignTransferIncome("Переклад", AMOUNT, "Польща");

        assertEquals(AMOUNT, income.getTaxableAmount(settings, new Taxpayer("Леся", 3)));
        assertEquals(settings.getIncomeTaxRate(), income.getIncomeTaxRate(settings));
        assertTrue(income.isSubjectToMilitaryLevy());
    }

    @Test
    public void rejectsInvalidCountry() {
        assertThrows(NullPointerException.class,
                () -> new ForeignTransferIncome("Переклад", AMOUNT, null));
        assertThrows(IllegalArgumentException.class,
                () -> new ForeignTransferIncome("Переклад", AMOUNT, " "));
    }
}
