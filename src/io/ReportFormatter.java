package io;

import model.Budget;
import model.Category;
import model.OperationType;
import model.Wallet;
import service.CategoryCalculation;
import service.CategorySum;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class ReportFormatter {
    public String formatReport(Wallet wallet) {
        if (wallet == null) {
            throw new IllegalArgumentException("Кошелёк не задан");
        }
        StringBuilder report = new StringBuilder();
        report.append("Общий доход: ").append(MoneyFormat.grouped(wallet.totalIncome())).append('\n');
        report.append("Доходы по категориям:\n");
        appendSums(report, wallet, OperationType.INCOME);
        report.append("Общие расходы: ").append(MoneyFormat.grouped(wallet.totalExpense())).append('\n');
        report.append("Расходы по категориям:\n");
        appendSums(report, wallet, OperationType.EXPENSE);
        report.append("Бюджет по категориям:\n");
        for (Budget budget : wallet.getBudgets()) {
            BigDecimal remaining = wallet.remainingBudget(budget.getCategory());
            report.append(budget.getCategory())
                    .append(": ")
                    .append(MoneyFormat.plain(budget.getLimit()))
                    .append(", Оставшийся бюджет: ")
                    .append(MoneyFormat.plain(remaining))
                    .append('\n');
        }
        return report.toString();
    }

    public String formatCalculation(OperationType type, CategoryCalculation calculation) {
        if (type == null) {
            throw new IllegalArgumentException("Тип операции не задан");
        }
        if (calculation == null) {
            throw new IllegalArgumentException("Результат подсчёта не задан");
        }
        StringBuilder report = new StringBuilder();
        report.append(type == OperationType.INCOME ? "Доходы по категориям:\n" : "Расходы по категориям:\n");
        for (CategorySum sum : calculation.getSums()) {
            report.append(sum.getCategory())
                    .append(": ")
                    .append(MoneyFormat.grouped(sum.getAmount()))
                    .append('\n');
        }
        for (String notice : calculation.getNotices()) {
            report.append(notice).append('\n');
        }
        report.append("Итого: ").append(MoneyFormat.grouped(calculation.getTotal())).append('\n');
        return report.toString();
    }

    public String formatTables(Wallet wallet) {
        if (wallet == null) {
            throw new IllegalArgumentException("Кошелёк не задан");
        }
        StringBuilder report = new StringBuilder();
        report.append("Таблица категорий:\n");
        List<String[]> categories = new ArrayList<>();
        categories.add(new String[]{"Категория", "Тип", "Сумма"});
        for (Category category : wallet.getCategories()) {
            categories.add(new String[]{
                    category.getName(),
                    category.getType() == OperationType.INCOME ? "доход" : "расход",
                    MoneyFormat.grouped(wallet.sumByCategory(category.getType(), category.getName()))
            });
        }
        report.append(table(categories));
        report.append("Таблица бюджетов:\n");
        List<String[]> budgets = new ArrayList<>();
        budgets.add(new String[]{"Категория", "Лимит", "Потрачено", "Остаток"});
        for (Budget budget : wallet.getBudgets()) {
            BigDecimal spent = wallet.sumByCategory(OperationType.EXPENSE, budget.getCategory());
            budgets.add(new String[]{
                    budget.getCategory(),
                    MoneyFormat.plain(budget.getLimit()),
                    MoneyFormat.grouped(spent),
                    MoneyFormat.plain(wallet.remainingBudget(budget.getCategory()))
            });
        }
        report.append(table(budgets));
        return report.toString();
    }

    private String table(List<String[]> rows) {
        int columns = rows.getFirst().length;
        int[] widths = new int[columns];
        for (String[] row : rows) {
            for (int column = 0; column < columns; column++) {
                widths[column] = Math.max(widths[column], row[column].length());
            }
        }
        StringBuilder result = new StringBuilder();
        for (int index = 0; index < rows.size(); index++) {
            String[] row = rows.get(index);
            for (int column = 0; column < columns; column++) {
                if (column > 0) {
                    result.append("  ");
                }
                result.append(pad(row[column], widths[column]));
            }
            result.append('\n');
            if (index == 0) {
                for (int column = 0; column < columns; column++) {
                    if (column > 0) {
                        result.append("  ");
                    }
                    result.repeat('-', widths[column]);
                }
                result.append('\n');
            }
        }
        return result.toString();
    }

    private String pad(String value, int width) {
        return value + " ".repeat(Math.max(0, width - value.length()));
    }

    private void appendSums(StringBuilder report, Wallet wallet, OperationType type) {
        for (Category category : wallet.getCategories()) {
            if (category.getType() != type) {
                continue;
            }
            report.append(category.getName())
                    .append(": ")
                    .append(MoneyFormat.grouped(wallet.sumByCategory(type, category.getName())))
                    .append('\n');
        }
    }
}
