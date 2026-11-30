package test;

import io.ReportFormatter;
import io.TextOutput;
import model.OperationType;
import model.Wallet;
import service.AuthService;
import service.CategoryCalculation;
import service.FinanceService;
import service.StatisticsService;
import storage.DataStore;

import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;

final class ReportTest {
    void run() throws Exception {
        Path root = Files.createTempDirectory("finance-report");
        AuthService auth = new AuthService(new DataStore(root));
        FinanceService finance = new FinanceService(auth);
        StatisticsService statistics = new StatisticsService(auth);
        auth.open();
        auth.register("anna", "secret");
        auth.login("anna", "secret");

        finance.addExpense("Еда", "300");
        finance.addExpense("Еда", "500");
        finance.addExpense("Развлечения", "3000");
        finance.addExpense("Коммунальные услуги", "3000");
        finance.addExpense("Такси", "1500");
        finance.addIncome("Зарплата", "20000");
        finance.addIncome("Зарплата", "40000");
        finance.addIncome("Бонус", "3000");
        finance.setBudget("Еда", "4000");
        finance.setBudget("Развлечения", "3000");
        finance.setBudget("Коммунальные услуги", "2500");

        String expected = """
                Общий доход: 63,000.0
                Доходы по категориям:
                Зарплата: 60,000.0
                Бонус: 3,000.0
                Общие расходы: 8,300.0
                Расходы по категориям:
                Еда: 800.0
                Развлечения: 3,000.0
                Коммунальные услуги: 3,000.0
                Такси: 1,500.0
                Бюджет по категориям:
                Еда: 4000.0, Оставшийся бюджет: 3200.0
                Развлечения: 3000.0, Оставшийся бюджет: 0.0
                Коммунальные услуги: 2500.0, Оставшийся бюджет: -500.0
                """;

        Wallet wallet = auth.requireUser().getWallet();
        ReportFormatter formatter = new ReportFormatter();
        String report = formatter.formatReport(wallet);
        assertEquals(expected, report);

        StringWriter terminal = new StringWriter();
        TextOutput output = new TextOutput();
        output.to(terminal, report);
        assertEquals(report, terminal.toString());

        Path file = root.resolve("report.txt");
        output.toFile(file, report);
        assertEquals(report, Files.readString(file));

        CategoryCalculation incomes = statistics.sumIncome("Зарплата", "Нет такой");
        String incomeReport = formatter.formatCalculation(OperationType.INCOME, incomes);
        assertEquals("""
                Доходы по категориям:
                Зарплата: 60,000.0
                Категория не найдена: Нет такой
                Итого: 60,000.0
                """, incomeReport);

        CategoryCalculation expenses = statistics.sumExpense("Еда", "Развлечения");
        String expenseReport = formatter.formatCalculation(OperationType.EXPENSE, expenses);
        assertEquals("""
                Расходы по категориям:
                Еда: 800.0
                Развлечения: 3,000.0
                Итого: 3,800.0
                """, expenseReport);
    }

    private static void assertEquals(String expected, String actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Ожидалось:\n" + expected + "\nФактически:\n" + actual);
        }
    }
}
