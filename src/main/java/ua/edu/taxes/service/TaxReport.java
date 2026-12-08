package ua.edu.taxes.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import ua.edu.taxes.model.Taxpayer;
import ua.edu.taxes.model.income.Income;
import ua.edu.taxes.model.income.IncomeType;
import ua.edu.taxes.model.tax.Tax;

public class TaxReport {
    private static final Comparator<Tax> BY_AMOUNT = Comparator.comparing(Tax::getAmount);
    private static final int RATE_SCALE = 4;

    private final Taxpayer taxpayer;
    private final List<Tax> taxes;

    public TaxReport(Taxpayer taxpayer, List<Tax> taxes) {
        this.taxpayer = Objects.requireNonNull(taxpayer, "taxpayer must not be null");
        this.taxes = new ArrayList<>(Objects.requireNonNull(taxes, "taxes must not be null"));
    }

    public Taxpayer getTaxpayer() {
        return taxpayer;
    }

    public List<Tax> getTaxes() {
        return Collections.unmodifiableList(taxes);
    }

    public List<Tax> getTaxesSortedByAmount(SortOrder order) {
        Objects.requireNonNull(order, "order must not be null");
        List<Tax> sorted = new ArrayList<>(taxes);
        sorted.sort(order.apply(BY_AMOUNT));
        return sorted;
    }

    public BigDecimal getTotalTax() {
        return sum(taxes);
    }

    public Map<String, BigDecimal> getTotalsByTaxName() {
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        for (Tax tax : taxes) {
            totals.merge(tax.getName(), tax.getAmount(), BigDecimal::add);
        }
        return totals;
    }

    public BigDecimal getNetIncome() {
        return taxpayer.getTotalIncome().subtract(getTotalTax());
    }

    public List<Tax> getTaxesFor(Income income) {
        Objects.requireNonNull(income, "income must not be null");
        List<Tax> result = new ArrayList<>();
        for (Tax tax : taxes) {
            if (tax.getIncome() == income) {
                result.add(tax);
            }
        }
        return result;
    }

    public BigDecimal getTaxFor(Income income) {
        return sum(getTaxesFor(income));
    }

    public BigDecimal getTaxableBase(Income income) {
        return getTaxesFor(income).stream()
                .map(Tax::getBase)
                .max(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);
    }

    public BigDecimal getUntaxedAmount(Income income) {
        return income.getAmount().subtract(getTaxableBase(income)).max(BigDecimal.ZERO);
    }

    public BigDecimal getTotalUntaxedAmount() {
        return taxpayer.getIncomes().stream()
                .map(this::getUntaxedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<IncomeType, BigDecimal> getTotalsByIncomeType() {
        Map<IncomeType, BigDecimal> totals = new EnumMap<>(IncomeType.class);
        for (Income income : taxpayer.getIncomes()) {
            totals.merge(income.getType(), getTaxFor(income), BigDecimal::add);
        }
        return totals;
    }

    public BigDecimal getEffectiveRate() {
        BigDecimal income = taxpayer.getTotalIncome();
        if (income.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return getTotalTax().divide(income, RATE_SCALE, RoundingMode.HALF_UP);
    }

    private static BigDecimal sum(List<Tax> payments) {
        return payments.stream()
                .map(Tax::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
