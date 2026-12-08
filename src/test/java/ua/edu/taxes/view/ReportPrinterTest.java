package ua.edu.taxes.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;

import org.junit.Before;
import org.junit.Test;

import ua.edu.taxes.model.Taxpayer;
import ua.edu.taxes.model.income.Income;
import ua.edu.taxes.model.income.MoneyGiftIncome;
import ua.edu.taxes.model.income.RoyaltyIncome;
import ua.edu.taxes.model.tax.MilitaryLevy;
import ua.edu.taxes.model.tax.PersonalIncomeTax;
import ua.edu.taxes.service.SortOrder;
import ua.edu.taxes.service.TaxReport;

public class ReportPrinterTest {
    private static final String ENCODING = "UTF-8";

    private ByteArrayOutputStream buffer;
    private ReportPrinter printer;
    private Taxpayer taxpayer;
    private TaxReport report;

    @Before
    public void setUp() throws UnsupportedEncodingException {
        buffer = new ByteArrayOutputStream();
        printer = new ReportPrinter(new PrintStream(buffer, true, ENCODING));
        Income income = new RoyaltyIncome("Книга", new BigDecimal("1000"));
        taxpayer = new Taxpayer("Шевченко Тарас", 2);
        taxpayer.addIncome(income);
        report = new TaxReport(taxpayer, Arrays.asList(
                new MilitaryLevy(income, new BigDecimal("1000"), new BigDecimal("0.015")),
                new PersonalIncomeTax(income, new BigDecimal("1000"), new BigDecimal("0.18"))));
    }

    @Test
    public void printsTaxpayerIncomesAndTotals() throws UnsupportedEncodingException {
        printer.print(report, SortOrder.DESCENDING);

        String text = buffer.toString(ENCODING);
        assertTrue(text.contains("Платник податків: Шевченко Тарас"));
        assertTrue(text.contains("Кількість дітей (пільга): 2"));
        assertTrue(text.contains("Авторська винагорода"));
        assertTrue(text.contains("Разом ПДФО: 180.00 грн"));
        assertTrue(text.contains("Разом Військовий збір: 15.00 грн"));
        assertTrue(text.contains("Загальний дохід: 1000.00 грн"));
        assertTrue(text.contains("Загальна сума податків: 195.00 грн"));
        assertTrue(text.contains("Дохід після сплати податків: 805.00 грн"));
    }

    @Test
    public void printsRatesAsPercents() throws UnsupportedEncodingException {
        printer.print(report, SortOrder.DESCENDING);

        String text = buffer.toString(ENCODING);
        assertTrue(text.contains("18%"));
        assertTrue(text.contains("1.5%"));
    }

    @Test
    public void printsTaxesInRequestedOrder() throws UnsupportedEncodingException {
        printer.print(report, SortOrder.DESCENDING);
        String descending = buffer.toString(ENCODING);
        buffer.reset();
        printer.print(report, SortOrder.ASCENDING);
        String ascending = buffer.toString(ENCODING);

        assertTrue(descending.contains("за спаданням суми"));
        assertTrue(position(descending, "180.00 грн") < position(descending, "15.00 грн"));
        assertTrue(ascending.contains("за зростанням суми"));
        assertTrue(position(ascending, "15.00 грн") < position(ascending, "180.00 грн"));
    }

    @Test
    public void printsMessageWhenThereAreNoTaxes() throws UnsupportedEncodingException {
        printer.print(new TaxReport(taxpayer, Collections.emptyList()), SortOrder.ASCENDING);

        String text = buffer.toString(ENCODING);
        assertTrue(text.contains("податкових виплат немає"));
        assertTrue(text.contains("Загальна сума податків: 0.00 грн"));
    }

    @Test
    public void printsAllSectionsInOrder() throws UnsupportedEncodingException {
        printer.print(report, SortOrder.DESCENDING);

        String text = buffer.toString(ENCODING);
        int incomes = position(text, "1. Доходи (1):");
        int calculation = position(text, "2. Розрахунок за кожним доходом");
        int taxes = position(text, "3. Податкові виплати");
        int byType = position(text, "4. Податки за видами доходів:");
        int totals = position(text, "5. Підсумки:");
        assertTrue(incomes < calculation && calculation < taxes);
        assertTrue(taxes < byType && byType < totals);
    }

    @Test
    public void printsNoteOnlyForIncomesThatHaveIt() throws UnsupportedEncodingException {
        taxpayer.addIncome(new MoneyGiftIncome("Від мами", new BigDecimal("500"), true));

        printer.print(report, SortOrder.DESCENDING);

        String text = buffer.toString(ENCODING);
        assertTrue(text.contains("(від близького родича, не оподатковується)"));
        assertEquals(1, count(text, "      ("));
    }

    @Test
    public void printsCalculationForEveryIncome() throws UnsupportedEncodingException {
        taxpayer.addIncome(new MoneyGiftIncome("Від мами", new BigDecimal("500"), true));

        printer.print(report, SortOrder.DESCENDING);

        String text = buffer.toString(ENCODING);
        assertTrue(text.matches("(?s).*Книга +1000\\.00 +0\\.00 +1000\\.00 +195\\.00.*"));
        assertTrue(text.matches("(?s).*Від мами +500\\.00 +500\\.00 +0\\.00 +0\\.00.*"));
        assertTrue(text.matches("(?s).*Разом +1500\\.00 +500\\.00 +1000\\.00 +195\\.00.*"));
    }

    @Test
    public void shortensLongDescriptionsInCalculation() throws UnsupportedEncodingException {
        String longDescription = "Дуже довгий опис доходу, який не вміщується в колонку";
        taxpayer.addIncome(new RoyaltyIncome(longDescription, new BigDecimal("10")));

        printer.print(report, SortOrder.DESCENDING);

        String text = buffer.toString(ENCODING);
        assertTrue(text.contains(longDescription.substring(0, 33) + "..."));
    }

    @Test
    public void printsTaxesByIncomeTypeWithShares() throws UnsupportedEncodingException {
        taxpayer.addIncome(new MoneyGiftIncome("Від мами", new BigDecimal("500"), true));

        printer.print(report, SortOrder.DESCENDING);

        String text = buffer.toString(ENCODING);
        assertTrue(text.matches("(?s).*Авторська винагорода +195\\.00 грн +100\\.0%.*"));
        assertTrue(text.matches("(?s).*Подарунок \\(гроші\\) +0\\.00 грн +0\\.0%.*"));
    }

    @Test
    public void printsSummaryLines() throws UnsupportedEncodingException {
        printer.print(report, SortOrder.DESCENDING);

        String text = buffer.toString(ENCODING);
        assertTrue(text.contains("Кількість податкових виплат: 2"));
        assertTrue(text.contains("Неоподатковувана частина доходів: 0.00 грн"));
        assertTrue(text.contains("Ефективна ставка оподаткування: 19.5%"));
    }

    @Test
    public void sharesAreZeroWhenThereAreNoTaxes() throws UnsupportedEncodingException {
        printer.print(new TaxReport(taxpayer, Collections.emptyList()), SortOrder.ASCENDING);

        String text = buffer.toString(ENCODING);
        assertTrue(text.matches("(?s).*Авторська винагорода +0\\.00 грн +0\\.0%.*"));
        assertTrue(text.contains("Ефективна ставка оподаткування: 0%"));
        assertTrue(text.contains("Неоподатковувана частина доходів: 1000.00 грн"));
    }

    @Test
    public void rejectsNullStream() {
        assertThrows(NullPointerException.class, () -> new ReportPrinter(null));
    }

    private int count(String text, String part) {
        int count = 0;
        for (int index = text.indexOf(part); index >= 0; index = text.indexOf(part, index + 1)) {
            count++;
        }
        return count;
    }

    private int position(String text, String part) {
        int index = text.indexOf(part);
        assertTrue("'" + part + "' is not printed", index >= 0);
        return index;
    }
}
