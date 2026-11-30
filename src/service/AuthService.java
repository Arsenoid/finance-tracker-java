package service;

import model.User;
import storage.DataStore;
import validation.InputValidator;

import java.util.Optional;

public final class AuthService {
    private final DataStore store;
    private final InputValidator validator;
    private User current;

    public AuthService(DataStore store) {
        this(store, new InputValidator());
    }

    public AuthService(DataStore store, InputValidator validator) {
        if (store == null) {
            throw new IllegalArgumentException("Хранилище не задано");
        }
        if (validator == null) {
            throw new IllegalArgumentException("Проверка ввода не задана");
        }
        this.store = store;
        this.validator = validator;
    }

    public void open() {
        store.load();
        current = null;
    }

    public User register(String rawLogin, String rawPassword) {
        String login = validator.login(rawLogin);
        String password = validator.password(rawPassword);
        if (store.findByLogin(login).isPresent()) {
            throw new AuthException("Пользователь уже существует: " + login);
        }
        User user = store.register(login, password);
        store.save();
        return user;
    }

    public User login(String rawLogin, String rawPassword) {
        String login = validator.login(rawLogin);
        String password = validator.password(rawPassword);
        User user = store.findByLogin(login)
                .orElseThrow(() -> new AuthException("Пользователь не найден: " + login));
        if (!user.hasPassword(password)) {
            throw new AuthException("Неверный пароль");
        }
        if (current != null) {
            logout();
        }
        store.reloadWallet(login);
        current = store.findByLogin(login)
                .orElseThrow(() -> new AuthException("Пользователь не найден: " + login));
        return current;
    }

    public void logout() {
        User user = requireUser();
        store.markChanged(user.getLogin());
        store.save();
        current = null;
    }

    public User requireUser() {
        if (current == null) {
            throw new AuthException("Никто не авторизован");
        }
        return current;
    }

    public void markCurrentChanged() {
        store.markChanged(requireUser().getLogin());
    }

    public void executeAuthorized(Runnable command) {
        if (command == null) {
            throw new IllegalArgumentException("Команда не задана");
        }
        requireUser();
        command.run();
    }

    public Optional<User> currentUser() {
        return Optional.ofNullable(current);
    }
}
