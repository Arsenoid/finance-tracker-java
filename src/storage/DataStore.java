package storage;

import model.User;
import model.Wallet;

import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class DataStore {
    private final Path usersFile;
    private final UserRepository users = new UserRepository();
    private final WalletFileStorage wallets;
    private final Set<String> changed = new LinkedHashSet<>();

    public DataStore(Path dataDirectory) {
        if (dataDirectory == null) {
            throw new IllegalArgumentException("Каталог данных не задан");
        }
        this.usersFile = dataDirectory.resolve("users.txt");
        this.wallets = new WalletFileStorage(dataDirectory.resolve("wallets"));
    }

    public UserRepository users() {
        return users;
    }

    public void load() {
        users.clear();
        changed.clear();
        if (!TextFiles.exists(usersFile)) {
            return;
        }
        String content = TextFiles.read(usersFile);
        for (String line : content.split("\\R", -1)) {
            if (line.isBlank()) {
                continue;
            }
            List<String> parts = LineCodec.split(line);
            if (parts.size() != 2 || parts.get(0).isBlank() || parts.get(1).isBlank()) {
                throw new StorageException("Не удалось прочитать строку пользователя: " + line);
            }
            String login = parts.get(0).trim();
            Wallet wallet = wallets.load(login);
            users.register(new User(login, parts.get(1), wallet));
        }
    }

    public User register(String login, String password) {
        User user = new User(login, password, new Wallet());
        users.register(user);
        changed.add(user.getLogin());
        return user;
    }

    public Optional<User> findByLogin(String login) {
        return users.findByLogin(login);
    }

    public List<String> logins() {
        return users.logins();
    }

    public void reloadWallet(String login) {
        User user = users.findByLogin(login)
                .orElseThrow(() -> new StorageException("Пользователь не найден: " + login));
        user.getWallet().restore(wallets.load(user.getLogin()));
    }

    public void markChanged(String login) {
        User user = users.findByLogin(login)
                .orElseThrow(() -> new StorageException("Пользователь не найден: " + login));
        changed.add(user.getLogin());
    }

    public void save() {
        writeUsers();
        for (String login : List.copyOf(changed)) {
            User user = users.findByLogin(login)
                    .orElseThrow(() -> new StorageException("Пользователь не найден: " + login));
            wallets.save(user.getLogin(), user.getWallet());
        }
        changed.clear();
    }

    private void writeUsers() {
        StringBuilder builder = new StringBuilder();
        for (User user : users.all()) {
            builder.append(LineCodec.escape(user.getLogin()))
                    .append('|')
                    .append(LineCodec.escape(user.getPassword()))
                    .append('\n');
        }
        TextFiles.write(usersFile, builder.toString());
    }
}
