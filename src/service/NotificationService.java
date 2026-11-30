package service;

import model.Budget;
import model.OperationType;
import model.Wallet;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class NotificationService {
    public List<String> afterExpense(Wallet wallet, String category) {
        if (wallet == null) {
            throw new IllegalArgumentException("Кошелёк не задан");
        }
        List<String> notices = new ArrayList<>();
        addBudgetNotice(wallet, category, notices);
        addBalanceNotice(wallet, notices);
        return List.copyOf(notices);
    }

    private void addBudgetNotice(Wallet wallet, String category, List<String> notices) {
        if (category == null || category.isBlank()) {
            return;
        }
        Budget budget = wallet.findBudget(category).orElse(null);
        if (budget == null) {
            return;
        }
        BigDecimal spent = wallet.sumByCategory(OperationType.EXPENSE, budget.getCategory());
        if (spent.compareTo(budget.getLimit()) > 0) {
            BigDecimal excess = spent.subtract(budget.getLimit());
            notices.add("Превышен лимит бюджета по категории «" + budget.getCategory()
                    + "»: лимит " + money(budget.getLimit())
                    + ", превышение " + money(excess));
        }
    }

    private void addBalanceNotice(Wallet wallet, List<String> notices) {
        BigDecimal expense = wallet.totalExpense();
        BigDecimal income = wallet.totalIncome();
        if (expense.compareTo(income) > 0) {
            notices.add("Расходы превысили доходы: расходы " + money(expense)
                    + ", доходы " + money(income));
        }
    }

    private static String money(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
