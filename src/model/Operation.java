package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public final class Operation {
    private final OperationType type;
    private final String category;
    private final BigDecimal amount;
    private final LocalDateTime date;
    private final String comment;

    public Operation(OperationType type, String category, BigDecimal amount, LocalDateTime date, String comment) {
        if (type == null) {
            throw new IllegalArgumentException("Тип операции не задан");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Имя категории не может быть пустым");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма должна быть больше нуля");
        }
        if (date == null) {
            throw new IllegalArgumentException("Дата операции не задана");
        }
        this.type = type;
        this.category = category.trim();
        this.amount = amount;
        this.date = date;
        this.comment = comment == null ? "" : comment.trim();
    }

    public OperationType getType() {
        return type;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public String getComment() {
        return comment;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Operation operation)) {
            return false;
        }
        return type == operation.type
                && category.equals(operation.category)
                && amount.compareTo(operation.amount) == 0
                && date.equals(operation.date)
                && comment.equals(operation.comment);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, category, amount.stripTrailingZeros(), date, comment);
    }

    @Override
    public String toString() {
        return type + " " + category + " " + amount;
    }
}
