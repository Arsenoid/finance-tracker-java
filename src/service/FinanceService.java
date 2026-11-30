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
import java.util.List;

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
        if (!wallet.hasCategory(name)) {
            wallet.addCategory(new Category(name, type));
        }
        Operation operation = new Operation(type, name, amount, LocalDateTime.now(), "");
        wallet.addOperation(operation);
        auth.markCurrentChanged();
        List<String> notices = type == OperationType.EXPENSE
                ? notifications.afterExpense(wallet, name)
                : List.of();
        return new OperationResult(operation, notices);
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
