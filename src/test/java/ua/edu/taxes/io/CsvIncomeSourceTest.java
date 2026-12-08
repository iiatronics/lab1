package ua.edu.taxes.io;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import org.junit.Test;

import ua.edu.taxes.exception.DataLoadException;
import ua.edu.taxes.model.income.Income;
import ua.edu.taxes.model.income.RoyaltyIncome;

public class CsvIncomeSourceTest {
    @Test
    public void passesEveryRecordToFactory() {
        IncomeFactory factory = mock(IncomeFactory.class);
        Income first = new RoyaltyIncome("Книга", BigDecimal.TEN);
        Income second = new RoyaltyIncome("Пісня", BigDecimal.ONE);
        when(factory.create("ROYALTY;Книга;10")).thenReturn(first);
        when(factory.create("ROYALTY;Пісня;1")).thenReturn(second);
        String text = "# comment\n\n  ROYALTY;Книга;10  \nROYALTY;Пісня;1\n";

        List<Income> incomes =
                new CsvIncomeSource(ReaderSuppliers.text(text), factory).loadIncomes();

        assertEquals(2, incomes.size());
        assertSame(first, incomes.get(0));
        assertSame(second, incomes.get(1));
        verify(factory).create("ROYALTY;Книга;10");
        verify(factory).create("ROYALTY;Пісня;1");
        verifyNoMoreInteractions(factory);
    }

    @Test
    public void returnsEmptyListForEmptySource() {
        List<Income> incomes =
                new CsvIncomeSource(ReaderSuppliers.text(""), new IncomeFactory()).loadIncomes();

        assertTrue(incomes.isEmpty());
    }

    @Test
    public void loadsBundledIncomes() {
        List<Income> incomes = new CsvIncomeSource(
                ReaderSuppliers.classpath("incomes.csv"), new IncomeFactory()).loadIncomes();

        assertEquals(13, incomes.size());
    }

    @Test
    public void failsWhenSourceCannotBeRead() {
        CsvIncomeSource source = new CsvIncomeSource(() -> {
            throw new IOException("disk error");
        }, new IncomeFactory());

        assertThrows(DataLoadException.class, source::loadIncomes);
    }

    @Test
    public void rejectsNullArguments() {
        assertThrows(NullPointerException.class,
                () -> new CsvIncomeSource(null, new IncomeFactory()));
        assertThrows(NullPointerException.class,
                () -> new CsvIncomeSource(ReaderSuppliers.text(""), null));
    }
}
