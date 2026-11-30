package model;

import java.math.BigDecimal;
import java.util.Objects;

public final class Budget {
    private final String category;
    private final BigDecimal limit;

    public Budget(String category, BigDecimal limit) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Имя категории не может быть пустым");
        }
        if (limit == null || limit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Лимит бюджета не может быть отрицательным");
        }
        this.category = category.trim();
        this.limit = limit;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getLimit() {
        return limit;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Budget budget)) {
            return false;
        }
        return category.equals(budget.category) && limit.compareTo(budget.limit) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(category, limit.stripTrailingZeros());
    }

    @Override
    public String toString() {
        return category + ": " + limit;
    }
}
