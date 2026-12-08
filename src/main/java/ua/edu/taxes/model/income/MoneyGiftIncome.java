package ua.edu.taxes.model.income;

import java.math.BigDecimal;

public class MoneyGiftIncome extends GiftIncome {
    public MoneyGiftIncome(String description, BigDecimal amount, boolean fromCloseRelative) {
        super(description, amount, fromCloseRelative);
    }

    @Override
    public IncomeType getType() {
        return IncomeType.MONEY_GIFT;
    }
}
