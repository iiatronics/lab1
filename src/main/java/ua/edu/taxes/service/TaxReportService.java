package ua.edu.taxes.service;

import java.util.Objects;

import ua.edu.taxes.io.TaxpayerRepository;
import ua.edu.taxes.model.Taxpayer;

public class TaxReportService {
    private final TaxpayerRepository taxpayerRepository;
    private final TaxCalculator taxCalculator;

    public TaxReportService(TaxpayerRepository taxpayerRepository, TaxCalculator taxCalculator) {
        this.taxpayerRepository =
                Objects.requireNonNull(taxpayerRepository, "taxpayerRepository must not be null");
        this.taxCalculator =
                Objects.requireNonNull(taxCalculator, "taxCalculator must not be null");
    }

    public TaxReport buildReport() {
        Taxpayer taxpayer = taxpayerRepository.load();
        return new TaxReport(taxpayer, taxCalculator.calculate(taxpayer));
    }
}
