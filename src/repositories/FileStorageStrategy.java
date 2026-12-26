package repositories;

import models.Client;

import java.util.List;

public interface FileStorageStrategy {
    List<Client> parse(String content);

    String serialize(List<Client> data);
}
