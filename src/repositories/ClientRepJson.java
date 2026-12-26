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

public class ClientRepJson {
    private final Path filePath;
    private final List<Client> clients = new ArrayList<>();

    public ClientRepJson(String filePath) {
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
            String content = Files.readString(filePath, StandardCharsets.UTF_8).trim();
            if (content.isEmpty() || content.equals("[]")) {
                return new ArrayList<>(clients);
            }
            for (String jsonObj : splitJsonObjects(content)) {
                clients.add(new Client(jsonObj));
            }
            return new ArrayList<>(clients);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка чтения JSON-файла: " + filePath, e);
        }
    }

    public void writeAll() {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < clients.size(); i++) {
            Client c = clients.get(i);
            sb.append("  {\n");
            sb.append("    \"id\": ").append(c.getId()).append(",\n");
            sb.append("    \"name\": \"").append(escapeJson(c.getName())).append("\",\n");
            sb.append("    \"activityType\": \"").append(escapeJson(c.getActivityType())).append("\",\n");
            sb.append("    \"address\": \"").append(escapeJson(c.getAddress())).append("\",\n");
            sb.append("    \"phone\": \"").append(escapeJson(c.getPhone())).append("\",\n");
            sb.append("    \"inn\": \"").append(escapeJson(c.getInn())).append("\",\n");
            sb.append("    \"email\": \"").append(escapeJson(c.getEmail())).append("\"\n");
            sb.append("  }");
            if (i < clients.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("]\n");
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            Files.writeString(filePath, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка записи JSON-файла: " + filePath, e);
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

    private static List<String> splitJsonObjects(String jsonArray) {
        List<String> objects = new ArrayList<>();
        boolean inQuotes = false;
        boolean escaped = false;
        int depth = 0;
        int start = -1;
        for (int i = 0; i < jsonArray.length(); i++) {
            char ch = jsonArray.charAt(i);
            if (escaped) {
                escaped = false;
                continue;
            }
            if (ch == '\\' && inQuotes) {
                escaped = true;
                continue;
            }
            if (ch == '"') {
                inQuotes = !inQuotes;
                continue;
            }
            if (!inQuotes) {
                if (ch == '{') {
                    if (depth == 0) {
                        start = i;
                    }
                    depth++;
                } else if (ch == '}') {
                    depth--;
                    if (depth == 0 && start != -1) {
                        objects.add(jsonArray.substring(start, i + 1));
                        start = -1;
                    }
                }
            }
        }
        return objects;
    }

    private static String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
