package ua.edu.taxes.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;
import java.util.Arrays;

import org.junit.Test;

import ua.edu.taxes.model.income.Income;
import ua.edu.taxes.model.income.MainJobIncome;
import ua.edu.taxes.model.income.RoyaltyIncome;

public class TaxpayerTest {
    private final Income salary = new MainJobIncome("Завод", new BigDecimal("1000.50"));
    private final Income royalty = new RoyaltyIncome("Книга", new BigDecimal("499.50"));

    @Test
    public void storesPersonalData() {
        Taxpayer taxpayer = new Taxpayer("  Шевченко Тарас ", 2);

        assertEquals("Шевченко Тарас", taxpayer.getFullName());
        assertEquals(2, taxpayer.getChildrenCount());
        assertTrue(taxpayer.getIncomes().isEmpty());
    }

    @Test
    public void addsIncomes() {
        Taxpayer taxpayer = new Taxpayer("Леся", 0);

        taxpayer.addIncome(salary);
        taxpayer.addIncomes(Arrays.asList(royalty));

        assertEquals(Arrays.asList(salary, royalty), taxpayer.getIncomes());
    }

    @Test
    public void sumsIncomes() {
        Taxpayer taxpayer = new Taxpayer("Леся", 0);
        taxpayer.addIncomes(Arrays.asList(salary, royalty));

        assertEquals(new BigDecimal("1500.00"), taxpayer.getTotalIncome());
    }

    @Test
    public void totalIncomeIsZeroWithoutIncomes() {
        assertEquals(BigDecimal.ZERO, new Taxpayer("Леся", 0).getTotalIncome());
    }

    @Test
    public void incomesCannotBeChangedFromOutside() {
        Taxpayer taxpayer = new Taxpayer("Леся", 0);

        assertThrows(UnsupportedOperationException.class,
                () -> taxpayer.getIncomes().add(salary));
    }

    @Test
    public void rejectsInvalidArguments() {
        assertThrows(NullPointerException.class, () -> new Taxpayer(null, 0));
        assertThrows(IllegalArgumentException.class, () -> new Taxpayer("  ", 0));
        assertThrows(IllegalArgumentException.class, () -> new Taxpayer("Леся", -1));
    }

    @Test
    public void rejectsNullIncome() {
        Taxpayer taxpayer = new Taxpayer("Леся", 0);

        assertThrows(NullPointerException.class, () -> taxpayer.addIncome(null));
        assertThrows(NullPointerException.class, () -> taxpayer.addIncomes(null));
    }
}
