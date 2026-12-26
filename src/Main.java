import db.DatabaseConnection;
import repositories.ClientRepDB;
import repositories.ClientRepDBAdapter;
import repositories.ClientRepFile;
import repositories.ClientRepository;
import repositories.JsonFileStrategy;
import repositories.YamlFileStrategy;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<ClientRepository> repositories = List.of(
                new ClientRepFile("data/clients.json", new JsonFileStrategy()),
                new ClientRepFile("data/clients.yaml", new YamlFileStrategy()),
                new ClientRepDBAdapter(new ClientRepDB())
        );

        for (ClientRepository repo : repositories) {
            System.out.println(repo.getClass().getSimpleName()
                    + " -> count=" + repo.getCount()
                    + ", first=" + repo.getKNShortList(1, 1).get(0));
        }

        DatabaseConnection.getInstance().close();
    }
}
