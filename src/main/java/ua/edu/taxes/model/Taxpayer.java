package ua.edu.taxes.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import ua.edu.taxes.model.income.Income;

public class Taxpayer {
    private final String fullName;
    private final int childrenCount;
    private final List<Income> incomes = new ArrayList<>();

    public Taxpayer(String fullName, int childrenCount) {
        Objects.requireNonNull(fullName, "fullName must not be null");
        if (fullName.isBlank()) {
            throw new IllegalArgumentException("fullName must not be blank");
        }
        if (childrenCount < 0) {
            throw new IllegalArgumentException(
                    "childrenCount must not be negative: " + childrenCount);
        }
        this.fullName = fullName.trim();
        this.childrenCount = childrenCount;
    }

    public void addIncome(Income income) {
        incomes.add(Objects.requireNonNull(income, "income must not be null"));
    }

    public void addIncomes(List<? extends Income> newIncomes) {
        Objects.requireNonNull(newIncomes, "incomes must not be null");
        newIncomes.forEach(this::addIncome);
    }

    public BigDecimal getTotalIncome() {
        return incomes.stream()
                .map(Income::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String getFullName() {
        return fullName;
    }

    public int getChildrenCount() {
        return childrenCount;
    }

    public List<Income> getIncomes() {
        return Collections.unmodifiableList(incomes);
    }
}
