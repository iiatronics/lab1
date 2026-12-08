package ua.edu.taxes.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import ua.edu.taxes.exception.DataLoadException;
import ua.edu.taxes.model.income.Income;

public class CsvIncomeSource implements IncomeSource {
    private static final String COMMENT_PREFIX = "#";

    private final ReaderSupplier source;
    private final IncomeFactory incomeFactory;

    public CsvIncomeSource(ReaderSupplier source, IncomeFactory incomeFactory) {
        this.source = Objects.requireNonNull(source, "source must not be null");
        this.incomeFactory =
                Objects.requireNonNull(incomeFactory, "incomeFactory must not be null");
    }

    @Override
    public List<Income> loadIncomes() {
        List<Income> incomes = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(source.open())) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (isRecord(line)) {
                    incomes.add(incomeFactory.create(line.trim()));
                }
            }
        } catch (IOException e) {
            throw new DataLoadException("Cannot read incomes", e);
        }
        return incomes;
    }

    private boolean isRecord(String line) {
        String trimmed = line.trim();
        return !trimmed.isEmpty() && !trimmed.startsWith(COMMENT_PREFIX);
    }
}
