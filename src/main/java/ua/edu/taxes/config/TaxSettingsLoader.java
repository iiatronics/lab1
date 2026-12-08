package ua.edu.taxes.config;

import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.util.Properties;

import ua.edu.taxes.exception.DataLoadException;
import ua.edu.taxes.io.ReaderSupplier;

public class TaxSettingsLoader {
    static final String INCOME_TAX_RATE = "tax.income.rate";
    static final String REDUCED_INCOME_TAX_RATE = "tax.income.reduced.rate";
    static final String MILITARY_LEVY_RATE = "tax.military.rate";
    static final String ANNUAL_CHILD_BENEFIT = "benefit.child.annual";
    static final String FINANCIAL_AID_EXEMPTION = "aid.exempt.limit";

    public TaxSettings load(ReaderSupplier source) {
        Properties properties = new Properties();
        try (Reader reader = source.open()) {
            properties.load(reader);
        } catch (IOException e) {
            throw new DataLoadException("Cannot read tax settings", e);
        }
        try {
            return new TaxSettings(
                    readNumber(properties, INCOME_TAX_RATE),
                    readNumber(properties, REDUCED_INCOME_TAX_RATE),
                    readNumber(properties, MILITARY_LEVY_RATE),
                    readNumber(properties, ANNUAL_CHILD_BENEFIT),
                    readNumber(properties, FINANCIAL_AID_EXEMPTION));
        } catch (IllegalArgumentException e) {
            throw new DataLoadException("Invalid tax settings: " + e.getMessage(), e);
        }
    }

    private BigDecimal readNumber(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new DataLoadException("Tax setting is missing: " + key);
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            throw new DataLoadException("Tax setting " + key + " is not a number: " + value, e);
        }
    }
}
