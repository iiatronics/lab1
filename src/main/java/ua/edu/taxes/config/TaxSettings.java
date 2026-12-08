package ua.edu.taxes.config;

import java.math.BigDecimal;
import java.util.Objects;

public final class TaxSettings {
    private final BigDecimal incomeTaxRate;
    private final BigDecimal reducedIncomeTaxRate;
    private final BigDecimal militaryLevyRate;
    private final BigDecimal annualChildBenefit;
    private final BigDecimal financialAidExemption;

    public TaxSettings(BigDecimal incomeTaxRate, BigDecimal reducedIncomeTaxRate,
                       BigDecimal militaryLevyRate, BigDecimal annualChildBenefit,
                       BigDecimal financialAidExemption) {
        this.incomeTaxRate = requireRate(incomeTaxRate, "incomeTaxRate");
        this.reducedIncomeTaxRate = requireRate(reducedIncomeTaxRate, "reducedIncomeTaxRate");
        this.militaryLevyRate = requireRate(militaryLevyRate, "militaryLevyRate");
        this.annualChildBenefit = requireNotNegative(annualChildBenefit, "annualChildBenefit");
        this.financialAidExemption =
                requireNotNegative(financialAidExemption, "financialAidExemption");
    }

    private static BigDecimal requireRate(BigDecimal value, String name) {
        requireNotNegative(value, name);
        if (value.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException(name + " must not be greater than 1: " + value);
        }
        return value;
    }

    private static BigDecimal requireNotNegative(BigDecimal value, String name) {
        Objects.requireNonNull(value, name + " must not be null");
        if (value.signum() < 0) {
            throw new IllegalArgumentException(name + " must not be negative: " + value);
        }
        return value;
    }

    public BigDecimal getIncomeTaxRate() {
        return incomeTaxRate;
    }

    public BigDecimal getReducedIncomeTaxRate() {
        return reducedIncomeTaxRate;
    }

    public BigDecimal getMilitaryLevyRate() {
        return militaryLevyRate;
    }

    public BigDecimal getAnnualChildBenefit() {
        return annualChildBenefit;
    }

    public BigDecimal getFinancialAidExemption() {
        return financialAidExemption;
    }
}
