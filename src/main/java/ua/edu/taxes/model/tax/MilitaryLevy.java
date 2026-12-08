package ua.edu.taxes.model.tax;

import java.math.BigDecimal;

import ua.edu.taxes.model.income.Income;

public class MilitaryLevy extends Tax {
    public static final String NAME = "Військовий збір";

    public MilitaryLevy(Income income, BigDecimal base, BigDecimal rate) {
        super(income, base, rate);
    }

    @Override
    public String getName() {
        return NAME;
    }
}
