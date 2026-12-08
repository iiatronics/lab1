package ua.edu.taxes.model.income;

import java.math.BigDecimal;
import java.util.Objects;

public class ForeignTransferIncome extends Income {
    private final String country;

    public ForeignTransferIncome(String description, BigDecimal amount, String country) {
        super(description, amount);
        Objects.requireNonNull(country, "country must not be null");
        if (country.isBlank()) {
            throw new IllegalArgumentException("country must not be blank");
        }
        this.country = country.trim();
    }

    @Override
    public IncomeType getType() {
        return IncomeType.FOREIGN_TRANSFER;
    }

    @Override
    public String getDetails() {
        return "країна: " + country;
    }

    public String getCountry() {
        return country;
    }
}
