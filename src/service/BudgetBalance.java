package service;

import java.math.BigDecimal;

public final class BudgetBalance {
    private final String category;
    private final BigDecimal limit;
    private final BigDecimal remaining;

    public BudgetBalance(String category, BigDecimal limit, BigDecimal remaining) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Имя категории не может быть пустым");
        }
        if (limit == null || remaining == null) {
            throw new IllegalArgumentException("Бюджет не задан");
        }
        this.category = category;
        this.limit = limit;
        this.remaining = remaining;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getLimit() {
        return limit;
    }

    public BigDecimal getRemaining() {
        return remaining;
    }
}
