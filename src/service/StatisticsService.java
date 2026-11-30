package service;

import model.Budget;
import model.Category;
import model.OperationType;
import model.Wallet;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class StatisticsService {
    private final AuthService auth;

    public StatisticsService(AuthService auth) {
        if (auth == null) {
            throw new IllegalArgumentException("Авторизация не задана");
        }
        this.auth = auth;
    }

    public BigDecimal totalIncome() {
        return wallet().totalIncome();
    }

    public BigDecimal totalExpense() {
        return wallet().totalExpense();
    }

    public CategoryCalculation sumIncome(String... categories) {
        return sumByCategories(OperationType.INCOME, categories);
    }

    public CategoryCalculation sumExpense(String... categories) {
        return sumByCategories(OperationType.EXPENSE, categories);
    }

    public BudgetBalance remainingBudget(String rawCategory) {
        Wallet wallet = wallet();
        if (rawCategory == null || rawCategory.isBlank()) {
            throw new IllegalArgumentException("Имя категории не может быть пустым");
        }
        Category category = wallet.findCategory(rawCategory)
                .orElseThrow(() -> new IllegalArgumentException("Категория не найдена: " + rawCategory.trim()));
        Budget budget = wallet.findBudget(category.getName())
                .orElseThrow(() -> new IllegalArgumentException("Бюджет для категории не задан: " + category.getName()));
        return new BudgetBalance(category.getName(), budget.getLimit(), wallet.remainingBudget(category.getName()));
    }

    public List<BudgetBalance> budgetBalances() {
        Wallet wallet = wallet();
        List<BudgetBalance> balances = new ArrayList<>();
        for (Budget budget : wallet.getBudgets()) {
            balances.add(new BudgetBalance(
                    budget.getCategory(),
                    budget.getLimit(),
                    wallet.remainingBudget(budget.getCategory())
            ));
        }
        return List.copyOf(balances);
    }

    private CategoryCalculation sumByCategories(OperationType type, String... categories) {
        wallet();
        if (categories == null || categories.length == 0) {
            return CategoryCalculation.empty("Категории не указаны");
        }
        List<CategorySum> sums = new ArrayList<>();
        List<String> notices = new ArrayList<>();
        Set<String> counted = new LinkedHashSet<>();
        for (String rawCategory : categories) {
            addCategorySum(type, rawCategory, sums, notices, counted);
        }
        return new CategoryCalculation(sums, notices);
    }

    private void addCategorySum(
            OperationType type,
            String rawCategory,
            List<CategorySum> sums,
            List<String> notices,
            Set<String> counted
    ) {
        if (rawCategory == null || rawCategory.isBlank()) {
            notices.add("Имя категории не может быть пустым");
            return;
        }
        Wallet wallet = wallet();
        Category category = wallet.findCategory(rawCategory).orElse(null);
        if (category == null) {
            notices.add("Категория не найдена: " + rawCategory.trim());
            return;
        }
        if (category.getType() != type) {
            notices.add(typeMismatch(category, type));
            return;
        }
        if (!counted.add(category.getName())) {
            return;
        }
        sums.add(new CategorySum(category.getName(), wallet.sumByCategory(type, category.getName())));
    }

    private Wallet wallet() {
        return auth.requireUser().getWallet();
    }

    private static String typeMismatch(Category category, OperationType expected) {
        String expectedTitle = expected == OperationType.INCOME ? "доходам" : "расходам";
        return "Категория «" + category.getName() + "» не относится к " + expectedTitle;
    }
}
