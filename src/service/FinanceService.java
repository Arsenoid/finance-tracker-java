package service;

import model.Budget;
import model.Category;
import model.Operation;
import model.OperationType;
import model.User;
import model.Wallet;
import validation.InputValidator;
import validation.ValidationException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class FinanceService {
    private final AuthService auth;
    private final InputValidator validator;
    private final NotificationService notifications;

    public FinanceService(AuthService auth) {
        this(auth, new InputValidator());
    }

    public FinanceService(AuthService auth, InputValidator validator) {
        if (auth == null) {
            throw new IllegalArgumentException("Авторизация не задана");
        }
        if (validator == null) {
            throw new IllegalArgumentException("Проверка ввода не задана");
        }
        this.auth = auth;
        this.validator = validator;
        this.notifications = new NotificationService();
    }

    public Category addCategory(String rawType, String rawName) {
        User user = auth.requireUser();
        OperationType type = parseType(rawType);
        String name = validator.categoryName(rawName);
        Category category = new Category(name, type);
        user.getWallet().addCategory(category);
        auth.markCurrentChanged();
        return category;
    }

    public OperationResult addIncome(String rawCategory, String rawAmount) {
        return addOperation(OperationType.INCOME, rawCategory, rawAmount);
    }

    public OperationResult addExpense(String rawCategory, String rawAmount) {
        return addOperation(OperationType.EXPENSE, rawCategory, rawAmount);
    }

    public BudgetResult setBudget(String rawCategory, String rawLimit) {
        User user = auth.requireUser();
        String name = validator.categoryName(rawCategory);
        BigDecimal limit = validator.budgetLimit(rawLimit);
        Wallet wallet = user.getWallet();
        wallet.setBudget(name, limit);
        auth.markCurrentChanged();
        Budget budget = wallet.findBudget(name).orElseThrow();
        return new BudgetResult(budget, notifications.afterExpense(wallet, name));
    }

    private OperationResult addOperation(OperationType type, String rawCategory, String rawAmount) {
        User user = auth.requireUser();
        String name = validator.categoryName(rawCategory);
        BigDecimal amount = validator.amount(rawAmount);
        Wallet wallet = user.getWallet();
        if (wallet.findCategory(name).isEmpty()) {
            wallet.addCategory(new Category(name, type));
        }
        Operation operation = new Operation(type, name, amount, LocalDateTime.now(), "");
        wallet.addOperation(operation);
        auth.markCurrentChanged();
        return new OperationResult(operation, notifications.afterExpense(wallet, name));
    }

    public Category renameCategory(String rawOldName, String rawNewName) {
        User user = auth.requireUser();
        String oldName = validator.categoryName(rawOldName);
        String newName = validator.categoryName(rawNewName);
        user.getWallet().renameCategory(oldName, newName);
        auth.markCurrentChanged();
        return user.getWallet().findCategory(newName).orElseThrow();
    }

    public int deleteCategory(String rawName) {
        User user = auth.requireUser();
        String name = validator.categoryName(rawName);
        int removed = user.getWallet().deleteCategory(name);
        auth.markCurrentChanged();
        return removed;
    }

    public void removeBudget(String rawName) {
        User user = auth.requireUser();
        String name = validator.categoryName(rawName);
        user.getWallet().removeBudget(name);
        auth.markCurrentChanged();
    }

    private OperationType parseType(String rawType) {
        if (rawType == null || rawType.isBlank()) {
            throw new ValidationException("Тип категории должен быть income или expense");
        }
        return switch (rawType.trim().toLowerCase()) {
            case "income" -> OperationType.INCOME;
            case "expense" -> OperationType.EXPENSE;
            default -> throw new ValidationException("Тип категории должен быть income или expense");
        };
    }
}
