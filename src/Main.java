import db.DatabaseConnection;
import models.Client;
import models.ClientShort;
import repositories.ClientFilter;
import repositories.ClientRepDB;
import repositories.ClientRepDBAdapter;
import repositories.ClientRepDBDecorator;
import repositories.ClientRepFile;
import repositories.ClientRepFileDecorator;
import repositories.ClientRepository;
import repositories.ClientSortField;
import repositories.JsonFileStrategy;
import repositories.YamlFileStrategy;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        ClientRepFile jsonRepo = new ClientRepFile("data/clients.json", new JsonFileStrategy());
        ClientRepFile yamlRepo = new ClientRepFile("data/clients.yaml", new YamlFileStrategy());
        ClientRepDBAdapter dbAdapter = new ClientRepDBAdapter(new ClientRepDB());

        System.out.println("1. ЕДИНЫЙ ИНТЕРФЕЙС ClientRepository (Стратегии JSON/YAML + Адаптер PostgreSQL):");
        List<ClientRepository> allRepos = List.of(jsonRepo, yamlRepo, dbAdapter);
        for (ClientRepository repo : allRepos) {
            System.out.println("   " + repo.getClass().getSimpleName()
                    + " -> count=" + repo.getCount()
                    + ", #1=" + repo.getById(1).toShortString());
        }

        System.out.println("\n2. ПРОВЕРКА ОДИНОЧКИ DatabaseConnection:");
        DatabaseConnection db1 = DatabaseConnection.getInstance();
        DatabaseConnection db2 = DatabaseConnection.getInstance();
        System.out.println("   db1 == db2 : " + (db1 == db2));

        System.out.println("\n3. ДЕКОРАТОР БД (фильтр 'Краснодар', сортировка NAME ASC):");
        ClientFilter krasnodarFilter = new ClientFilter(null, null, "Краснодар");
        ClientRepDBDecorator dbDecorator = new ClientRepDBDecorator(
                dbAdapter, krasnodarFilter, ClientSortField.NAME, true
        );
        System.out.println("   count=" + dbDecorator.getCount());
        for (ClientShort item : dbDecorator.getKNShortList(1, 10)) {
            System.out.println("   " + item);
        }

        System.out.println("\n4. ДЕКОРАТОР ФАЙЛОВ JSON И YAML (фильтр 'ООО', сортировка ID DESC / NAME ASC):");
        ClientFilter oooFilter = new ClientFilter("ООО", null, null);
        ClientRepFileDecorator jsonDecorator = new ClientRepFileDecorator(
                jsonRepo, oooFilter, ClientSortField.ID, false
        );
        ClientRepFileDecorator yamlDecorator = new ClientRepFileDecorator(
                yamlRepo, oooFilter, ClientSortField.NAME, true
        );
        System.out.println("   JSON count=" + jsonDecorator.getCount());
        for (ClientShort item : jsonDecorator.getKNShortList(1, 10)) {
            System.out.println("   " + item);
        }
        System.out.println("   YAML count=" + yamlDecorator.getCount());
        for (ClientShort item : yamlDecorator.getKNShortList(1, 10)) {
            System.out.println("   " + item);
        }

        System.out.println("\n5. ПРОВЕРКА CRUD В POSTGRESQL (add -> replace -> delete):");
        Client created = dbAdapter.add(new Client(
                1,
                "ООО \"НотариусГарант\"",
                "Юридические услуги",
                "г. Краснодар, ул. Мира, д. 50",
                "+7 (918) 100-20-30",
                "2309887766",
                "info@notariusgarant.ru"
        ));
        System.out.println("   Добавлен: " + created.toShortString());
        Client updated = dbAdapter.replaceById(created.getId(), new Client(
                1,
                "ООО \"НотариусГарант Плюс\"",
                "Юридические услуги",
                "г. Краснодар, ул. Мира, д. 52",
                "+7 (918) 100-20-31",
                "2309887766",
                "office@notariusgarant.ru"
        ));
        System.out.println("   Заменён : " + updated.toShortString());
        boolean deleted = dbAdapter.deleteById(created.getId());
        System.out.println("   Удалён  : " + deleted + ", итого в БД: " + dbAdapter.getCount());

        db1.close();
    }
}
