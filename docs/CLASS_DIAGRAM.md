# Диаграмма классов ЛР2 (Пункт 6: Стратегия + Одиночка + Адаптер)

```mermaid
classDiagram
    class ClientRepository {
        <<interface>>
        +getById(int id) Client
        +getKNShortList(int k, int n) List~ClientShort~
        +add(Client client) Client
        +replaceById(int id, Client updatedData) Client
        +deleteById(int id) boolean
        +getCount() int
    }

    class ClientRepFile {
        -Path filePath
        -FileStorageStrategy strategy
        -List~Client~ clients
        +ClientRepFile(String filePath, FileStorageStrategy strategy)
        +getStrategy() FileStorageStrategy
        +setStrategy(FileStorageStrategy strategy) void
        +readAll() List~Client~
        +writeAll() void
        +getAll() List~Client~
        +getById(int id) Client
        +getKNShortList(int k, int n) List~ClientShort~
        +sortByName() void
        +add(Client client) Client
        +replaceById(int id, Client updatedData) Client
        +deleteById(int id) boolean
        +getCount() int
    }

    class FileStorageStrategy {
        <<interface>>
        +parse(String content) List~Client~
        +serialize(List~Client~ data) String
    }

    class JsonFileStrategy {
        +parse(String content) List~Client~
        +serialize(List~Client~ data) String
    }

    class YamlFileStrategy {
        +parse(String content) List~Client~
        +serialize(List~Client~ data) String
    }

    class ClientRepDBAdapter {
        -ClientRepDB adaptee
        +ClientRepDBAdapter(ClientRepDB adaptee)
        +getAdaptee() ClientRepDB
        +getById(int id) Client
        +getKNShortList(int k, int n) List~ClientShort~
        +add(Client client) Client
        +replaceById(int id, Client updatedData) Client
        +deleteById(int id) boolean
        +getCount() int
    }

    class ClientRepDB {
        -DatabaseConnection db
        +ClientRepDB()
        +ClientRepDB(DatabaseConnection db)
        +getDb() DatabaseConnection
        +getById(int id) Client
        +getKNShortList(int k, int n) List~ClientShort~
        +add(Client client) Client
        +replaceById(int id, Client updatedData) Client
        +deleteById(int id) boolean
        +getCount() int
    }

    class DatabaseConnection {
        <<singleton>>
        -DatabaseConnection instance$
        -Connection connection
        -DatabaseConnection(String url, String user, String password)
        +getInstance() DatabaseConnection$
        +getInstance(String url, String user, String password) DatabaseConnection$
        +getConnection() Connection
        +queryList(String sql, RowMapper~T~ mapper, Object... params) List~T~
        +queryOne(String sql, RowMapper~T~ mapper, Object... params) T
        +executeUpdate(String sql, Object... params) int
        +executeInsertReturningId(String sql, Object... params) int
        +close() void
    }

    class RowMapper~T~ {
        <<interface>>
        +map(ResultSet rs) T
    }

    ClientRepFile ..|> ClientRepository : implements
    ClientRepFile o-- FileStorageStrategy : delegates (Strategy)
    JsonFileStrategy ..|> FileStorageStrategy : implements
    YamlFileStrategy ..|> FileStorageStrategy : implements
    ClientRepDBAdapter ..|> ClientRepository : implements
    ClientRepDBAdapter o-- ClientRepDB : adapts
    ClientRepDB --> DatabaseConnection : delegates
    DatabaseConnection ..> RowMapper : uses
```
