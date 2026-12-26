package repositories;

import models.Client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class YamlFileStrategy implements FileStorageStrategy {

    @Override
    public List<Client> parse(String content) {
        List<Client> parsed = new ArrayList<>();
        String[] lines = content.split("\\R");
        Map<String, String> current = null;
        for (String rawLine : lines) {
            String trimmed = rawLine.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            if (trimmed.startsWith("- ")) {
                if (current != null && !current.isEmpty()) {
                    parsed.add(mapToClient(current));
                }
                current = new HashMap<>();
                parseYamlEntry(trimmed.substring(2).trim(), current);
            } else if (current != null) {
                parseYamlEntry(trimmed, current);
            }
        }
        if (current != null && !current.isEmpty()) {
            parsed.add(mapToClient(current));
        }
        return parsed;
    }

    @Override
    public String serialize(List<Client> data) {
        StringBuilder sb = new StringBuilder();
        for (Client c : data) {
            sb.append("- id: ").append(c.getId()).append("\n");
            sb.append("  name: \"").append(escape(c.getName())).append("\"\n");
            sb.append("  activityType: \"").append(escape(c.getActivityType())).append("\"\n");
            sb.append("  address: \"").append(escape(c.getAddress())).append("\"\n");
            sb.append("  phone: \"").append(escape(c.getPhone())).append("\"\n");
            sb.append("  inn: \"").append(escape(c.getInn())).append("\"\n");
            sb.append("  email: \"").append(escape(c.getEmail())).append("\"\n");
        }
        return sb.toString();
    }

    private static void parseYamlEntry(String line, Map<String, String> target) {
        int colonIndex = line.indexOf(':');
        if (colonIndex <= 0) {
            return;
        }
        String key = line.substring(0, colonIndex).trim();
        String rawValue = line.substring(colonIndex + 1).trim();
        if (rawValue.length() >= 2 && rawValue.startsWith("\"") && rawValue.endsWith("\"")) {
            rawValue = unescape(rawValue.substring(1, rawValue.length() - 1));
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

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String unescape(String value) {
        return value.replace("\\\"", "\"").replace("\\\\", "\\");
    }
}
