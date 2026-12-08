package ua.edu.taxes.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;

import org.junit.Test;

import ua.edu.taxes.exception.DataLoadException;
import ua.edu.taxes.io.ReaderSuppliers;

public class TaxSettingsLoaderTest {
    private static final String VALID = String.join("\n",
            "tax.income.rate=0.18",
            "tax.income.reduced.rate=0.05",
            "tax.military.rate = 0.05 ",
            "benefit.child.annual=18168.00",
            "aid.exempt.limit=4240.00");

    private final TaxSettingsLoader loader = new TaxSettingsLoader();

    @Test
    public void loadsAllSettings() {
        TaxSettings settings = loader.load(ReaderSuppliers.text(VALID));

        assertEquals(new BigDecimal("0.18"), settings.getIncomeTaxRate());
        assertEquals(new BigDecimal("0.05"), settings.getReducedIncomeTaxRate());
        assertEquals(new BigDecimal("0.05"), settings.getMilitaryLevyRate());
        assertEquals(new BigDecimal("18168.00"), settings.getAnnualChildBenefit());
        assertEquals(new BigDecimal("4240.00"), settings.getFinancialAidExemption());
    }

    @Test
    public void loadsBundledSettings() {
        TaxSettings settings = loader.load(ReaderSuppliers.classpath("tax.properties"));

        assertEquals(new BigDecimal("0.18"), settings.getIncomeTaxRate());
    }

    @Test
    public void failsWhenSettingIsMissing() {
        String text = VALID.replace("tax.military.rate = 0.05 ", "");

        DataLoadException e = assertThrows(DataLoadException.class,
                () -> loader.load(ReaderSuppliers.text(text)));

        assertTrue(e.getMessage().contains(TaxSettingsLoader.MILITARY_LEVY_RATE));
    }

    @Test
    public void failsWhenSettingIsNotNumber() {
        String text = VALID.replace("4240.00", "many");

        DataLoadException e = assertThrows(DataLoadException.class,
                () -> loader.load(ReaderSuppliers.text(text)));

        assertTrue(e.getMessage().contains(TaxSettingsLoader.FINANCIAL_AID_EXEMPTION));
    }

    @Test
    public void failsWhenSettingIsOutOfRange() {
        String text = VALID.replace("tax.income.rate=0.18", "tax.income.rate=18");

        assertThrows(DataLoadException.class, () -> loader.load(ReaderSuppliers.text(text)));
    }

    @Test
    public void failsWhenSourceCannotBeRead() {
        DataLoadException e = assertThrows(DataLoadException.class,
                () -> loader.load(() -> {
                    throw new IOException("disk error");
                }));

        assertTrue(e.getCause() instanceof IOException);
    }
}
