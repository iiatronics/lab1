package ua.edu.taxes.model.income;

import java.math.BigDecimal;
import java.util.Objects;

public class PropertyGiftIncome extends GiftIncome {
    private final PropertyType propertyType;

    public PropertyGiftIncome(String description, BigDecimal amount,
                              PropertyType propertyType, boolean fromCloseRelative) {
        super(description, amount, fromCloseRelative);
        this.propertyType = Objects.requireNonNull(propertyType, "propertyType must not be null");
    }

    @Override
    public IncomeType getType() {
        return IncomeType.PROPERTY_GIFT;
    }

    @Override
    public String getDetails() {
        return propertyType.getTitle() + ", " + super.getDetails();
    }

    public PropertyType getPropertyType() {
        return propertyType;
    }
}
