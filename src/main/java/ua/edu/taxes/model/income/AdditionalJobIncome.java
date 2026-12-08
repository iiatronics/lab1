package ua.edu.taxes.model.income;

import java.math.BigDecimal;

public class AdditionalJobIncome extends EmploymentIncome {
    public AdditionalJobIncome(String employer, BigDecimal amount) {
        super(employer, amount);
    }

    @Override
    public IncomeType getType() {
        return IncomeType.ADDITIONAL_JOB;
    }
}
