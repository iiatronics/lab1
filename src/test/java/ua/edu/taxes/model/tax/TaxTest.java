package ua.edu.taxes.model.tax;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;

import java.math.BigDecimal;

import org.junit.Test;

import ua.edu.taxes.model.income.Income;
import ua.edu.taxes.model.income.RoyaltyIncome;

public class TaxTest {
    private final Income income = new RoyaltyIncome("Книга", new BigDecimal("1000"));

    @Test
    public void amountIsBaseMultipliedByRate() {
        Tax tax = new PersonalIncomeTax(income, new BigDecimal("1000"), new BigDecimal("0.18"));

        assertEquals(new BigDecimal("180.00"), tax.getAmount());
    }

    @Test
    public void amountIsRoundedHalfUpToKopecks() {
        Tax roundedUp = new MilitaryLevy(income, new BigDecimal("0.50"), new BigDecimal("0.05"));
        Tax roundedDown = new MilitaryLevy(income, new BigDecimal("0.40"), new BigDecimal("0.05"));

        assertEquals(new BigDecimal("0.03"), roundedUp.getAmount());
        assertEquals(new BigDecimal("0.02"), roundedDown.getAmount());
    }

    @Test
    public void storesIncomeBaseAndRate() {
        BigDecimal base = new BigDecimal("900");
        BigDecimal rate = new BigDecimal("0.05");

        Tax tax = new MilitaryLevy(income, base, rate);

        assertSame(income, tax.getIncome());
        assertEquals(base, tax.getBase());
        assertEquals(rate, tax.getRate());
    }

    @Test
    public void everyTaxHasItsOwnName() {
        BigDecimal base = new BigDecimal("1000");
        BigDecimal rate = new BigDecimal("0.05");

        assertEquals(PersonalIncomeTax.NAME, new PersonalIncomeTax(income, base, rate).getName());
        assertEquals(MilitaryLevy.NAME, new MilitaryLevy(income, base, rate).getName());
    }

    @Test
    public void toStringContainsNameIncomeAndAmount() {
        Tax tax = new PersonalIncomeTax(income, new BigDecimal("1000"), new BigDecimal("0.18"));

        assertEquals("ПДФО [Книга]: 180.00", tax.toString());
    }

    @Test
    public void rejectsInvalidArguments() {
        BigDecimal valid = BigDecimal.ONE;
        BigDecimal negative = new BigDecimal("-1");

        assertThrows(NullPointerException.class, () -> new MilitaryLevy(null, valid, valid));
        assertThrows(NullPointerException.class, () -> new MilitaryLevy(income, null, valid));
        assertThrows(NullPointerException.class, () -> new MilitaryLevy(income, valid, null));
        assertThrows(IllegalArgumentException.class,
                () -> new MilitaryLevy(income, negative, valid));
        assertThrows(IllegalArgumentException.class,
                () -> new MilitaryLevy(income, valid, negative));
    }
}
