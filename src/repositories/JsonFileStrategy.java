package repositories;

import models.Client;

import java.util.ArrayList;
import java.util.List;

public class JsonFileStrategy implements FileStorageStrategy {

    @Override
    public List<Client> parse(String content) {
        List<Client> parsed = new ArrayList<>();
        String trimmed = content.trim();
        if (trimmed.isEmpty() || trimmed.equals("[]")) {
            return parsed;
        }
        for (String jsonObj : splitJsonObjects(trimmed)) {
            parsed.add(new Client(jsonObj));
        }
        return parsed;
    }

    @Override
    public String serialize(List<Client> data) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < data.size(); i++) {
            Client c = data.get(i);
            sb.append("  {\n");
            sb.append("    \"id\": ").append(c.getId()).append(",\n");
            sb.append("    \"name\": \"").append(escape(c.getName())).append("\",\n");
            sb.append("    \"activityType\": \"").append(escape(c.getActivityType())).append("\",\n");
            sb.append("    \"address\": \"").append(escape(c.getAddress())).append("\",\n");
            sb.append("    \"phone\": \"").append(escape(c.getPhone())).append("\",\n");
            sb.append("    \"inn\": \"").append(escape(c.getInn())).append("\",\n");
            sb.append("    \"email\": \"").append(escape(c.getEmail())).append("\"\n");
            sb.append("  }");
            if (i < data.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("]\n");
        return sb.toString();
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

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
