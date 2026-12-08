package ua.edu.taxes.io;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;

import org.junit.Test;

import ua.edu.taxes.exception.DataLoadException;
import ua.edu.taxes.model.income.AdditionalJobIncome;
import ua.edu.taxes.model.income.FinancialAidIncome;
import ua.edu.taxes.model.income.ForeignTransferIncome;
import ua.edu.taxes.model.income.Income;
import ua.edu.taxes.model.income.MainJobIncome;
import ua.edu.taxes.model.income.MoneyGiftIncome;
import ua.edu.taxes.model.income.PropertyGiftIncome;
import ua.edu.taxes.model.income.PropertySaleIncome;
import ua.edu.taxes.model.income.PropertyType;
import ua.edu.taxes.model.income.RoyaltyIncome;

public class IncomeFactoryTest {
    private final IncomeFactory factory = new IncomeFactory();

    @Test
    public void createsMainJobIncome() {
        Income income = factory.create("MAIN_JOB; ТОВ Альфа ; 480000.50");

        assertTrue(income instanceof MainJobIncome);
        assertEquals("ТОВ Альфа", income.getDescription());
        assertEquals(new BigDecimal("480000.50"), income.getAmount());
    }

    @Test
    public void createsSimpleIncomes() {
        assertTrue(factory.create("ADDITIONAL_JOB;Школа;1000") instanceof AdditionalJobIncome);
        assertTrue(factory.create("ROYALTY;Книга;1000") instanceof RoyaltyIncome);
        assertTrue(factory.create("FINANCIAL_AID;Допомога;1000") instanceof FinancialAidIncome);
    }

    @Test
    public void typeIsCaseInsensitive() {
        assertTrue(factory.create("royalty;Книга;1000") instanceof RoyaltyIncome);
    }

    @Test
    public void createsPropertySaleIncome() {
        PropertySaleIncome income = (PropertySaleIncome)
                factory.create("PROPERTY_SALE;Авто;250000;VEHICLE;false");

        assertEquals(PropertyType.VEHICLE, income.getPropertyType());
        assertFalse(income.isFirstSaleInYear());
    }

    @Test
    public void createsMoneyGiftIncome() {
        MoneyGiftIncome income = (MoneyGiftIncome)
                factory.create("MONEY_GIFT;Від батьків;50000;TRUE");

        assertTrue(income.isFromCloseRelative());
    }

    @Test
    public void createsPropertyGiftIncome() {
        PropertyGiftIncome income = (PropertyGiftIncome)
                factory.create("PROPERTY_GIFT;Ділянка;200000;LAND;false");

        assertEquals(PropertyType.LAND, income.getPropertyType());
        assertFalse(income.isFromCloseRelative());
    }

    @Test
    public void createsForeignTransferIncome() {
        ForeignTransferIncome income = (ForeignTransferIncome)
                factory.create("FOREIGN_TRANSFER;Переклад;60000;Польща");

        assertEquals("Польща", income.getCountry());
    }

    @Test
    public void failsOnUnknownType() {
        DataLoadException e = assertThrows(DataLoadException.class,
                () -> factory.create("LOTTERY;Виграш;1000"));

        assertTrue(e.getMessage().contains("LOTTERY"));
    }

    @Test
    public void failsOnMissingAmount() {
        assertThrows(DataLoadException.class, () -> factory.create("ROYALTY;Книга"));
    }

    @Test
    public void failsOnInvalidAmount() {
        assertThrows(DataLoadException.class, () -> factory.create("ROYALTY;Книга;багато"));
    }

    @Test
    public void failsOnNegativeAmount() {
        assertThrows(DataLoadException.class, () -> factory.create("ROYALTY;Книга;-5"));
    }

    @Test
    public void failsOnMissingExtraField() {
        assertThrows(DataLoadException.class,
                () -> factory.create("PROPERTY_SALE;Авто;250000;VEHICLE"));
    }

    @Test
    public void failsOnInvalidBoolean() {
        assertThrows(DataLoadException.class,
                () -> factory.create("MONEY_GIFT;Від батьків;50000;так"));
    }

    @Test
    public void failsOnUnknownPropertyType() {
        assertThrows(DataLoadException.class,
                () -> factory.create("PROPERTY_GIFT;Яхта;50000;YACHT;true"));
    }
}
