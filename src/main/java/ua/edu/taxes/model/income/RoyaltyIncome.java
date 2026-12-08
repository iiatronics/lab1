package ua.edu.taxes.model.income;

import java.math.BigDecimal;

public class RoyaltyIncome extends Income {
    public RoyaltyIncome(String description, BigDecimal amount) {
        super(description, amount);
    }

    @Override
    public IncomeType getType() {
        return IncomeType.ROYALTY;
    }
}
