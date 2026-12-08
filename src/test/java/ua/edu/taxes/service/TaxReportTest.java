package ua.edu.taxes.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;

import ua.edu.taxes.model.Taxpayer;
import ua.edu.taxes.model.income.Income;
import ua.edu.taxes.model.income.IncomeType;
import ua.edu.taxes.model.income.MoneyGiftIncome;
import ua.edu.taxes.model.income.RoyaltyIncome;
import ua.edu.taxes.model.tax.MilitaryLevy;
import ua.edu.taxes.model.tax.PersonalIncomeTax;
import ua.edu.taxes.model.tax.Tax;

public class TaxReportTest {
    private Taxpayer taxpayer;
    private Income income;
    private Tax middle;
    private Tax smallest;
    private Tax biggest;
    private TaxReport report;

    @Before
    public void setUp() {
        income = new RoyaltyIncome("Книга", new BigDecimal("10000"));
        taxpayer = new Taxpayer("Леся", 0);
        taxpayer.addIncome(income);
        middle = new PersonalIncomeTax(income, new BigDecimal("1000"), new BigDecimal("0.18"));
        smallest = new MilitaryLevy(income, new BigDecimal("1000"), new BigDecimal("0.05"));
        biggest = new PersonalIncomeTax(income, new BigDecimal("9000"), new BigDecimal("0.18"));
        report = new TaxReport(taxpayer, Arrays.asList(middle, smallest, biggest));
    }

    @Test
    public void keepsTaxpayerAndOriginalOrder() {
        assertSame(taxpayer, report.getTaxpayer());
        assertEquals(Arrays.asList(middle, smallest, biggest), report.getTaxes());
    }

    @Test
    public void sortsByAmountAscending() {
        assertEquals(Arrays.asList(smallest, middle, biggest),
                report.getTaxesSortedByAmount(SortOrder.ASCENDING));
    }

    @Test
    public void sortsByAmountDescending() {
        assertEquals(Arrays.asList(biggest, middle, smallest),
                report.getTaxesSortedByAmount(SortOrder.DESCENDING));
    }

    @Test
    public void sortingDoesNotChangeReport() {
        report.getTaxesSortedByAmount(SortOrder.ASCENDING);

        assertEquals(Arrays.asList(middle, smallest, biggest), report.getTaxes());
    }

    @Test
    public void sumsAllTaxes() {
        assertEquals(new BigDecimal("1850.00"), report.getTotalTax());
    }

    @Test
    public void groupsTotalsByTaxName() {
        Map<String, BigDecimal> totals = report.getTotalsByTaxName();

        assertEquals(2, totals.size());
        assertEquals(new BigDecimal("1800.00"), totals.get(PersonalIncomeTax.NAME));
        assertEquals(new BigDecimal("50.00"), totals.get(MilitaryLevy.NAME));
    }

    @Test
    public void netIncomeIsIncomeWithoutTaxes() {
        assertEquals(new BigDecimal("8150.00"), report.getNetIncome());
    }

    @Test
    public void emptyReportHasZeroTotals() {
        TaxReport empty = new TaxReport(taxpayer, Collections.emptyList());

        assertEquals(BigDecimal.ZERO, empty.getTotalTax());
        assertTrue(empty.getTotalsByTaxName().isEmpty());
        assertTrue(empty.getTaxesSortedByAmount(SortOrder.ASCENDING).isEmpty());
    }

    @Test
    public void reportIsProtectedFromOutsideChanges() {
        List<Tax> source = new ArrayList<>(Arrays.asList(middle));
        TaxReport protectedReport = new TaxReport(taxpayer, source);

        source.add(biggest);

        assertEquals(1, protectedReport.getTaxes().size());
        assertThrows(UnsupportedOperationException.class,
                () -> protectedReport.getTaxes().add(biggest));
    }

    @Test
    public void findsTaxesOfOneIncome() {
        Income other = new RoyaltyIncome("Стаття", new BigDecimal("500"));
        taxpayer.addIncome(other);
        Tax otherTax = new PersonalIncomeTax(other, new BigDecimal("500"), new BigDecimal("0.18"));
        TaxReport twoIncomes = new TaxReport(taxpayer, Arrays.asList(middle, otherTax, biggest));

        assertEquals(Arrays.asList(middle, biggest), twoIncomes.getTaxesFor(income));
        assertEquals(Arrays.asList(otherTax), twoIncomes.getTaxesFor(other));
        assertEquals(new BigDecimal("90.00"), twoIncomes.getTaxFor(other));
    }

    @Test
    public void incomeWithoutTaxesHasZeroTaxAndBase() {
        Income gift = new MoneyGiftIncome("Від мами", new BigDecimal("3000"), true);
        taxpayer.addIncome(gift);

        assertTrue(report.getTaxesFor(gift).isEmpty());
        assertEquals(BigDecimal.ZERO, report.getTaxFor(gift));
        assertEquals(BigDecimal.ZERO, report.getTaxableBase(gift));
        assertEquals(new BigDecimal("3000"), report.getUntaxedAmount(gift));
    }

    @Test
    public void taxableBaseIsTheBiggestBaseOfTheIncomeTaxes() {
        assertEquals(new BigDecimal("9000"), report.getTaxableBase(income));
        assertEquals(new BigDecimal("1000"), report.getUntaxedAmount(income));
    }

    @Test
    public void untaxedAmountIsNeverNegative() {
        Income small = new RoyaltyIncome("Вірш", new BigDecimal("100"));
        taxpayer.addIncome(small);
        Tax tax = new PersonalIncomeTax(small, new BigDecimal("150"), new BigDecimal("0.18"));

        assertEquals(BigDecimal.ZERO,
                new TaxReport(taxpayer, Arrays.asList(tax)).getUntaxedAmount(small));
    }

    @Test
    public void sumsUntaxedPartsOfAllIncomes() {
        taxpayer.addIncome(new MoneyGiftIncome("Від мами", new BigDecimal("3000"), true));

        assertEquals(new BigDecimal("4000"), report.getTotalUntaxedAmount());
    }

    @Test
    public void groupsTaxesByIncomeTypeIncludingUntaxedTypes() {
        taxpayer.addIncome(new MoneyGiftIncome("Від мами", new BigDecimal("3000"), true));

        Map<IncomeType, BigDecimal> totals = report.getTotalsByIncomeType();

        assertEquals(Arrays.asList(IncomeType.ROYALTY, IncomeType.MONEY_GIFT),
                new ArrayList<>(totals.keySet()));
        assertEquals(new BigDecimal("1850.00"), totals.get(IncomeType.ROYALTY));
        assertEquals(BigDecimal.ZERO, totals.get(IncomeType.MONEY_GIFT));
    }

    @Test
    public void effectiveRateIsShareOfIncomePaidAsTaxes() {
        assertEquals(new BigDecimal("0.1850"), report.getEffectiveRate());
    }

    @Test
    public void effectiveRateIsZeroWithoutIncome() {
        TaxReport empty = new TaxReport(new Taxpayer("Без доходів", 0), Collections.emptyList());

        assertEquals(BigDecimal.ZERO, empty.getEffectiveRate());
        assertEquals(BigDecimal.ZERO, empty.getTotalUntaxedAmount());
        assertTrue(empty.getTotalsByIncomeType().isEmpty());
    }

    @Test
    public void rejectsNullArguments() {
        assertThrows(NullPointerException.class,
                () -> new TaxReport(null, Collections.emptyList()));
        assertThrows(NullPointerException.class, () -> new TaxReport(taxpayer, null));
        assertThrows(NullPointerException.class, () -> report.getTaxesSortedByAmount(null));
    }
}
