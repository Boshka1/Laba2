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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClientRepYaml {
    private final Path filePath;
    private final List<Client> clients = new ArrayList<>();

    public ClientRepYaml(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Путь к файлу не может быть пустым");
        }
        this.filePath = Path.of(filePath);
        readAll();
    }

    public List<Client> readAll() {
        clients.clear();
        if (!Files.exists(filePath)) {
            return new ArrayList<>(clients);
        }
        try {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            Map<String, String> current = null;
            for (String rawLine : lines) {
                String trimmed = rawLine.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                if (trimmed.startsWith("- ")) {
                    if (current != null && !current.isEmpty()) {
                        clients.add(mapToClient(current));
                    }
                    current = new HashMap<>();
                    parseYamlEntry(trimmed.substring(2).trim(), current);
                } else if (current != null) {
                    parseYamlEntry(trimmed, current);
                }
            }
            if (current != null && !current.isEmpty()) {
                clients.add(mapToClient(current));
            }
            return new ArrayList<>(clients);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка чтения YAML-файла: " + filePath, e);
        }
    }

    public void writeAll() {
        StringBuilder sb = new StringBuilder();
        for (Client c : clients) {
            sb.append("- id: ").append(c.getId()).append("\n");
            sb.append("  name: \"").append(escapeYaml(c.getName())).append("\"\n");
            sb.append("  activityType: \"").append(escapeYaml(c.getActivityType())).append("\"\n");
            sb.append("  address: \"").append(escapeYaml(c.getAddress())).append("\"\n");
            sb.append("  phone: \"").append(escapeYaml(c.getPhone())).append("\"\n");
            sb.append("  inn: \"").append(escapeYaml(c.getInn())).append("\"\n");
            sb.append("  email: \"").append(escapeYaml(c.getEmail())).append("\"\n");
        }
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            Files.writeString(filePath, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка записи YAML-файла: " + filePath, e);
        }
    }

    public Client getById(int id) {
        for (Client client : clients) {
            if (client.getId() == id) {
                return client;
            }
        }
        return null;
    }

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

    private static void parseYamlEntry(String line, Map<String, String> target) {
        int colonIndex = line.indexOf(':');
        if (colonIndex <= 0) {
            return;
        }
        String key = line.substring(0, colonIndex).trim();
        String rawValue = line.substring(colonIndex + 1).trim();
        if (rawValue.length() >= 2 && rawValue.startsWith("\"") && rawValue.endsWith("\"")) {
            rawValue = unescapeYaml(rawValue.substring(1, rawValue.length() - 1));
        } else if (rawValue.length() >= 2 && rawValue.startsWith("'") && rawValue.endsWith("'")) {
            rawValue = rawValue.substring(1, rawValue.length() - 1);
        }
        target.put(key, rawValue);
    }

    private static Client mapToClient(Map<String, String> map) {
        String[] keys = {"id", "name", "activityType", "address", "phone", "inn", "email"};
        for (String key : keys) {
            if (!map.containsKey(key)) {
                throw new IllegalArgumentException("В YAML отсутствует обязательное поле: " + key);
            }
        }
        int id;
        try {
            id = Integer.parseInt(map.get("id").trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректный ID в YAML: " + map.get("id"));
        }
        return new Client(
                id,
                map.get("name"),
                map.get("activityType"),
                map.get("address"),
                map.get("phone"),
                map.get("inn"),
                map.get("email")
        );
    }

    private static String escapeYaml(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String unescapeYaml(String value) {
        return value.replace("\\\"", "\"").replace("\\\\", "\\");
    }
}
