package test;

import io.CommandLoop;
import io.CommandParser;
import io.ReportFormatter;
import service.AuthService;
import service.FinanceService;
import service.StatisticsService;
import service.TransferService;
import storage.DataStore;
import validation.ValidationException;

import java.io.BufferedReader;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

final class CommandLoopTest {
    void run() throws Exception {
        CommandParser parser = new CommandParser();
        if (!parser.parse("add-expense \"Коммунальные услуги\" 3000")
                .equals(List.of("add-expense", "Коммунальные услуги", "3000"))) {
            throw new AssertionError("кавычки не разобраны");
        }
        expectQuote(() -> parser.parse("add-expense \"Еда 10"));

        Path root = Files.createTempDirectory("finance-commands");
        String reportFile = root.resolve("report.txt").toString();
        String first = run(root, """
                register anna secret
                login anna secret
                foo
                add-income
                add-category expense "Коммунальные услуги"
                set-budget "Коммунальные услуги" 2500
                add-expense "Коммунальные услуги" 3000
                register boris pass
                transfer boris 10
                report
                report-file "%s"
                help
                exit
                """.formatted(reportFile));
        if (!first.contains("Неизвестная команда: foo. Введите help.")) {
            throw new AssertionError(first);
        }
        if (!first.contains("Неверное число аргументов. Использование: add-income <категория> <сумма>")) {
            throw new AssertionError(first);
        }
        if (!first.contains("Превышен лимит бюджета по категории «Коммунальные услуги»: лимит 2500, превышение 500")) {
            throw new AssertionError(first);
        }
        if (!first.contains("Перевод выполнен: получатель boris, сумма 10")) {
            throw new AssertionError(first);
        }
        if (!first.contains("Общие расходы: 3,010.0")) {
            throw new AssertionError(first);
        }
        if (!first.contains("transfer <логин получателя> <сумма>")) {
            throw new AssertionError(first);
        }
        if (!first.contains("Данные сохранены")) {
            throw new AssertionError(first);
        }
        String savedReport = Files.readString(root.resolve("report.txt"));
        if (!savedReport.contains("Коммунальные услуги: 3,000.0")
                || !savedReport.contains("Оставшийся бюджет: -500.0")) {
            throw new AssertionError(savedReport);
        }

        String second = run(root, """
                login anna secret
                report
                sum-expense "Коммунальные услуги" "Нет такой"
                exit
                """);
        if (!second.contains("Выполнен вход: anna")) {
            throw new AssertionError(second);
        }
        if (!second.contains("Коммунальные услуги: 3,000.0")) {
            throw new AssertionError(second);
        }
        if (!second.contains("Коммунальные услуги: 2500.0, Оставшийся бюджет: -500.0")) {
            throw new AssertionError(second);
        }
        if (!second.contains("Категория не найдена: Нет такой")) {
            throw new AssertionError(second);
        }
        if (!second.contains("Итого: 3,000.0")) {
            throw new AssertionError(second);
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

    private static void expectQuote(Runnable action) {
        try {
            action.run();
        } catch (ValidationException exception) {
            if ("Незакрытая кавычка".equals(exception.getMessage())) {
                return;
            }
            throw new AssertionError(exception.getMessage());
        }
        throw new AssertionError("ожидалась незакрытая кавычка");
    }
}
