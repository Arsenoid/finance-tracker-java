package io;

import model.Category;
import model.OperationType;
import model.User;
import service.AuthException;
import service.AuthService;
import service.BudgetResult;
import service.CategoryCalculation;
import service.FinanceService;
import service.OperationResult;
import service.StatisticsService;
import service.TransferService;
import storage.DataStore;
import storage.StorageException;
import validation.ValidationException;

import java.io.BufferedReader;
import java.io.Flushable;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;

public final class CommandLoop {
    private static final String HELP = """
            help
            register <логин> <пароль>
            login <логин> <пароль>
            logout
            add-category <income|expense> <имя категории>
            add-income <категория> <сумма>
            add-expense <категория> <сумма>
            set-budget <категория> <лимит>
            report
            report-file <путь>
            sum-income <категория> [категория...]
            sum-expense <категория> [категория...]
            transfer <логин получателя> <сумма>
            exit
            Имена категорий из нескольких слов задаются в кавычках, например "Коммунальные услуги".
            """;

    private final AuthService auth;
    private final FinanceService finance;
    private final StatisticsService statistics;
    private final TransferService transfers;
    private final DataStore store;
    private final ReportFormatter formatter;
    private final CommandParser parser;
    private Appendable output;

    public CommandLoop(
            AuthService auth,
            FinanceService finance,
            StatisticsService statistics,
            TransferService transfers,
            DataStore store,
            ReportFormatter formatter
    ) {
        if (auth == null || finance == null || statistics == null || transfers == null || store == null || formatter == null) {
            throw new IllegalArgumentException("Командный цикл не настроен");
        }
        this.auth = auth;
        this.finance = finance;
        this.statistics = statistics;
        this.transfers = transfers;
        this.store = store;
        this.formatter = formatter;
        this.parser = new CommandParser();
    }

    public void run(BufferedReader input, Appendable output) {
        if (input == null) {
            throw new IllegalArgumentException("Ввод не задан");
        }
        if (output == null) {
            throw new IllegalArgumentException("Вывод не задан");
        }
        this.output = output;
        auth.open();
        writeln("Учёт личных финансов. Введите help для списка команд.");
        while (true) {
            write("> ");
            String line = readLine(input);
            if (line == null) {
                save();
                return;
            }
            try {
                if (!execute(line)) {
                    return;
                }
            } catch (ValidationException | AuthException | IllegalArgumentException | StorageException | UncheckedIOException exception) {
                writeln(exception.getMessage());
            }
        }
    }

    private boolean execute(String line) {
        List<String> tokens = parser.parse(line);
        if (tokens.isEmpty()) {
            return true;
        }
        String command = tokens.getFirst();
        List<String> args = tokens.subList(1, tokens.size());
        switch (command) {
            case "help" -> {
                requireExact(args, 0, "help");
                write(HELP);
            }
            case "register" -> register(args);
            case "login" -> login(args);
            case "logout" -> {
                requireExact(args, 0, "logout");
                auth.logout();
                writeln("Выполнен выход");
            }
            case "add-category" -> addCategory(args);
            case "add-income" -> addOperation(args, true);
            case "add-expense" -> addOperation(args, false);
            case "set-budget" -> setBudget(args);
            case "report" -> report(args);
            case "report-file" -> reportFile(args);
            case "sum-income" -> sum(args, OperationType.INCOME);
            case "sum-expense" -> sum(args, OperationType.EXPENSE);
            case "transfer" -> transfer(args);
            case "exit" -> {
                requireExact(args, 0, "exit");
                return !save();
            }
            default -> throw new ValidationException("Неизвестная команда: " + command + ". Введите help.");
        }
        return true;
    }

    private void register(List<String> args) {
        requireExact(args, 2, "register <логин> <пароль>");
        User user = auth.register(args.get(0), args.get(1));
        writeln("Пользователь зарегистрирован: " + user.getLogin());
    }

    private void login(List<String> args) {
        requireExact(args, 2, "login <логин> <пароль>");
        User user = auth.login(args.get(0), args.get(1));
        writeln("Выполнен вход: " + user.getLogin());
    }

    private void addCategory(List<String> args) {
        requireExact(args, 2, "add-category <income|expense> <имя категории>");
        Category category = finance.addCategory(args.get(0), args.get(1));
        writeln("Категория создана: " + category.getName());
    }

    private void addOperation(List<String> args, boolean income) {
        String usage = income ? "add-income <категория> <сумма>" : "add-expense <категория> <сумма>";
        requireExact(args, 2, usage);
        OperationResult result = income
                ? finance.addIncome(args.get(0), args.get(1))
                : finance.addExpense(args.get(0), args.get(1));
        writeln("Операция записана: " + result.getOperation().getCategory()
                + " " + result.getOperation().getAmount().toPlainString());
        printNotices(result);
    }

    private void setBudget(List<String> args) {
        requireExact(args, 2, "set-budget <категория> <лимит>");
        BudgetResult result = finance.setBudget(args.get(0), args.get(1));
        writeln("Бюджет установлен: " + result.getBudget().getCategory()
                + " " + result.getBudget().getLimit().toPlainString());
        for (String notice : result.getNotices()) {
            writeln(notice);
        }
    }

    private void report(List<String> args) {
        requireExact(args, 0, "report");
        write(formatter.formatReport(auth.requireUser().getWallet()));
    }

    private void reportFile(List<String> args) {
        requireExact(args, 1, "report-file <путь>");
        String text = formatter.formatReport(auth.requireUser().getWallet());
        Path path = Path.of(args.getFirst());
        new TextOutput().toFile(path, text);
        writeln("Отчёт записан в " + path);
    }

    private void sum(List<String> args, OperationType type) {
        String usage = type == OperationType.INCOME
                ? "sum-income <категория> [категория...]"
                : "sum-expense <категория> [категория...]";
        if (args.isEmpty()) {
            throw new ValidationException("Неверное число аргументов. Использование: " + usage);
        }
        CategoryCalculation calculation = type == OperationType.INCOME
                ? statistics.sumIncome(args.toArray(String[]::new))
                : statistics.sumExpense(args.toArray(String[]::new));
        write(formatter.formatCalculation(type, calculation));
    }

    private void transfer(List<String> args) {
        requireExact(args, 2, "transfer <логин получателя> <сумма>");
        OperationResult result = transfers.transfer(args.get(0), args.get(1));
        writeln("Перевод выполнен: " + result.getOperation().getComment()
                + ", сумма " + result.getOperation().getAmount().toPlainString());
        printNotices(result);
    }

    private void printNotices(OperationResult result) {
        for (String notice : result.getNotices()) {
            writeln(notice);
        }
    }

    private boolean save() {
        try {
            store.save();
            writeln("Данные сохранены");
            return true;
        } catch (RuntimeException exception) {
            writeln(exception.getMessage());
            return false;
        }
    }

    private void requireExact(List<String> args, int count, String usage) {
        if (args.size() != count) {
            throw new ValidationException("Неверное число аргументов. Использование: " + usage);
        }
    }

    private String readLine(BufferedReader input) {
        try {
            return input.readLine();
        } catch (IOException exception) {
            throw new UncheckedIOException("Не удалось прочитать команду", exception);
        }
    }

    private void writeln(String text) {
        write(text + System.lineSeparator());
    }

    private void write(String text) {
        try {
            output.append(text);
            if (output instanceof Flushable flushable) {
                flushable.flush();
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("Не удалось вывести сообщение", exception);
        }
    }
}
