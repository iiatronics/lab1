package ua.edu.taxes.io;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import ua.edu.taxes.exception.DataLoadException;
import ua.edu.taxes.model.Taxpayer;
import ua.edu.taxes.model.income.Income;
import ua.edu.taxes.model.income.MainJobIncome;
import ua.edu.taxes.model.income.RoyaltyIncome;

public class FileTaxpayerRepositoryTest {
    private IncomeSource incomeSource;

    @Before
    public void setUp() {
        incomeSource = mock(IncomeSource.class);
        when(incomeSource.loadIncomes()).thenReturn(Collections.emptyList());
    }

    @Test
    public void loadsPersonalDataAndIncomes() {
        List<Income> incomes = Arrays.asList(
                new MainJobIncome("Завод", new BigDecimal("1000")),
                new RoyaltyIncome("Книга", new BigDecimal("500")));
        when(incomeSource.loadIncomes()).thenReturn(incomes);
        String data = "taxpayer.name=Шевченко Тарас\ntaxpayer.children=3\n";

        Taxpayer taxpayer =
                new FileTaxpayerRepository(ReaderSuppliers.text(data), incomeSource).load();

        assertEquals("Шевченко Тарас", taxpayer.getFullName());
        assertEquals(3, taxpayer.getChildrenCount());
        assertEquals(incomes, taxpayer.getIncomes());
        verify(incomeSource).loadIncomes();
    }

    @Test
    public void childrenCountIsZeroByDefault() {
        Taxpayer taxpayer = new FileTaxpayerRepository(
                ReaderSuppliers.text("taxpayer.name=Леся"), incomeSource).load();

        assertEquals(0, taxpayer.getChildrenCount());
    }

    @Test
    public void failsWhenNameIsMissing() {
        FileTaxpayerRepository repository = new FileTaxpayerRepository(
                ReaderSuppliers.text("taxpayer.children=1"), incomeSource);

        DataLoadException e = assertThrows(DataLoadException.class, repository::load);

        assertTrue(e.getMessage().contains(FileTaxpayerRepository.NAME));
        verify(incomeSource, never()).loadIncomes();
    }

    @Test
    public void failsWhenChildrenCountIsNotNumber() {
        FileTaxpayerRepository repository = new FileTaxpayerRepository(
                ReaderSuppliers.text("taxpayer.name=Леся\ntaxpayer.children=двоє"), incomeSource);

        assertThrows(DataLoadException.class, repository::load);
    }

    @Test
    public void failsWhenChildrenCountIsNegative() {
        FileTaxpayerRepository repository = new FileTaxpayerRepository(
                ReaderSuppliers.text("taxpayer.name=Леся\ntaxpayer.children=-1"), incomeSource);

        assertThrows(DataLoadException.class, repository::load);
    }

    @Test
    public void failsWhenSourceCannotBeRead() {
        FileTaxpayerRepository repository = new FileTaxpayerRepository(() -> {
            throw new IOException("disk error");
        }, incomeSource);

        assertThrows(DataLoadException.class, repository::load);
    }
}
