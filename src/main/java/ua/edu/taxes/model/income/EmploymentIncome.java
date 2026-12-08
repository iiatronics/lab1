package ua.edu.taxes.model.income;

import java.math.BigDecimal;

public abstract class EmploymentIncome extends Income {
    protected EmploymentIncome(String employer, BigDecimal amount) {
        super(employer, amount);
    }

    public String getEmployer() {
        return getDescription();
    }
}
