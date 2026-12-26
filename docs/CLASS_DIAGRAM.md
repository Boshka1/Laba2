# Диаграмма классов ЛР2 (Пункт 3: паттерн Стратегия вместо наследования)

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

    ClientRepFile ..|> ClientRepository : implements
    ClientRepFile o-- FileStorageStrategy : delegates (Strategy)
    JsonFileStrategy ..|> FileStorageStrategy : implements
    YamlFileStrategy ..|> FileStorageStrategy : implements
```
