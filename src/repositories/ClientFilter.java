package repositories;

import models.Client;

public final class ClientFilter {
    private final String nameContains;
    private final String activityTypeContains;
    private final String addressContains;

    public ClientFilter(String nameContains, String activityTypeContains, String addressContains) {
        this.nameContains = normalize(nameContains);
        this.activityTypeContains = normalize(activityTypeContains);
        this.addressContains = normalize(addressContains);
    }

    public static ClientFilter empty() {
        return new ClientFilter(null, null, null);
    }

    public String getNameContains() {
        return nameContains;
    }

    public String getActivityTypeContains() {
        return activityTypeContains;
    }

    public String getAddressContains() {
        return addressContains;
    }

    public boolean matches(Client client) {
        if (client == null) {
            return false;
        }
        if (nameContains != null && !containsIgnoreCase(client.getName(), nameContains)) {
            return false;
        }
        if (activityTypeContains != null && !containsIgnoreCase(client.getActivityType(), activityTypeContains)) {
            return false;
        }
        return addressContains == null || containsIgnoreCase(client.getAddress(), addressContains);
    }

    private static String normalize(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    private static boolean containsIgnoreCase(String text, String needle) {
        return text != null && text.toLowerCase().contains(needle.toLowerCase());
    }
}
