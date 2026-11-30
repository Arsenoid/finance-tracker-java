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

final class ExtrasTest {
    void run() throws Exception {
        Path root = Files.createTempDirectory("finance-extras");
        String output = run(root, """
                help
                register anna secret
                login anna secret
                add-income Зарплата 1000
                add-category expense Еда
                set-budget Еда 1000
                add-expense Еда 800
                add-expense Еда 200
                rename-category Еда Продукты
                report
                remove-budget Продукты
                delete-category Продукты
                rename-category Зарплата Зарплата
                delete-category Нет
                exit
                """);
        require(output, "Примеры:");
        require(output, "add-expense \"Коммунальные услуги\" 300");
        require(output, "По категории «Еда» использовано 80% лимита: потрачено 800 из 1000");
        require(output, "Баланс равен нулю: доходы 1000, расходы 1000");
        require(output, "Категория переименована: Продукты");
        require(output, "Таблица категорий:");
        require(output, "Таблица бюджетов:");
        require(output, "Продукты");
        require(output, "Бюджет удалён: Продукты");
        require(output, "Категория удалена. Удалено операций: 2");
        require(output, "Новое имя совпадает со старым");
        require(output, "Категория не найдена: Нет");
        if (output.contains("Расходы превысили доходы")) {
            throw new AssertionError("нулевой баланс принят за перерасход\n" + output);
        }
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
