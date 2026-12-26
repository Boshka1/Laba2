import models.Client;
import models.ClientShort;
import repositories.ClientRepDB;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        String dbUrl = System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/notary_db");
        String dbUser = System.getenv().getOrDefault("DB_USER", System.getProperty("user.name"));
        String dbPass = System.getenv().getOrDefault("DB_PASSWORD", "");

        ClientRepDB dbRepo = new ClientRepDB(dbUrl, dbUser, dbPass);

        System.out.println("PostgreSQL count: " + dbRepo.getCount());
        System.out.println("Клиент #1 из БД: " + dbRepo.getById(1).toShortString());

        List<ClientShort> page2 = dbRepo.getKNShortList(2, 2);
        System.out.println("БД страница 2 по 2 элемента:");
        for (ClientShort item : page2) {
            System.out.println("  " + item);
        }

        Client added = dbRepo.add(new Client(
                1,
                "ООО \"БДТест\"",
                "Юридические услуги",
                "г. Краснодар, ул. Мира, д. 50",
                "+7 (918) 100-20-30",
                "2309887766",
                "dbtest@notarius.ru"
        ));
        System.out.println("Добавлен в БД с ID=" + added.getId() + ", всего: " + dbRepo.getCount());

        dbRepo.replaceById(added.getId(), new Client(
                1,
                "ООО \"БДТест Обновлён\"",
                "Юридические услуги",
                "г. Краснодар, ул. Мира, д. 55",
                "+7 (918) 100-20-31",
                "2309887766",
                "updated@notarius.ru"
        ));
        System.out.println("Обновлён в БД: " + dbRepo.getById(added.getId()).toShortString());

        dbRepo.deleteById(added.getId());
        System.out.println("Удалён из БД, всего: " + dbRepo.getCount());
    }
}
