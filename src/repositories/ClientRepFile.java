package repositories;

import mappers.ClientMapper;
import models.Client;
import models.ClientShort;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ClientRepFile implements ClientRepository {
    private final Path filePath;
    private FileStorageStrategy strategy;
    private final List<Client> clients = new ArrayList<>();

    public ClientRepFile(String filePath, FileStorageStrategy strategy) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Путь к файлу не может быть пустым");
        }
        if (strategy == null) {
            throw new IllegalArgumentException("Стратегия хранения не может быть null");
        }
        this.filePath = Path.of(filePath);
        this.strategy = strategy;
        readAll();
    }

    public FileStorageStrategy getStrategy() {
        return strategy;
    }

    public void setStrategy(FileStorageStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Стратегия хранения не может быть null");
        }
        this.strategy = strategy;
    }

    public List<Client> readAll() {
        clients.clear();
        if (!Files.exists(filePath)) {
            return new ArrayList<>(clients);
        }
        try {
            String content = Files.readString(filePath, StandardCharsets.UTF_8);
            if (!content.trim().isEmpty()) {
                clients.addAll(strategy.parse(content));
            }
            return new ArrayList<>(clients);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка чтения файла: " + filePath, e);
        }
    }

    public void writeAll() {
        String content = strategy.serialize(clients);
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            Files.writeString(filePath, content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка записи файла: " + filePath, e);
        }
    }

    public List<Client> getAll() {
        return new ArrayList<>(clients);
    }

    @Override
    public Client getById(int id) {
        for (Client client : clients) {
            if (client.getId() == id) {
                return client;
            }
        }
        return null;
    }

    @Override
    public List<ClientShort> getKNShortList(int k, int n) {
        if (k < 1 || n < 1) {
            throw new IllegalArgumentException("Параметры k и n должны быть >= 1");
        }
        int start = (k - 1) * n;
        if (start >= clients.size()) {
            return new ArrayList<>();
        }
        int end = Math.min(start + n, clients.size());
        List<ClientShort> result = new ArrayList<>();
        for (int i = start; i < end; i++) {
            result.add(ClientMapper.toShort(clients.get(i)));
        }
        return result;
    }

    public void sortByName() {
        clients.sort(Comparator.comparing(Client::getName, String.CASE_INSENSITIVE_ORDER));
        writeAll();
    }

    @Override
    public Client add(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Объект Client не может быть null");
        }
        ensureUniqueInn(client.getInn(), -1);
        int nextId = 1;
        for (Client existing : clients) {
            if (existing.getId() >= nextId) {
                nextId = existing.getId() + 1;
            }
        }
        Client created = new Client(
                nextId,
                client.getName(),
                client.getActivityType(),
                client.getAddress(),
                client.getPhone(),
                client.getInn(),
                client.getEmail()
        );
        clients.add(created);
        writeAll();
        return created;
    }

    @Override
    public Client replaceById(int id, Client updatedData) {
        if (updatedData == null) {
            throw new IllegalArgumentException("Объект Client не может быть null");
        }
        for (int i = 0; i < clients.size(); i++) {
            if (clients.get(i).getId() == id) {
                ensureUniqueInn(updatedData.getInn(), id);
                Client replaced = new Client(
                        id,
                        updatedData.getName(),
                        updatedData.getActivityType(),
                        updatedData.getAddress(),
                        updatedData.getPhone(),
                        updatedData.getInn(),
                        updatedData.getEmail()
                );
                clients.set(i, replaced);
                writeAll();
                return replaced;
            }
        }
        throw new IllegalArgumentException("Клиент с ID " + id + " не найден");
    }

    @Override
    public boolean deleteById(int id) {
        for (int i = 0; i < clients.size(); i++) {
            if (clients.get(i).getId() == id) {
                clients.remove(i);
                writeAll();
                return true;
            }
        }
        return false;
    }

    @Override
    public int getCount() {
        return clients.size();
    }

    private void ensureUniqueInn(String inn, int ignoreId) {
        for (Client existing : clients) {
            if (existing.getId() != ignoreId && existing.getInn().equals(inn)) {
                throw new IllegalArgumentException("Клиент с ИНН " + inn + " уже существует");
            }
        }
    }
}
