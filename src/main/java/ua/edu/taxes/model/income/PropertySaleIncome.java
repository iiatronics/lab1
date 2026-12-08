package ua.edu.taxes.model.income;

import java.math.BigDecimal;
import java.util.Objects;

import ua.edu.taxes.config.TaxSettings;

public class PropertySaleIncome extends Income {
    private final PropertyType propertyType;
    private final boolean firstSaleInYear;

    public PropertySaleIncome(String description, BigDecimal amount,
                              PropertyType propertyType, boolean firstSaleInYear) {
        super(description, amount);
        this.propertyType = Objects.requireNonNull(propertyType, "propertyType must not be null");
        this.firstSaleInYear = firstSaleInYear;
    }

    @Override
    public IncomeType getType() {
        return IncomeType.PROPERTY_SALE;
    }

    @Override
    public BigDecimal getIncomeTaxRate(TaxSettings settings) {
        return firstSaleInYear ? BigDecimal.ZERO : settings.getReducedIncomeTaxRate();
    }

    @Override
    public boolean isSubjectToMilitaryLevy() {
        return !firstSaleInYear;
    }

    @Override
    public String getDetails() {
        return propertyType.getTitle() + ", "
                + (firstSaleInYear ? "перший продаж за рік, не оподатковується"
                        : "повторний продаж за рік");
    }

    public PropertyType getPropertyType() {
        return propertyType;
    }

    public boolean isFirstSaleInYear() {
        return firstSaleInYear;
    }
}
