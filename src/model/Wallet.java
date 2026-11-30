package model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class Wallet {
    private final List<Operation> operations = new ArrayList<>();
    private final Map<String, Category> categories = new LinkedHashMap<>();
    private final Map<String, Budget> budgets = new LinkedHashMap<>();

    public void addCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Категория не задана");
        }
        if (categories.containsKey(category.getName())) {
            throw new IllegalArgumentException("Категория уже существует: " + category.getName());
        }
        categories.put(category.getName(), category);
    }

    public Optional<Category> findCategory(String name) {
        if (name == null || name.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(categories.get(name.trim()));
    }

    public void addOperation(Operation operation) {
        if (operation == null) {
            throw new IllegalArgumentException("Операция не задана");
        }
        Category category = categories.get(operation.getCategory());
        if (category == null) {
            throw new IllegalArgumentException("Категория не найдена: " + operation.getCategory());
        }
        if (category.getType() != operation.getType()) {
            throw new IllegalArgumentException(typeMismatch(category, operation.getType()));
        }
        operations.add(operation);
    }

    public void renameCategory(String oldName, String newName) {
        Category category = requireCategory(oldName);
        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("Имя категории не может быть пустым");
        }
        String target = newName.trim();
        if (target.equals(category.getName())) {
            throw new IllegalArgumentException("Новое имя совпадает со старым");
        }
        if (categories.containsKey(target)) {
            throw new IllegalArgumentException("Категория уже существует: " + target);
        }
        String previous = category.getName();
        Category renamed = new Category(target, category.getType());

        Map<String, Category> updatedCategories = new LinkedHashMap<>();
        for (Category existing : categories.values()) {
            if (existing.getName().equals(previous)) {
                updatedCategories.put(target, renamed);
            } else {
                updatedCategories.put(existing.getName(), existing);
            }
        }
        categories.clear();
        categories.putAll(updatedCategories);

        Map<String, Budget> updatedBudgets = new LinkedHashMap<>();
        for (Budget budget : budgets.values()) {
            if (budget.getCategory().equals(previous)) {
                updatedBudgets.put(target, new Budget(target, budget.getLimit()));
            } else {
                updatedBudgets.put(budget.getCategory(), budget);
            }
        }
        budgets.clear();
        budgets.putAll(updatedBudgets);

        List<Operation> updatedOperations = new ArrayList<>();
        for (Operation operation : operations) {
            if (operation.getCategory().equals(previous)) {
                updatedOperations.add(new Operation(
                        operation.getType(),
                        target,
                        operation.getAmount(),
                        operation.getDate(),
                        operation.getComment()
                ));
            } else {
                updatedOperations.add(operation);
            }
        }
        operations.clear();
        operations.addAll(updatedOperations);
    }

    public int deleteCategory(String name) {
        Category category = requireCategory(name);
        int removed = 0;
        for (Operation operation : operations) {
            if (operation.getCategory().equals(category.getName())) {
                removed++;
            }
        }
        operations.removeIf(operation -> operation.getCategory().equals(category.getName()));
        budgets.remove(category.getName());
        categories.remove(category.getName());
        return removed;
    }

    public void removeBudget(String categoryName) {
        Category category = requireCategory(categoryName);
        if (budgets.remove(category.getName()) == null) {
            throw new IllegalArgumentException("Бюджет для категории не задан: " + category.getName());
        }
    }

    public void setBudget(String categoryName, BigDecimal limit) {
        Category category = requireCategory(categoryName);
        if (category.getType() != OperationType.EXPENSE) {
            throw new IllegalArgumentException("Бюджет можно задать только для категории расходов");
        }
        budgets.put(category.getName(), new Budget(category.getName(), limit));
    }

    public Optional<Budget> findBudget(String categoryName) {
        if (categoryName == null || categoryName.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(budgets.get(categoryName.trim()));
    }

    public BigDecimal totalIncome() {
        return total(OperationType.INCOME);
    }

    public BigDecimal totalExpense() {
        return total(OperationType.EXPENSE);
    }

    public BigDecimal sumByCategory(OperationType type, String categoryName) {
        if (type == null) {
            throw new IllegalArgumentException("Тип операции не задан");
        }
        Category category = requireCategory(categoryName);
        if (category.getType() != type) {
            throw new IllegalArgumentException(typeMismatch(category, type));
        }
        BigDecimal sum = BigDecimal.ZERO;
        for (Operation operation : operations) {
            if (operation.getType() == type && operation.getCategory().equals(category.getName())) {
                sum = sum.add(operation.getAmount());
            }
        }
        return sum;
    }

    public BigDecimal remainingBudget(String categoryName) {
        Category category = requireCategory(categoryName);
        Budget budget = budgets.get(category.getName());
        if (budget == null) {
            throw new IllegalArgumentException("Бюджет для категории не задан: " + category.getName());
        }
        return budget.getLimit().subtract(sumByCategory(OperationType.EXPENSE, category.getName()));
    }

    public List<Operation> getOperations() {
        return List.copyOf(operations);
    }

    public List<Category> getCategories() {
        return List.copyOf(categories.values());
    }

    public List<Budget> getBudgets() {
        return List.copyOf(budgets.values());
    }

    public void restore(Wallet snapshot) {
        if (snapshot == null) {
            throw new IllegalArgumentException("Кошелёк не задан");
        }
        if (snapshot == this) {
            return;
        }
        List<Category> snapshotCategories = snapshot.getCategories();
        List<Budget> snapshotBudgets = snapshot.getBudgets();
        List<Operation> snapshotOperations = snapshot.getOperations();
        operations.clear();
        categories.clear();
        budgets.clear();
        for (Category category : snapshotCategories) {
            addCategory(category);
        }
        for (Budget budget : snapshotBudgets) {
            setBudget(budget.getCategory(), budget.getLimit());
        }
        for (Operation operation : snapshotOperations) {
            addOperation(operation);
        }
    }

    private BigDecimal total(OperationType type) {
        BigDecimal sum = BigDecimal.ZERO;
        for (Operation operation : operations) {
            if (operation.getType() == type) {
                sum = sum.add(operation.getAmount());
            }
        }
        return sum;
    }

    private Category requireCategory(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя категории не может быть пустым");
        }
        Category category = categories.get(name.trim());
        if (category == null) {
            throw new IllegalArgumentException("Категория не найдена: " + name.trim());
        }
        return category;
    }

    private static String typeMismatch(Category category, OperationType expected) {
        String expectedTitle = expected == OperationType.INCOME ? "доходам" : "расходам";
        return "Категория «" + category.getName() + "» не относится к " + expectedTitle;
    }
}
