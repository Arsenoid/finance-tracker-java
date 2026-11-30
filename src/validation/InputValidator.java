package validation;

import java.math.BigDecimal;
import java.util.function.Consumer;

public final class InputValidator {
    private static final int MIN_PASSWORD_LENGTH = 4;

    public String login(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException("Логин не может быть пустым");
        }
        return raw.trim();
    }

    public String password(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException("Пароль не может быть пустым");
        }
        if (raw.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("Пароль должен содержать не меньше 4 символов");
        }
        return raw;
    }

    public String categoryName(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException("Имя категории не может быть пустым");
        }
        return raw.trim();
    }

    public BigDecimal amount(String raw) {
        BigDecimal value = parseNumber(raw, "Сумма должна быть числом");
        if (value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Сумма должна быть больше нуля");
        }
        return value;
    }

    public BigDecimal budgetLimit(String raw) {
        BigDecimal value = parseNumber(raw, "Лимит бюджета должен быть числом");
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Лимит бюджета не может быть отрицательным");
        }
        return value;
    }

    public boolean execute(Runnable command, Consumer<String> onInvalidInput) {
        if (command == null) {
            throw new IllegalArgumentException("Команда не задана");
        }
        if (onInvalidInput == null) {
            throw new IllegalArgumentException("Обработчик сообщения не задан");
        }
        try {
            command.run();
            return true;
        } catch (ValidationException exception) {
            onInvalidInput.accept(exception.getMessage());
            return false;
        }
    }

    private BigDecimal parseNumber(String raw, String invalidMessage) {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException(invalidMessage);
        }
        String normalized = raw.trim().replace(',', '.');
        if (!normalized.matches("[+-]?\\d+(\\.\\d+)?")) {
            throw new ValidationException(invalidMessage);
        }
        return new BigDecimal(normalized);
    }
}
