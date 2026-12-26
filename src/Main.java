import models.Client;
import models.ClientShort;
import repositories.ClientRepJson;
import repositories.ClientRepYaml;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        ClientRepJson jsonRepo = new ClientRepJson("data/clients.json");
        ClientRepYaml yamlRepo = new ClientRepYaml("data/clients.yaml");

        System.out.println("JSON count: " + jsonRepo.getCount());
        System.out.println("YAML count: " + yamlRepo.getCount());

        List<ClientShort> page1 = yamlRepo.getKNShortList(1, 3);
        System.out.println("YAML страница 1 по 3 элемента:");
        for (ClientShort item : page1) {
            System.out.println("  " + item);
        }

        Client added = yamlRepo.add(new Client(
                1,
                "ООО \"НотариусПлюс\"",
                "Юридические услуги",
                "г. Краснодар, ул. Мира, д. 50",
                "+7 (918) 100-20-30",
                "2309887766",
                "info@notariusplus.ru"
        ));
        System.out.println("YAML добавлен с ID=" + added.getId() + ", всего: " + yamlRepo.getCount());
        yamlRepo.deleteById(added.getId());
        System.out.println("YAML после удаления, всего: " + yamlRepo.getCount());
    }
}
