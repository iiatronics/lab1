package ua.edu.taxes.io;

import ua.edu.taxes.model.Taxpayer;

public interface TaxpayerRepository {
    Taxpayer load();
}
