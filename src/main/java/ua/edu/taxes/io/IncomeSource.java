package ua.edu.taxes.io;

import java.util.List;

import ua.edu.taxes.model.income.Income;

public interface IncomeSource {
    List<Income> loadIncomes();
}
