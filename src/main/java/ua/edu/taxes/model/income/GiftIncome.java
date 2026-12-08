package ua.edu.taxes.model.income;

import java.math.BigDecimal;

import ua.edu.taxes.config.TaxSettings;

public abstract class GiftIncome extends Income {
    private final boolean fromCloseRelative;

    protected GiftIncome(String description, BigDecimal amount, boolean fromCloseRelative) {
        super(description, amount);
        this.fromCloseRelative = fromCloseRelative;
    }

    @Override
    public BigDecimal getIncomeTaxRate(TaxSettings settings) {
        return fromCloseRelative ? BigDecimal.ZERO : settings.getReducedIncomeTaxRate();
    }

    @Override
    public boolean isSubjectToMilitaryLevy() {
        return !fromCloseRelative;
    }

    @Override
    public String getDetails() {
        return fromCloseRelative ? "від близького родича, не оподатковується"
                : "не від близького родича";
    }

    public boolean isFromCloseRelative() {
        return fromCloseRelative;
    }
}
