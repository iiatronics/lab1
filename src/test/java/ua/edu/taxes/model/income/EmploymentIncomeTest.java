package ua.edu.taxes.model.income;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;

import org.junit.Test;

import ua.edu.taxes.TestData;
import ua.edu.taxes.config.TaxSettings;
import ua.edu.taxes.model.Taxpayer;

public class EmploymentIncomeTest {
    private final TaxSettings settings = TestData.settings();

    @Test
    public void mainJobIsReducedByBenefitForEveryChild() {
        MainJobIncome income = new MainJobIncome("Завод", new BigDecimal("100000"));

        BigDecimal taxable = income.getTaxableAmount(settings, new Taxpayer("Леся", 2));

        assertEquals(0, new BigDecimal("80000").compareTo(taxable));
        assertEquals(IncomeType.MAIN_JOB, income.getType());
        assertEquals("Завод", income.getEmployer());
    }

    @Test
    public void mainJobIsTaxedInFullWithoutChildren() {
        MainJobIncome income = new MainJobIncome("Завод", new BigDecimal("100000"));

        BigDecimal taxable = income.getTaxableAmount(settings, new Taxpayer("Леся", 0));

        assertEquals(0, new BigDecimal("100000").compareTo(taxable));
    }

    @Test
    public void mainJobTaxableAmountIsNeverNegative() {
        MainJobIncome income = new MainJobIncome("Завод", new BigDecimal("15000"));

        BigDecimal taxable = income.getTaxableAmount(settings, new Taxpayer("Леся", 5));

        assertEquals(BigDecimal.ZERO, taxable);
    }

    @Test
    public void mainJobUsesBasicRateAndLevy() {
        MainJobIncome income = new MainJobIncome("Завод", new BigDecimal("100000"));

        assertEquals(settings.getIncomeTaxRate(), income.getIncomeTaxRate(settings));
        assertTrue(income.isSubjectToMilitaryLevy());
    }

    @Test
    public void additionalJobHasNoChildBenefit() {
        AdditionalJobIncome income = new AdditionalJobIncome("Школа", new BigDecimal("50000"));

        BigDecimal taxable = income.getTaxableAmount(settings, new Taxpayer("Леся", 2));

        assertEquals(new BigDecimal("50000"), taxable);
        assertEquals(IncomeType.ADDITIONAL_JOB, income.getType());
        assertEquals("Школа", income.getEmployer());
    }
}
