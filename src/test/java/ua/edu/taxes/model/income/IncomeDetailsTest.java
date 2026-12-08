package ua.edu.taxes.model.income;

import static org.junit.Assert.assertEquals;

import java.math.BigDecimal;

import org.junit.Test;

public class IncomeDetailsTest {
    private static final BigDecimal AMOUNT = new BigDecimal("1000");

    @Test
    public void ordinaryIncomesHaveNoNote() {
        assertEquals("", new RoyaltyIncome("Книга", AMOUNT).getDetails());
        assertEquals("", new AdditionalJobIncome("Ліцей", AMOUNT).getDetails());
    }

    @Test
    public void mainJobMentionsChildBenefit() {
        assertEquals("база зменшується на пільгу на дітей",
                new MainJobIncome("Завод", AMOUNT).getDetails());
    }

    @Test
    public void propertySaleShowsPropertyTypeAndWhetherItIsFirstSale() {
        assertEquals("нерухомість, перший продаж за рік, не оподатковується",
                new PropertySaleIncome("Квартира", AMOUNT, PropertyType.REAL_ESTATE, true)
                        .getDetails());
        assertEquals("транспортний засіб, повторний продаж за рік",
                new PropertySaleIncome("Авто", AMOUNT, PropertyType.VEHICLE, false)
                        .getDetails());
    }

    @Test
    public void moneyGiftShowsWhetherItIsFromCloseRelative() {
        assertEquals("від близького родича, не оподатковується",
                new MoneyGiftIncome("Від мами", AMOUNT, true).getDetails());
        assertEquals("не від близького родича",
                new MoneyGiftIncome("Від друга", AMOUNT, false).getDetails());
    }

    @Test
    public void propertyGiftAddsPropertyTypeToGiftNote() {
        assertEquals("земельна ділянка, не від близького родича",
                new PropertyGiftIncome("Ділянка", AMOUNT, PropertyType.LAND, false)
                        .getDetails());
        assertEquals("інше майно, від близького родича, не оподатковується",
                new PropertyGiftIncome("Картина", AMOUNT, PropertyType.OTHER, true)
                        .getDetails());
    }

    @Test
    public void foreignTransferShowsCountry() {
        assertEquals("країна: Канада",
                new ForeignTransferIncome("Переказ", AMOUNT, " Канада ").getDetails());
    }

    @Test
    public void financialAidMentionsExemptLimit() {
        assertEquals("не оподатковується в межах річного ліміту",
                new FinancialAidIncome("Допомога", AMOUNT).getDetails());
    }
}
