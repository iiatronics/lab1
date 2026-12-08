package ua.edu.taxes;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;

import ua.edu.taxes.config.TaxSettings;
import ua.edu.taxes.config.TaxSettingsLoader;
import ua.edu.taxes.exception.DataLoadException;
import ua.edu.taxes.io.CsvIncomeSource;
import ua.edu.taxes.io.FileTaxpayerRepository;
import ua.edu.taxes.io.IncomeFactory;
import ua.edu.taxes.io.ReaderSupplier;
import ua.edu.taxes.io.ReaderSuppliers;
import ua.edu.taxes.io.TaxpayerRepository;
import ua.edu.taxes.service.SortOrder;
import ua.edu.taxes.service.TaxCalculator;
import ua.edu.taxes.service.TaxReport;
import ua.edu.taxes.service.TaxReportService;
import ua.edu.taxes.view.ReportPrinter;

public final class Main {
    static final String DEFAULT_SETTINGS = "tax.properties";
    static final String DEFAULT_TAXPAYER = "taxpayer.properties";
    static final String DEFAULT_INCOMES = "incomes.csv";

    static final int EXIT_OK = 0;
    static final int EXIT_ERROR = 1;

    private static final int SETTINGS_ARG = 0;
    private static final int TAXPAYER_ARG = 1;
    private static final int INCOMES_ARG = 2;
    private static final int FILE_ARGS_COUNT = 3;

    private Main() {
    }

    public static void main(String[] args) {
        PrintStream out = new PrintStream(
                new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
        int exitCode = run(args, out);
        if (exitCode != EXIT_OK) {
            System.exit(exitCode);
        }
    }

    static int run(String[] args, PrintStream out) {
        boolean useFiles = args.length == FILE_ARGS_COUNT;
        if (args.length != 0 && !useFiles) {
            out.println("Використання: taxes "
                    + "[<tax.properties> <taxpayer.properties> <incomes.csv>]");
            return EXIT_ERROR;
        }
        ReaderSupplier settingsSource = useFiles
                ? ReaderSuppliers.file(Paths.get(args[SETTINGS_ARG]))
                : ReaderSuppliers.classpath(DEFAULT_SETTINGS);
        ReaderSupplier taxpayerSource = useFiles
                ? ReaderSuppliers.file(Paths.get(args[TAXPAYER_ARG]))
                : ReaderSuppliers.classpath(DEFAULT_TAXPAYER);
        ReaderSupplier incomesSource = useFiles
                ? ReaderSuppliers.file(Paths.get(args[INCOMES_ARG]))
                : ReaderSuppliers.classpath(DEFAULT_INCOMES);
        try {
            TaxSettings settings = new TaxSettingsLoader().load(settingsSource);
            TaxpayerRepository repository = new FileTaxpayerRepository(taxpayerSource,
                    new CsvIncomeSource(incomesSource, new IncomeFactory()));
            TaxReportService service =
                    new TaxReportService(repository, new TaxCalculator(settings));
            TaxReport report = service.buildReport();
            new ReportPrinter(out).print(report, SortOrder.DESCENDING);
            return EXIT_OK;
        } catch (DataLoadException e) {
            out.println("Помилка у вхідних даних: " + e.getMessage());
            return EXIT_ERROR;
        }
    }
}
