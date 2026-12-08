package ua.edu.taxes.model.income;

public enum IncomeType {
    MAIN_JOB("Основне місце роботи"),
    ADDITIONAL_JOB("Додаткове місце роботи"),
    ROYALTY("Авторська винагорода"),
    PROPERTY_SALE("Продаж майна"),
    MONEY_GIFT("Подарунок (гроші)"),
    PROPERTY_GIFT("Подарунок (майно)"),
    FOREIGN_TRANSFER("Переказ з-за кордону"),
    FINANCIAL_AID("Матеріальна допомога");

    private final String title;

    IncomeType(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
