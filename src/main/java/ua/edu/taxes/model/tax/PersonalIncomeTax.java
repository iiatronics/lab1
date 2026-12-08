package ua.edu.taxes.model.tax;

import java.math.BigDecimal;

import ua.edu.taxes.model.income.Income;

public class PersonalIncomeTax extends Tax {
    public static final String NAME = "ПДФО";

    public PersonalIncomeTax(Income income, BigDecimal base, BigDecimal rate) {
        super(income, base, rate);
    }

    @Override
    public String getName() {
        return NAME;
    }
}
