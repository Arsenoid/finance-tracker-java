package model;

import java.util.Objects;

public final class User {
    private final String login;
    private final String password;
    private final Wallet wallet;

    public User(String login, String password, Wallet wallet) {
        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("Логин не может быть пустым");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Пароль не может быть пустым");
        }
        if (wallet == null) {
            throw new IllegalArgumentException("Кошелёк не задан");
        }
        this.login = login.trim();
        this.password = password;
        this.wallet = wallet;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public Wallet getWallet() {
        return wallet;
    }

    public boolean hasPassword(String password) {
        return this.password.equals(password);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof User user)) {
            return false;
        }
        return login.equals(user.login);
    }

    @Override
    public int hashCode() {
        return Objects.hash(login);
    }

    @Override
    public String toString() {
        return login;
    }
}
