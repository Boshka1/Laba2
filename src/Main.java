import db.DatabaseConnection;
import models.ClientShort;
import repositories.ClientFilter;
import repositories.ClientRepDB;
import repositories.ClientRepDBAdapter;
import repositories.ClientRepDBDecorator;
import repositories.ClientSortField;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        ClientRepDBAdapter dbAdapter = new ClientRepDBAdapter(new ClientRepDB());
        ClientFilter krasnodarFilter = new ClientFilter(null, null, "Краснодар");
        ClientRepDBDecorator decoratedDb = new ClientRepDBDecorator(
                dbAdapter,
                krasnodarFilter,
                ClientSortField.NAME,
                true
        );

        System.out.println("БД с фильтром 'Краснодар', count=" + decoratedDb.getCount());
        List<ClientShort> sorted = decoratedDb.getKNShortList(1, 10);
        for (ClientShort item : sorted) {
            System.out.println("  " + item);
        }

        DatabaseConnection.getInstance().close();
    }
}
