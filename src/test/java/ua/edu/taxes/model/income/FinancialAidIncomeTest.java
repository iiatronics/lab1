package ua.edu.taxes.model.income;

import static org.junit.Assert.assertEquals;

import java.math.BigDecimal;

import org.junit.Test;

import ua.edu.taxes.TestData;
import ua.edu.taxes.config.TaxSettings;
import ua.edu.taxes.model.Taxpayer;

public class FinancialAidIncomeTest {
    private final TaxSettings settings = TestData.settings();
    private final Taxpayer taxpayer = new Taxpayer("Леся", 0);

    @Test
    public void onlyExcessOverLimitIsTaxed() {
        FinancialAidIncome income = new FinancialAidIncome("Допомога", new BigDecimal("10000"));

        assertEquals(0, new BigDecimal("6000")
                .compareTo(income.getTaxableAmount(settings, taxpayer)));
        assertEquals(IncomeType.FINANCIAL_AID, income.getType());
    }

    @Test
    public void aidWithinLimitIsNotTaxed() {
        FinancialAidIncome income = new FinancialAidIncome("Допомога", new BigDecimal("3000"));

        assertEquals(BigDecimal.ZERO, income.getTaxableAmount(settings, taxpayer));
    }

    @Test
    public void aidEqualToLimitIsNotTaxed() {
        FinancialAidIncome income = new FinancialAidIncome("Допомога", new BigDecimal("4000"));

        assertEquals(0, BigDecimal.ZERO.compareTo(income.getTaxableAmount(settings, taxpayer)));
    }
}
