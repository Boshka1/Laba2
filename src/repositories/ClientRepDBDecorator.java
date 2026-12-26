package repositories;

import db.DatabaseConnection;
import models.ClientShort;

import java.util.ArrayList;
import java.util.List;

public class ClientRepDBDecorator extends ClientRepositoryDecorator {
    private final DatabaseConnection db;
    private final ClientFilter defaultFilter;
    private final ClientSortField defaultSortField;
    private final boolean defaultAscending;

    public ClientRepDBDecorator(ClientRepDBAdapter adapter,
                                ClientFilter filter,
                                ClientSortField sortField,
                                boolean ascending) {
        super(adapter);
        this.db = adapter.getAdaptee().getDb();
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

        StringBuilder sql = new StringBuilder("SELECT id, name, activity_type, phone FROM clients");
        List<Object> params = new ArrayList<>();
        appendWhereClause(sql, params, activeFilter);
        sql.append(" ORDER BY ").append(activeSort.getColumnName());
        sql.append(ascending ? " ASC" : " DESC");
        sql.append(" LIMIT ? OFFSET ?");

        params.add(n);
        params.add((k - 1) * n);
        return db.queryList(sql.toString(), ClientRepDB::mapRowToClientShort, params.toArray());
    }

    @Override
    public int getCount() {
        return getCount(defaultFilter);
    }

    public int getCount(ClientFilter filter) {
        ClientFilter activeFilter = filter != null ? filter : ClientFilter.empty();
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM clients");
        List<Object> params = new ArrayList<>();
        appendWhereClause(sql, params, activeFilter);
        Integer count = db.queryOne(sql.toString(), rs -> rs.getInt(1), params.toArray());
        return count != null ? count : 0;
    }

    private static void appendWhereClause(StringBuilder sql, List<Object> params, ClientFilter filter) {
        List<String> conditions = new ArrayList<>();
        if (filter.getNameContains() != null) {
            conditions.add("name ILIKE ?");
            params.add("%" + filter.getNameContains() + "%");
        }
        if (filter.getActivityTypeContains() != null) {
            conditions.add("activity_type ILIKE ?");
            params.add("%" + filter.getActivityTypeContains() + "%");
        }
        if (filter.getAddressContains() != null) {
            conditions.add("address ILIKE ?");
            params.add("%" + filter.getAddressContains() + "%");
        }
        if (!conditions.isEmpty()) {
            sql.append(" WHERE ").append(String.join(" AND ", conditions));
        }
    }
}
