package ua.edu.taxes.model.tax;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import ua.edu.taxes.model.income.Income;

public abstract class Tax {
    private static final int MONEY_SCALE = 2;

    private final Income income;
    private final BigDecimal base;
    private final BigDecimal rate;

    protected Tax(Income income, BigDecimal base, BigDecimal rate) {
        this.income = Objects.requireNonNull(income, "income must not be null");
        this.base = requireNotNegative(base, "base");
        this.rate = requireNotNegative(rate, "rate");
    }

    private static BigDecimal requireNotNegative(BigDecimal value, String name) {
        Objects.requireNonNull(value, name + " must not be null");
        if (value.signum() < 0) {
            throw new IllegalArgumentException(name + " must not be negative: " + value);
        }
        return value;
    }

    public abstract String getName();

    public BigDecimal getAmount() {
        return base.multiply(rate).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    public Income getIncome() {
        return income;
    }

    public BigDecimal getBase() {
        return base;
    }

    public BigDecimal getRate() {
        return rate;
    }

    @Override
    public String toString() {
        return getName() + " [" + income.getDescription() + "]: " + getAmount();
    }
}
