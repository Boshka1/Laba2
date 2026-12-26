package models;

import utils.ValidationUtils;

import java.util.Objects;

public abstract class BaseClient {
    private int id;
    private String name;
    private String activityType;
    private String phone;

    private static final String PHONE_REGEX =
            "^(\\+7|8)[\\s\\-]?\\(?\\d{3}\\)?[\\s\\-]?\\d{3}[\\s\\-]?\\d{2}[\\s\\-]?\\d{2}$";

    protected BaseClient(int id, String name, String activityType, String phone) {
        setId(id);
        setName(name);
        setActivityType(activityType);
        setPhone(phone);
    }

    protected static int parseId(String rawId) {
        if (ValidationUtils.isBlank(rawId)) {
            throw new IllegalArgumentException("ID не может быть пустым");
        }
        try {
            return Integer.parseInt(rawId.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректный формат ID: " + rawId);
        }
    }

    protected static String[] splitCsv(String csvLine, int expectedCount) {
        if (ValidationUtils.isBlank(csvLine)) {
            throw new IllegalArgumentException("Строка не может быть пустой");
        }
        String[] parts = csvLine.trim().split(";", -1);
        if (parts.length != expectedCount) {
            throw new IllegalArgumentException(
                    "В CSV ожидалось " + expectedCount + " полей через ';', получено: " + parts.length
            );
        }
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
        }
        return parts;
    }

    public static boolean validateId(int id) {
        return id > 0;
    }

    public static boolean validateName(String name) {
        return ValidationUtils.checkLength(name, 2, 255);
    }

    public static boolean validateActivityType(String activityType) {
        return ValidationUtils.checkLength(activityType, 2, 150);
    }

    public static boolean validatePhone(String phone) {
        return ValidationUtils.matchesRegex(phone, PHONE_REGEX);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (!validateId(id)) {
            throw new IllegalArgumentException("Некорректный ID (должен быть > 0): " + id);
        }
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (!validateName(name)) {
            throw new IllegalArgumentException("Некорректное название (от 2 до 255 символов): " + name);
        }
        this.name = name.trim();
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        if (!validateActivityType(activityType)) {
            throw new IllegalArgumentException("Некорректный вид деятельности (от 2 до 150 символов): " + activityType);
        }
        this.activityType = activityType.trim();
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        if (!validatePhone(phone)) {
            throw new IllegalArgumentException("Некорректный телефон: " + phone);
        }
        this.phone = phone.trim();
    }

    public String toShortString() {
        return String.format("[#%d] %s | %s | Тел: %s", id, name, activityType, phone);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        BaseClient that = (BaseClient) o;
        return Objects.equals(name, that.name) && Objects.equals(phone, that.phone);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, phone);
    }
}
