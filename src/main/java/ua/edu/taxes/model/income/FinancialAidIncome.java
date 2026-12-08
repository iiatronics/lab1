package ua.edu.taxes.model.income;

import java.math.BigDecimal;

import ua.edu.taxes.config.TaxSettings;
import ua.edu.taxes.model.Taxpayer;

public class FinancialAidIncome extends Income {
    public FinancialAidIncome(String description, BigDecimal amount) {
        super(description, amount);
    }

    @Override
    public IncomeType getType() {
        return IncomeType.FINANCIAL_AID;
    }

    @Override
    public String getDetails() {
        return "не оподатковується в межах річного ліміту";
    }

    @Override
    public BigDecimal getTaxableAmount(TaxSettings settings, Taxpayer taxpayer) {
        return subtractDeduction(settings.getFinancialAidExemption());
    }
}
