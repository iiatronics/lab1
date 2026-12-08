package ua.edu.taxes.model.income;

public enum PropertyType {
    REAL_ESTATE("нерухомість"),
    VEHICLE("транспортний засіб"),
    LAND("земельна ділянка"),
    OTHER("інше майно");

    private final String title;

    PropertyType(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
