package ua.edu.taxes.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;

import ua.edu.taxes.exception.DataLoadException;
import ua.edu.taxes.io.TaxpayerRepository;
import ua.edu.taxes.model.Taxpayer;
import ua.edu.taxes.model.income.Income;
import ua.edu.taxes.model.income.RoyaltyIncome;
import ua.edu.taxes.model.tax.PersonalIncomeTax;
import ua.edu.taxes.model.tax.Tax;

public class TaxReportServiceTest {
    private TaxpayerRepository repository;
    private TaxCalculator calculator;
    private TaxReportService service;

    @Before
    public void setUp() {
        repository = mock(TaxpayerRepository.class);
        calculator = mock(TaxCalculator.class);
        service = new TaxReportService(repository, calculator);
    }

    @Test
    public void buildsReportFromLoadedTaxpayerAndCalculatedTaxes() {
        Income income = new RoyaltyIncome("Книга", new BigDecimal("1000"));
        Taxpayer taxpayer = new Taxpayer("Леся", 0);
        taxpayer.addIncome(income);
        List<Tax> taxes = Collections.singletonList(
                new PersonalIncomeTax(income, new BigDecimal("1000"), new BigDecimal("0.18")));
        when(repository.load()).thenReturn(taxpayer);
        when(calculator.calculate(taxpayer)).thenReturn(taxes);

        TaxReport report = service.buildReport();

        assertSame(taxpayer, report.getTaxpayer());
        assertEquals(taxes, report.getTaxes());
        InOrder order = inOrder(repository, calculator);
        order.verify(repository).load();
        order.verify(calculator).calculate(taxpayer);
    }

    @Test
    public void doesNotCalculateWhenTaxpayerCannotBeLoaded() {
        when(repository.load()).thenThrow(new DataLoadException("no file"));

        assertThrows(DataLoadException.class, service::buildReport);

        verifyNoInteractions(calculator);
    }

    @Test
    public void rejectsNullArguments() {
        assertThrows(NullPointerException.class, () -> new TaxReportService(null, calculator));
        assertThrows(NullPointerException.class, () -> new TaxReportService(repository, null));
    }
}
