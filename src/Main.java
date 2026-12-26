import db.DatabaseConnection;
import models.ClientShort;
import repositories.ClientRepDB;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        DatabaseConnection db1 = DatabaseConnection.getInstance();
        DatabaseConnection db2 = DatabaseConnection.getInstance();
        System.out.println("Проверка Singleton (db1 == db2): " + (db1 == db2));

        ClientRepDB dbRepo = new ClientRepDB();
        System.out.println("PostgreSQL count (через Singleton): " + dbRepo.getCount());

        List<ClientShort> page1 = dbRepo.getKNShortList(1, 3);
        for (ClientShort item : page1) {
            System.out.println("  " + item);
        }
        db1.close();
    }
}
