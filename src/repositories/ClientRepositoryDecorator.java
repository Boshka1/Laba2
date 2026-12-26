package repositories;

import models.Client;
import models.ClientShort;

import java.util.List;

public abstract class ClientRepositoryDecorator implements ClientRepository {
    protected final ClientRepository wrapped;

    protected ClientRepositoryDecorator(ClientRepository wrapped) {
        if (wrapped == null) {
            throw new IllegalArgumentException("Оборачиваемый репозиторий не может быть null");
        }
        this.wrapped = wrapped;
    }

    @Override
    public Client getById(int id) {
        return wrapped.getById(id);
    }

    @Override
    public List<ClientShort> getKNShortList(int k, int n) {
        return wrapped.getKNShortList(k, n);
    }

    @Override
    public Client add(Client client) {
        return wrapped.add(client);
    }

    @Override
    public Client replaceById(int id, Client updatedData) {
        return wrapped.replaceById(id, updatedData);
    }

    @Override
    public boolean deleteById(int id) {
        return wrapped.deleteById(id);
    }

    @Override
    public int getCount() {
        return wrapped.getCount();
    }
}
