package service;

import java.math.BigDecimal;

public final class CategorySum {
    private final String category;
    private final BigDecimal amount;

    public CategorySum(String category, BigDecimal amount) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Имя категории не может быть пустым");
        }
        if (amount == null) {
            throw new IllegalArgumentException("Сумма не задана");
        }
        this.category = category;
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
