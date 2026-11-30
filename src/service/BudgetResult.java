package service;

import model.Budget;

import java.util.List;

public final class BudgetResult {
    private final Budget budget;
    private final List<String> notices;

    public BudgetResult(Budget budget, List<String> notices) {
        if (budget == null) {
            throw new IllegalArgumentException("Бюджет не задан");
        }
        if (notices == null) {
            throw new IllegalArgumentException("Оповещения не заданы");
        }
        this.budget = budget;
        this.notices = List.copyOf(notices);
    }

    public Budget getBudget() {
        return budget;
    }

    public List<String> getNotices() {
        return notices;
    }
}
