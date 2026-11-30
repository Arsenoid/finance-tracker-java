package test;

import io.CommandLoop;
import io.ReportFormatter;
import service.AuthService;
import service.FinanceService;
import service.StatisticsService;
import service.TransferService;
import storage.DataStore;

import java.io.BufferedReader;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;

final class AssignmentTest {
    void run() throws Exception {
        Path root = Files.createTempDirectory("finance-assignment");
        String first = run(root, """
                register anna secret
                login anna secret
                add-expense Еда 300
                add-expense Еда 500
                add-expense Развлечения 3000
                add-expense "Коммунальные услуги" 3000
                add-expense Такси 1500
                add-income Зарплата 20000
                add-income Зарплата 40000
                add-income Бонус 3000
                set-budget Еда 4000
                set-budget Развлечения 3000
                set-budget "Коммунальные услуги" 2500
                report
                sum-income Зарплата Бонус
                exit
                """);
        require(first, "Превышен лимит бюджета по категории «Коммунальные услуги»: лимит 2500, превышение 500");
        require(first, "Операция записана: Коммунальные услуги 3000");
        assertReport(first);
        require(first, "Итого: 63,000.0");

        String second = run(root, """
                login anna secret
                report
                exit
                """);
        require(second, "Выполнен вход: anna");
        assertReport(second);
    }

    private static void assertReport(String output) {
        require(output, "Общий доход: 63,000.0");
        require(output, "Зарплата: 60,000.0");
        require(output, "Бонус: 3,000.0");
        require(output, "Общие расходы: 8,300.0");
        require(output, "Еда: 800.0");
        require(output, "Развлечения: 3,000.0");
        require(output, "Коммунальные услуги: 3,000.0");
        require(output, "Такси: 1,500.0");
        require(output, "Коммунальные услуги: 2500.0, Оставшийся бюджет: -500.0");
        require(output, "Еда: 4000.0, Оставшийся бюджет: 3200.0");
        require(output, "Развлечения: 3000.0, Оставшийся бюджет: 0.0");
    }

    private static void require(String output, String fragment) {
        if (!output.contains(fragment)) {
            throw new AssertionError("Нет фрагмента: " + fragment + "\n" + output);
        }
    }

    private static String run(Path root, String commands) {
        DataStore store = new DataStore(root);
        AuthService auth = new AuthService(store);
        CommandLoop loop = new CommandLoop(
                auth,
                new FinanceService(auth),
                new StatisticsService(auth),
                new TransferService(auth, store),
                store,
                new ReportFormatter()
        );
        StringWriter output = new StringWriter();
        loop.run(new BufferedReader(new StringReader(commands)), output);
        return output.toString();
    }
}
