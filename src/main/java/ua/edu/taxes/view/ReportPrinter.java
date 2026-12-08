package ua.edu.taxes.view;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import ua.edu.taxes.model.Taxpayer;
import ua.edu.taxes.model.income.Income;
import ua.edu.taxes.model.income.IncomeType;
import ua.edu.taxes.model.tax.Tax;
import ua.edu.taxes.service.SortOrder;
import ua.edu.taxes.service.TaxReport;

public class ReportPrinter {
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final String LINE = "-".repeat(96);
    private static final int DESCRIPTION_WIDTH = 36;
    private static final String ELLIPSIS = "...";
    private static final int MONEY_SCALE = 2;
    private static final int SHARE_SCALE = 1;

    private final PrintStream out;

    public ReportPrinter(PrintStream out) {
        this.out = Objects.requireNonNull(out, "out must not be null");
    }

    public void print(TaxReport report, SortOrder order) {
        printHeader(report.getTaxpayer());
        printIncomes(report.getTaxpayer().getIncomes());
        printCalculation(report);
        printTaxes(report.getTaxesSortedByAmount(order), order);
        printTotalsByIncomeType(report);
        printTotals(report);
    }

    private void printHeader(Taxpayer taxpayer) {
        out.println("ПОДАТКОВИЙ ЗВІТ ЗА РІК");
        out.println("Платник податків: " + taxpayer.getFullName());
        out.println("Кількість дітей (пільга): " + taxpayer.getChildrenCount());
        out.println(LINE);
    }

    private void printIncomes(List<Income> incomes) {
        out.println("1. Доходи (" + incomes.size() + "):");
        out.printf("  %3s %-24s %-40s %14s%n", "№", "Вид доходу", "Опис", "Сума, грн");
        int number = 1;
        for (Income income : incomes) {
            out.printf("  %3s %-24s %-40s %14s%n", number + ".", income.getType().getTitle(),
                    income.getDescription(), amount(income.getAmount()));
            if (!income.getDetails().isEmpty()) {
                out.println("      (" + income.getDetails() + ")");
            }
            number++;
        }
        out.println(LINE);
    }

    private void printCalculation(TaxReport report) {
        out.println("2. Розрахунок за кожним доходом (суми в грн):");
        String format = "  %-" + DESCRIPTION_WIDTH + "s %13s %13s %13s %13s%n";
        out.printf(format, "Опис", "Дохід", "Не оподатк.", "База", "Податки");
        for (Income income : report.getTaxpayer().getIncomes()) {
            out.printf(format, shorten(income.getDescription()), amount(income.getAmount()),
                    amount(report.getUntaxedAmount(income)),
                    amount(report.getTaxableBase(income)),
                    amount(report.getTaxFor(income)));
        }
        BigDecimal totalIncome = report.getTaxpayer().getTotalIncome();
        BigDecimal untaxed = report.getTotalUntaxedAmount();
        out.printf(format, "Разом", amount(totalIncome), amount(untaxed),
                amount(totalIncome.subtract(untaxed)), amount(report.getTotalTax()));
        out.println(LINE);
    }

    private void printTaxes(List<Tax> taxes, SortOrder order) {
        out.println("3. Податкові виплати (" + describe(order) + "):");
        if (taxes.isEmpty()) {
            out.println("  податкових виплат немає");
        }
        for (Tax tax : taxes) {
            out.printf("  %-16s %-50s %8s%% %15s%n", tax.getName(),
                    tax.getIncome().getDescription(), percent(tax.getRate()),
                    money(tax.getAmount()));
        }
        out.println(LINE);
    }

    private void printTotalsByIncomeType(TaxReport report) {
        out.println("4. Податки за видами доходів:");
        BigDecimal totalTax = report.getTotalTax();
        for (Map.Entry<IncomeType, BigDecimal> total : report.getTotalsByIncomeType().entrySet()) {
            out.printf("  %-26s %18s %8s%%%n", total.getKey().getTitle(),
                    money(total.getValue()), share(total.getValue(), totalTax));
        }
        out.println(LINE);
    }

    private void printTotals(TaxReport report) {
        out.println("5. Підсумки:");
        for (Map.Entry<String, BigDecimal> total : report.getTotalsByTaxName().entrySet()) {
            out.printf("Разом %s: %s%n", total.getKey(), money(total.getValue()));
        }
        out.println("Кількість податкових виплат: " + report.getTaxes().size());
        out.println("Загальний дохід: " + money(report.getTaxpayer().getTotalIncome()));
        out.println("Неоподатковувана частина доходів: "
                + money(report.getTotalUntaxedAmount()));
        out.println("Загальна сума податків: " + money(report.getTotalTax()));
        out.println("Ефективна ставка оподаткування: "
                + percent(report.getEffectiveRate()) + "%");
        out.println("Дохід після сплати податків: " + money(report.getNetIncome()));
    }

    private String describe(SortOrder order) {
        return order == SortOrder.ASCENDING
                ? "за зростанням суми" : "за спаданням суми";
    }

    private String shorten(String text) {
        if (text.length() <= DESCRIPTION_WIDTH) {
            return text;
        }
        return text.substring(0, DESCRIPTION_WIDTH - ELLIPSIS.length()) + ELLIPSIS;
    }

    private String amount(BigDecimal value) {
        return value.setScale(MONEY_SCALE, RoundingMode.HALF_UP).toPlainString();
    }

    private String money(BigDecimal value) {
        return amount(value) + " грн";
    }

    private String percent(BigDecimal rate) {
        return rate.multiply(HUNDRED).stripTrailingZeros().toPlainString();
    }

    private String share(BigDecimal part, BigDecimal whole) {
        if (whole.signum() == 0) {
            return BigDecimal.ZERO.setScale(SHARE_SCALE).toPlainString();
        }
        return part.multiply(HUNDRED).divide(whole, SHARE_SCALE, RoundingMode.HALF_UP)
                .toPlainString();
    }
}
