package storage;

import model.User;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class UserRepository {
    private final Map<String, User> users = new LinkedHashMap<>();

    public void register(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Пользователь не задан");
        }
        if (users.containsKey(user.getLogin())) {
            throw new StorageException("Пользователь уже существует: " + user.getLogin());
        }
        users.put(user.getLogin(), user);
    }

    public Optional<User> findByLogin(String login) {
        if (login == null || login.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(users.get(login.trim()));
    }

    public List<String> logins() {
        return List.copyOf(users.keySet());
    }

    public List<User> all() {
        return List.copyOf(users.values());
    }

    void clear() {
        users.clear();
    }
}
