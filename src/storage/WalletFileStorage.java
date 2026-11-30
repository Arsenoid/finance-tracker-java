package storage;

import model.Budget;
import model.Category;
import model.Operation;
import model.OperationType;
import model.Wallet;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public final class WalletFileStorage {
    private final Path directory;

    public WalletFileStorage(Path directory) {
        if (directory == null) {
            throw new IllegalArgumentException("Каталог кошельков не задан");
        }
        this.directory = directory;
    }

    public Wallet load(String login) {
        Path file = fileFor(login);
        if (!TextFiles.exists(file)) {
            return new Wallet();
        }
        return parse(TextFiles.read(file));
    }

    public void save(String login, Wallet wallet) {
        if (wallet == null) {
            throw new IllegalArgumentException("Кошелёк не задан");
        }
        TextFiles.write(fileFor(login), format(wallet));
    }

    private String format(Wallet wallet) {
        StringBuilder builder = new StringBuilder();
        for (Category category : wallet.getCategories()) {
            builder.append("CATEGORY|")
                    .append(LineCodec.escape(category.getName()))
                    .append('|')
                    .append(category.getType().name())
                    .append('\n');
        }
        for (Budget budget : wallet.getBudgets()) {
            builder.append("BUDGET|")
                    .append(LineCodec.escape(budget.getCategory()))
                    .append('|')
                    .append(budget.getLimit().toPlainString())
                    .append('\n');
        }
        for (Operation operation : wallet.getOperations()) {
            builder.append("OPERATION|")
                    .append(operation.getType().name())
                    .append('|')
                    .append(LineCodec.escape(operation.getCategory()))
                    .append('|')
                    .append(operation.getAmount().toPlainString())
                    .append('|')
                    .append(operation.getDate())
                    .append('|')
                    .append(LineCodec.escape(operation.getComment()))
                    .append('\n');
        }
        return builder.toString();
    }

    private Wallet parse(String content) {
        Wallet wallet = new Wallet();
        for (String line : content.split("\\R", -1)) {
            if (line.isBlank()) {
                continue;
            }
            try {
                apply(wallet, line);
            } catch (StorageException exception) {
                throw exception;
            } catch (RuntimeException exception) {
                throw new StorageException("Не удалось прочитать строку кошелька: " + line, exception);
            }
        }
        return wallet;
    }

    private void apply(Wallet wallet, String line) {
        List<String> parts = LineCodec.split(line);
        switch (parts.get(0)) {
            case "CATEGORY" -> {
                if (parts.size() != 3) {
                    throw broken(line);
                }
                wallet.addCategory(new Category(parts.get(1), OperationType.valueOf(parts.get(2))));
            }
            case "BUDGET" -> {
                if (parts.size() != 3) {
                    throw broken(line);
                }
                wallet.setBudget(parts.get(1), new BigDecimal(parts.get(2)));
            }
            case "OPERATION" -> {
                if (parts.size() != 6) {
                    throw broken(line);
                }
                wallet.addOperation(new Operation(
                        OperationType.valueOf(parts.get(1)),
                        parts.get(2),
                        new BigDecimal(parts.get(3)),
                        parseDate(parts.get(4), line),
                        parts.get(5)
                ));
            }
            default -> throw broken(line);
        }
    }

    private LocalDateTime parseDate(String value, String line) {
        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException exception) {
            throw new StorageException("Не удалось прочитать строку кошелька: " + line, exception);
        }
    }

    private StorageException broken(String line) {
        return new StorageException("Не удалось прочитать строку кошелька: " + line);
    }

    private Path fileFor(String login) {
        if (login == null || login.isBlank()
                || login.contains("/")
                || login.contains("\\")
                || login.equals(".")
                || login.equals("..")) {
            throw new StorageException("Некорректный логин для файла кошелька");
        }
        return directory.resolve(login + ".txt");
    }
}
