package ua.edu.taxes.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import ua.edu.taxes.config.TaxSettings;
import ua.edu.taxes.model.Taxpayer;
import ua.edu.taxes.model.income.Income;
import ua.edu.taxes.model.tax.MilitaryLevy;
import ua.edu.taxes.model.tax.PersonalIncomeTax;
import ua.edu.taxes.model.tax.Tax;

public class TaxCalculator {
    private final TaxSettings settings;

    public TaxCalculator(TaxSettings settings) {
        this.settings = Objects.requireNonNull(settings, "settings must not be null");
    }

    public List<Tax> calculate(Taxpayer taxpayer) {
        Objects.requireNonNull(taxpayer, "taxpayer must not be null");
        List<Tax> taxes = new ArrayList<>();
        for (Income income : taxpayer.getIncomes()) {
            taxes.addAll(calculate(income, taxpayer));
        }
        return taxes;
    }

    private List<Tax> calculate(Income income, Taxpayer taxpayer) {
        List<Tax> taxes = new ArrayList<>();
        BigDecimal base = income.getTaxableAmount(settings, taxpayer);
        if (base.signum() <= 0) {
            return taxes;
        }
        BigDecimal incomeTaxRate = income.getIncomeTaxRate(settings);
        if (incomeTaxRate.signum() > 0) {
            taxes.add(new PersonalIncomeTax(income, base, incomeTaxRate));
        }
        BigDecimal militaryLevyRate = settings.getMilitaryLevyRate();
        if (income.isSubjectToMilitaryLevy() && militaryLevyRate.signum() > 0) {
            taxes.add(new MilitaryLevy(income, base, militaryLevyRate));
        }
        return taxes;
    }
}
