package ua.edu.taxes.model.income;

import java.math.BigDecimal;
import java.util.Objects;

import ua.edu.taxes.config.TaxSettings;
import ua.edu.taxes.model.Taxpayer;

public abstract class Income {
    private final String description;
    private final BigDecimal amount;

    protected Income(String description, BigDecimal amount) {
        Objects.requireNonNull(description, "description must not be null");
        Objects.requireNonNull(amount, "amount must not be null");
        if (description.isBlank()) {
            throw new IllegalArgumentException("description must not be blank");
        }
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive: " + amount);
        }
        this.description = description.trim();
        this.amount = amount;
    }

    public abstract IncomeType getType();

    public BigDecimal getTaxableAmount(TaxSettings settings, Taxpayer taxpayer) {
        return amount;
    }

    public BigDecimal getIncomeTaxRate(TaxSettings settings) {
        return settings.getIncomeTaxRate();
    }

    public boolean isSubjectToMilitaryLevy() {
        return true;
    }

    public String getDetails() {
        return "";
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    protected BigDecimal subtractDeduction(BigDecimal deduction) {
        return amount.subtract(deduction).max(BigDecimal.ZERO);
    }

    @Override
    public String toString() {
        return getType().getTitle() + ": " + description + " (" + amount + ")";
    }
}
