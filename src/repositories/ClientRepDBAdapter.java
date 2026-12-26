package repositories;

import models.Client;
import models.ClientShort;

import java.util.List;

public class ClientRepDBAdapter implements ClientRepository {
    private final ClientRepDB adaptee;

    public ClientRepDBAdapter(ClientRepDB adaptee) {
        if (adaptee == null) {
            throw new IllegalArgumentException("ClientRepDB не может быть null");
        }
        this.adaptee = adaptee;
    }

    public ClientRepDB getAdaptee() {
        return adaptee;
    }

    @Override
    public Client getById(int id) {
        return adaptee.getById(id);
    }

    @Override
    public List<ClientShort> getKNShortList(int k, int n) {
        return adaptee.getKNShortList(k, n);
    }

    @Override
    public Client add(Client client) {
        return adaptee.add(client);
    }

    @Override
    public Client replaceById(int id, Client updatedData) {
        return adaptee.replaceById(id, updatedData);
    }

    @Override
    public boolean deleteById(int id) {
        return adaptee.deleteById(id);
    }

    @Override
    public int getCount() {
        return adaptee.getCount();
    }
}
