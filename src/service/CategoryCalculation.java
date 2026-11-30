package service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class CategoryCalculation {
    private final List<CategorySum> sums;
    private final List<String> notices;

    public CategoryCalculation(List<CategorySum> sums, List<String> notices) {
        if (sums == null || notices == null) {
            throw new IllegalArgumentException("Результат подсчёта не задан");
        }
        this.sums = List.copyOf(sums);
        this.notices = List.copyOf(notices);
    }

    public List<CategorySum> getSums() {
        return sums;
    }

    public List<String> getNotices() {
        return notices;
    }

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (CategorySum sum : sums) {
            total = total.add(sum.getAmount());
        }
        return total;
    }

    public static CategoryCalculation empty(String notice) {
        List<String> notices = new ArrayList<>();
        if (notice != null && !notice.isBlank()) {
            notices.add(notice);
        }
        return new CategoryCalculation(List.of(), notices);
    }
}
