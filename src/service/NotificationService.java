package service;

import model.Budget;
import model.OperationType;
import model.Wallet;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
        BigDecimal limit = budget.getLimit();
        if (spent.compareTo(limit) > 0) {
            BigDecimal excess = spent.subtract(limit);
            notices.add("Превышен лимит бюджета по категории «" + budget.getCategory()
                    + "»: лимит " + money(limit)
                    + ", превышение " + money(excess));
            return;
        }
        if (limit.signum() > 0 && spent.compareTo(limit.multiply(new BigDecimal("0.8"))) >= 0) {
            BigDecimal percent = spent.multiply(BigDecimal.valueOf(100)).divide(limit, 0, RoundingMode.DOWN);
            notices.add("По категории «" + budget.getCategory()
                    + "» использовано " + percent.toPlainString()
                    + "% лимита: потрачено " + money(spent)
                    + " из " + money(limit));
        }
    }

    private void addBalanceNotice(Wallet wallet, List<String> notices) {
        BigDecimal expense = wallet.totalExpense();
        BigDecimal income = wallet.totalIncome();
        if (expense.compareTo(income) > 0) {
            notices.add("Расходы превысили доходы: расходы " + money(expense)
                    + ", доходы " + money(income));
            return;
        }
        if (income.signum() > 0 && expense.compareTo(income) == 0) {
            notices.add("Баланс равен нулю: доходы " + money(income)
                    + ", расходы " + money(expense));
        }
    }

    private static String money(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
