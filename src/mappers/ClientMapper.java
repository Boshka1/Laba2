package mappers;

import models.Client;
import models.ClientShort;

public final class ClientMapper {
    private ClientMapper() {
    }

    public static ClientShort toShort(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Объект Client не может быть null");
        }
        return new ClientShort(
                client.getId(),
                client.getName(),
                client.getActivityType(),
                client.getPhone()
        );
    }

    public static Client toFull(ClientShort shortClient, String address, String inn, String email) {
        if (shortClient == null) {
            throw new IllegalArgumentException("Объект ClientShort не может быть null");
        }
        return new Client(
                shortClient.getId(),
                shortClient.getName(),
                shortClient.getActivityType(),
                address,
                shortClient.getPhone(),
                inn,
                email
        );
    }
}
