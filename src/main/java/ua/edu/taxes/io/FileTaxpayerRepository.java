package ua.edu.taxes.io;

import java.io.IOException;
import java.io.Reader;
import java.util.Objects;
import java.util.Properties;

import ua.edu.taxes.exception.DataLoadException;
import ua.edu.taxes.model.Taxpayer;

public class FileTaxpayerRepository implements TaxpayerRepository {
    static final String NAME = "taxpayer.name";
    static final String CHILDREN = "taxpayer.children";

    private final ReaderSupplier personalData;
    private final IncomeSource incomeSource;

    public FileTaxpayerRepository(ReaderSupplier personalData, IncomeSource incomeSource) {
        this.personalData = Objects.requireNonNull(personalData, "personalData must not be null");
        this.incomeSource = Objects.requireNonNull(incomeSource, "incomeSource must not be null");
    }

    @Override
    public Taxpayer load() {
        Properties properties = new Properties();
        try (Reader reader = personalData.open()) {
            properties.load(reader);
        } catch (IOException e) {
            throw new DataLoadException("Cannot read taxpayer data", e);
        }
        Taxpayer taxpayer = createTaxpayer(properties);
        taxpayer.addIncomes(incomeSource.loadIncomes());
        return taxpayer;
    }

    private Taxpayer createTaxpayer(Properties properties) {
        String name = properties.getProperty(NAME);
        if (name == null || name.isBlank()) {
            throw new DataLoadException("Taxpayer name is missing: " + NAME);
        }
        String children = properties.getProperty(CHILDREN, "0").trim();
        try {
            return new Taxpayer(name, Integer.parseInt(children));
        } catch (IllegalArgumentException e) {
            throw new DataLoadException("Invalid number of children: " + children, e);
        }
    }
}
