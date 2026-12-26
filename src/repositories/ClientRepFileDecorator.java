package repositories;

import mappers.ClientMapper;
import models.Client;
import models.ClientShort;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ClientRepFileDecorator extends ClientRepositoryDecorator {
    private final ClientRepFile fileRepository;
    private final ClientFilter defaultFilter;
    private final ClientSortField defaultSortField;
    private final boolean defaultAscending;

    public ClientRepFileDecorator(ClientRepFile fileRepository,
                                  ClientFilter filter,
                                  ClientSortField sortField,
                                  boolean ascending) {
        super(fileRepository);
        this.fileRepository = fileRepository;
        this.defaultFilter = filter != null ? filter : ClientFilter.empty();
        this.defaultSortField = sortField != null ? sortField : ClientSortField.ID;
        this.defaultAscending = ascending;
    }

    @Override
    public List<ClientShort> getKNShortList(int k, int n) {
        return getKNShortList(k, n, defaultFilter, defaultSortField, defaultAscending);
    }

    public List<ClientShort> getKNShortList(int k, int n,
                                            ClientFilter filter,
                                            ClientSortField sortField,
                                            boolean ascending) {
        if (k < 1 || n < 1) {
            throw new IllegalArgumentException("Параметры k и n должны быть >= 1");
        }
        ClientFilter activeFilter = filter != null ? filter : ClientFilter.empty();
        ClientSortField activeSort = sortField != null ? sortField : ClientSortField.ID;

        List<Client> filtered = new ArrayList<>();
        for (Client client : fileRepository.getAll()) {
            if (activeFilter.matches(client)) {
                filtered.add(client);
            }
        }
        filtered.sort(buildComparator(activeSort, ascending));

        int start = (k - 1) * n;
        if (start >= filtered.size()) {
            return new ArrayList<>();
        }
        int end = Math.min(start + n, filtered.size());
        List<ClientShort> result = new ArrayList<>();
        for (int i = start; i < end; i++) {
            result.add(ClientMapper.toShort(filtered.get(i)));
        }
        return result;
    }

    @Override
    public int getCount() {
        return getCount(defaultFilter);
    }

    public int getCount(ClientFilter filter) {
        ClientFilter activeFilter = filter != null ? filter : ClientFilter.empty();
        int count = 0;
        for (Client client : fileRepository.getAll()) {
            if (activeFilter.matches(client)) {
                count++;
            }
        }
        return count;
    }

    private static Comparator<Client> buildComparator(ClientSortField sortField, boolean ascending) {
        Comparator<Client> comparator;
        switch (sortField) {
            case NAME:
                comparator = Comparator.comparing(Client::getName, String.CASE_INSENSITIVE_ORDER);
                break;
            case ACTIVITY_TYPE:
                comparator = Comparator.comparing(Client::getActivityType, String.CASE_INSENSITIVE_ORDER);
                break;
            case INN:
                comparator = Comparator.comparing(Client::getInn);
                break;
            case ID:
            default:
                comparator = Comparator.comparingInt(Client::getId);
                break;
        }
        return ascending ? comparator : comparator.reversed();
    }
}
