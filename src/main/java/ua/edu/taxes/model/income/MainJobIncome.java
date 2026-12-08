package ua.edu.taxes.model.income;

import java.math.BigDecimal;

import ua.edu.taxes.config.TaxSettings;
import ua.edu.taxes.model.Taxpayer;

public class MainJobIncome extends EmploymentIncome {
    public MainJobIncome(String employer, BigDecimal amount) {
        super(employer, amount);
    }

    @Override
    public IncomeType getType() {
        return IncomeType.MAIN_JOB;
    }

    @Override
    public String getDetails() {
        return "база зменшується на пільгу на дітей";
    }

    @Override
    public BigDecimal getTaxableAmount(TaxSettings settings, Taxpayer taxpayer) {
        BigDecimal childBenefit = settings.getAnnualChildBenefit()
                .multiply(BigDecimal.valueOf(taxpayer.getChildrenCount()));
        return subtractDeduction(childBenefit);
    }
}
