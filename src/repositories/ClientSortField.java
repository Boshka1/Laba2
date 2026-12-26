package repositories;

public enum ClientSortField {
    ID("id"),
    NAME("name"),
    ACTIVITY_TYPE("activity_type"),
    INN("inn");

    private final String columnName;

    ClientSortField(String columnName) {
        this.columnName = columnName;
    }

    public String getColumnName() {
        return columnName;
    }
}
