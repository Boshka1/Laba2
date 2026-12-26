import repositories.ClientRepFile;
import repositories.JsonFileStrategy;
import repositories.YamlFileStrategy;

public class Main {
    public static void main(String[] args) {
        ClientRepFile jsonRepo = new ClientRepFile("data/clients.json", new JsonFileStrategy());
        ClientRepFile yamlRepo = new ClientRepFile("data/clients.yaml", new YamlFileStrategy());

        System.out.println("JSON (Стратегия) count=" + jsonRepo.getCount()
                + ", #1=" + jsonRepo.getById(1).toShortString());
        System.out.println("YAML (Стратегия) count=" + yamlRepo.getCount()
                + ", #1=" + yamlRepo.getById(1).toShortString());
    }
}
