package ua.edu.taxes.io;

import java.math.BigDecimal;
import java.util.Locale;

import ua.edu.taxes.exception.DataLoadException;
import ua.edu.taxes.model.income.AdditionalJobIncome;
import ua.edu.taxes.model.income.FinancialAidIncome;
import ua.edu.taxes.model.income.ForeignTransferIncome;
import ua.edu.taxes.model.income.Income;
import ua.edu.taxes.model.income.IncomeType;
import ua.edu.taxes.model.income.MainJobIncome;
import ua.edu.taxes.model.income.MoneyGiftIncome;
import ua.edu.taxes.model.income.PropertyGiftIncome;
import ua.edu.taxes.model.income.PropertySaleIncome;
import ua.edu.taxes.model.income.PropertyType;
import ua.edu.taxes.model.income.RoyaltyIncome;

public class IncomeFactory {
    public static final String SEPARATOR = ";";

    private static final int TYPE_INDEX = 0;
    private static final int DESCRIPTION_INDEX = 1;
    private static final int AMOUNT_INDEX = 2;
    private static final int FIRST_EXTRA_INDEX = 3;
    private static final int SECOND_EXTRA_INDEX = 4;

    public Income create(String record) {
        String[] fields = record.split(SEPARATOR, -1);
        try {
            IncomeType type = parseEnum(IncomeType.class, field(fields, TYPE_INDEX));
            String description = field(fields, DESCRIPTION_INDEX);
            BigDecimal amount = new BigDecimal(field(fields, AMOUNT_INDEX));
            return create(type, description, amount, fields);
        } catch (IllegalArgumentException e) {
            throw new DataLoadException(
                    "Invalid income record '" + record + "': " + e.getMessage(), e);
        }
    }

    private Income create(IncomeType type, String description, BigDecimal amount,
                          String[] fields) {
        switch (type) {
            case MAIN_JOB:
                return new MainJobIncome(description, amount);
            case ADDITIONAL_JOB:
                return new AdditionalJobIncome(description, amount);
            case ROYALTY:
                return new RoyaltyIncome(description, amount);
            case PROPERTY_SALE:
                return new PropertySaleIncome(description, amount,
                        parseEnum(PropertyType.class, field(fields, FIRST_EXTRA_INDEX)),
                        parseBoolean(field(fields, SECOND_EXTRA_INDEX)));
            case MONEY_GIFT:
                return new MoneyGiftIncome(description, amount,
                        parseBoolean(field(fields, FIRST_EXTRA_INDEX)));
            case PROPERTY_GIFT:
                return new PropertyGiftIncome(description, amount,
                        parseEnum(PropertyType.class, field(fields, FIRST_EXTRA_INDEX)),
                        parseBoolean(field(fields, SECOND_EXTRA_INDEX)));
            case FOREIGN_TRANSFER:
                return new ForeignTransferIncome(description, amount,
                        field(fields, FIRST_EXTRA_INDEX));
            case FINANCIAL_AID:
                return new FinancialAidIncome(description, amount);
            default:
                throw new IllegalArgumentException("unsupported income type " + type);
        }
    }

    private String field(String[] fields, int index) {
        if (index >= fields.length || fields[index].isBlank()) {
            throw new IllegalArgumentException("field " + (index + 1) + " is missing");
        }
        return fields[index].trim();
    }

    private <E extends Enum<E>> E parseEnum(Class<E> enumClass, String value) {
        try {
            return Enum.valueOf(enumClass, value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "unknown " + enumClass.getSimpleName() + " '" + value + "'", e);
        }
    }

    private boolean parseBoolean(String value) {
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        throw new IllegalArgumentException("expected true or false but was '" + value + "'");
    }
}
