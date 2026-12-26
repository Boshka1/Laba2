package repositories;

import models.Client;
import models.ClientShort;

import java.util.List;

public interface ClientRepository {
    Client getById(int id);

    List<ClientShort> getKNShortList(int k, int n);

    Client add(Client client);

    Client replaceById(int id, Client updatedData);

    boolean deleteById(int id);

    int getCount();
}
