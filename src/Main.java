import models.Client;
import models.ClientShort;
import repositories.ClientRepJson;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        ClientRepJson jsonRepo = new ClientRepJson("data/clients.json");

        System.out.println("Всего клиентов в JSON: " + jsonRepo.getCount());
        System.out.println("Клиент #2: " + jsonRepo.getById(2).toShortString());

        List<ClientShort> page2 = jsonRepo.getKNShortList(2, 2);
        System.out.println("Страница 2 по 2 элемента:");
        for (ClientShort item : page2) {
            System.out.println("  " + item);
        }

        Client added = jsonRepo.add(new Client(
                1,
                "ООО \"НотариусПлюс\"",
                "Юридические услуги",
                "г. Краснодар, ул. Мира, д. 50",
                "+7 (918) 100-20-30",
                "2309887766",
                "info@notariusplus.ru"
        ));
        System.out.println("Добавлен с новым ID=" + added.getId() + ", всего: " + jsonRepo.getCount());

        jsonRepo.replaceById(added.getId(), new Client(
                1,
                "ООО \"НотариусПлюс Групп\"",
                "Юридические услуги",
                "г. Краснодар, ул. Мира, д. 52",
                "+7 (918) 100-20-31",
                "2309887766",
                "office@notariusplus.ru"
        ));
        System.out.println("После замены: " + jsonRepo.getById(added.getId()).toShortString());

        jsonRepo.deleteById(added.getId());
        System.out.println("После удаления, всего: " + jsonRepo.getCount());
    }
}
