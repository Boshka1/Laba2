package models;

import utils.ValidationUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Client extends BaseClient {
    private String address;
    private String inn;
    private String email;

    private static final String INN_REGEX = "^\\d{10}$|^\\d{12}$";
    private static final String EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final Pattern JSON_FIELD_PATTERN = Pattern.compile(
            "\"([^\"]+)\"\\s*:\\s*(?:\"((?:\\\\.|[^\"\\\\])*)\"|(-?\\d+))"
    );

    public Client(int id, String name, String activityType, String address,
                  String phone, String inn, String email) {
        super(id, name, activityType, phone);
        setAddress(address);
        setInn(inn);
        setEmail(email);
    }

    public Client(String data) {
        this(parseData(data));
    }

    private Client(String[] fields) {
        super(parseId(fields[0]), fields[1], fields[2], fields[4]);
        setAddress(fields[3]);
        setInn(fields[5]);
        setEmail(fields[6]);
    }

    private static String[] parseData(String data) {
        if (ValidationUtils.isBlank(data)) {
            throw new IllegalArgumentException("Строка данных не может быть пустой");
        }
        String trimmed = data.trim();
        if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
            return parseJson(trimmed);
        }
        return splitCsv(trimmed, 7);
    }

    private static String[] parseJson(String json) {
        Map<String, String> map = parseSimpleJson(json);
        String[] keys = {"id", "name", "activityType", "address", "phone", "inn", "email"};
        String[] values = new String[keys.length];
        for (int i = 0; i < keys.length; i++) {
            String value = map.get(keys[i]);
            if (value == null) {
                throw new IllegalArgumentException("В JSON отсутствует обязательное поле: " + keys[i]);
            }
            values[i] = value.trim();
        }
        return values;
    }

    private static Map<String, String> parseSimpleJson(String json) {
        Map<String, String> map = new HashMap<>();
        Matcher matcher = JSON_FIELD_PATTERN.matcher(json);
        while (matcher.find()) {
            String key = matcher.group(1);
            String value = matcher.group(2) != null ? unescapeJson(matcher.group(2)) : matcher.group(3);
            map.put(key, value);
        }
        return map;
    }

    private static String unescapeJson(String value) {
        return value.replace("\\\"", "\"").replace("\\\\", "\\");
    }

    public static boolean validateAddress(String address) {
        return ValidationUtils.checkLength(address, 5, 300);
    }

    public static boolean validateInn(String inn) {
        return ValidationUtils.matchesRegex(inn, INN_REGEX);
    }

    public static boolean validateEmail(String email) {
        return ValidationUtils.matchesRegex(email, EMAIL_REGEX);
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        if (!validateAddress(address)) {
            throw new IllegalArgumentException("Некорректный адрес (от 5 до 300 символов): " + address);
        }
        this.address = address.trim();
    }

    public String getInn() {
        return inn;
    }

    public void setInn(String inn) {
        if (!validateInn(inn)) {
            throw new IllegalArgumentException("Некорректный ИНН (нужно 10 или 12 цифр): " + inn);
        }
        this.inn = inn.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (!validateEmail(email)) {
            throw new IllegalArgumentException("Некорректный email: " + email);
        }
        this.email = email.trim();
    }

    @Override
    public String toString() {
        return "Клиент [ID: " + getId() + "]\n" +
                "  Название        : " + getName() + "\n" +
                "  Вид деятельности: " + getActivityType() + "\n" +
                "  Адрес           : " + address + "\n" +
                "  Телефон         : " + getPhone() + "\n" +
                "  ИНН             : " + inn + "\n" +
                "  Email           : " + email;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Client client = (Client) o;
        return Objects.equals(inn, client.inn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(inn);
    }
}
