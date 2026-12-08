package ua.edu.taxes.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import ua.edu.taxes.TestData;
import ua.edu.taxes.config.TaxSettings;
import ua.edu.taxes.model.Taxpayer;
import ua.edu.taxes.model.income.AdditionalJobIncome;
import ua.edu.taxes.model.income.FinancialAidIncome;
import ua.edu.taxes.model.income.Income;
import ua.edu.taxes.model.income.MainJobIncome;
import ua.edu.taxes.model.income.MoneyGiftIncome;
import ua.edu.taxes.model.income.PropertySaleIncome;
import ua.edu.taxes.model.income.PropertyType;
import ua.edu.taxes.model.tax.MilitaryLevy;
import ua.edu.taxes.model.tax.PersonalIncomeTax;
import ua.edu.taxes.model.tax.Tax;

public class TaxCalculatorTest {
    private TaxCalculator calculator;
    private Taxpayer taxpayer;

    @Before
    public void setUp() {
        calculator = new TaxCalculator(TestData.settings());
        taxpayer = new Taxpayer("Леся", 1);
    }

    @Test
    public void noIncomesMeansNoTaxes() {
        assertTrue(calculator.calculate(taxpayer).isEmpty());
    }

    @Test
    public void salaryProducesIncomeTaxAndMilitaryLevy() {
        Income salary = new AdditionalJobIncome("Школа", new BigDecimal("50000"));
        taxpayer.addIncome(salary);

        List<Tax> taxes = calculator.calculate(taxpayer);

        assertEquals(2, taxes.size());
        assertTrue(taxes.get(0) instanceof PersonalIncomeTax);
        assertSame(salary, taxes.get(0).getIncome());
        assertEquals(new BigDecimal("9000.00"), taxes.get(0).getAmount());
        assertTrue(taxes.get(1) instanceof MilitaryLevy);
        assertEquals(new BigDecimal("2500.00"), taxes.get(1).getAmount());
    }

    @Test
    public void childBenefitReducesTaxesOfMainJob() {
        taxpayer.addIncome(new MainJobIncome("Завод", new BigDecimal("110000")));

        List<Tax> taxes = calculator.calculate(taxpayer);

        assertEquals(new BigDecimal("18000.00"), taxes.get(0).getAmount());
        assertEquals(new BigDecimal("5000.00"), taxes.get(1).getAmount());
    }

    @Test
    public void exemptIncomesProduceNoTaxes() {
        taxpayer.addIncome(new MoneyGiftIncome("Від батьків", new BigDecimal("50000"), true));
        taxpayer.addIncome(new PropertySaleIncome("Квартира", new BigDecimal("900000"),
                PropertyType.REAL_ESTATE, true));
        taxpayer.addIncome(new FinancialAidIncome("Допомога", new BigDecimal("4000")));

        assertTrue(calculator.calculate(taxpayer).isEmpty());
    }

    @Test
    public void reducedRateIsUsedForRepeatedPropertySale() {
        taxpayer.addIncome(new PropertySaleIncome("Авто", new BigDecimal("200000"),
                PropertyType.VEHICLE, false));

        List<Tax> taxes = calculator.calculate(taxpayer);

        assertEquals(new BigDecimal("10000.00"), taxes.get(0).getAmount());
        assertEquals(new BigDecimal("10000.00"), taxes.get(1).getAmount());
    }

    @Test
    public void taxesFollowTheOrderOfIncomes() {
        Income first = new AdditionalJobIncome("Школа", new BigDecimal("50000"));
        Income second = new MoneyGiftIncome("Від друга", new BigDecimal("20000"), false);
        taxpayer.addIncome(first);
        taxpayer.addIncome(second);

        List<Tax> taxes = calculator.calculate(taxpayer);

        assertEquals(4, taxes.size());
        assertSame(first, taxes.get(0).getIncome());
        assertSame(first, taxes.get(1).getIncome());
        assertSame(second, taxes.get(2).getIncome());
        assertSame(second, taxes.get(3).getIncome());
    }

    @Test
    public void calculatorReliesOnlyOnIncomeContract() {
        TaxSettings settings = TestData.settings();
        Income income = mock(Income.class);
        when(income.getTaxableAmount(settings, taxpayer)).thenReturn(new BigDecimal("1000"));
        when(income.getIncomeTaxRate(settings)).thenReturn(new BigDecimal("0.10"));
        when(income.isSubjectToMilitaryLevy()).thenReturn(false);
        taxpayer.addIncome(income);

        List<Tax> taxes = new TaxCalculator(settings).calculate(taxpayer);

        assertEquals(1, taxes.size());
        assertEquals(new BigDecimal("100.00"), taxes.get(0).getAmount());
    }

    @Test
    public void militaryLevyIsSkippedWhenItsRateIsZero() {
        TaxSettings settings = new TaxSettings(new BigDecimal("0.18"), new BigDecimal("0.05"),
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        taxpayer.addIncome(new AdditionalJobIncome("Школа", new BigDecimal("50000")));

        List<Tax> taxes = new TaxCalculator(settings).calculate(taxpayer);

        assertEquals(1, taxes.size());
        assertTrue(taxes.get(0) instanceof PersonalIncomeTax);
    }

    @Test
    public void rejectsNullArguments() {
        assertThrows(NullPointerException.class, () -> new TaxCalculator(null));
        assertThrows(NullPointerException.class, () -> calculator.calculate(null));
    }
}
