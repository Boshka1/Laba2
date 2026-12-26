package models;

public class ClientShort extends BaseClient {

    public ClientShort(int id, String name, String activityType, String phone) {
        super(id, name, activityType, phone);
    }

    public ClientShort(String shortCsv) {
        this(splitCsv(shortCsv, 4));
    }

    private ClientShort(String[] parts) {
        super(parseId(parts[0]), parts[1], parts[2], parts[3]);
    }

    @Override
    public String toString() {
        return "ClientShort " + toShortString();
    }
}
