package io;

import model.Budget;
import model.Category;
import model.OperationType;
import model.Wallet;
import service.CategoryCalculation;
import service.CategorySum;

import java.math.BigDecimal;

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
