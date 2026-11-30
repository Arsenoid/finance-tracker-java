package test;

import model.Operation;
import model.OperationType;
import service.AuthException;
import service.AuthService;
import service.FinanceService;
import service.OperationResult;
import service.TransferService;
import storage.DataStore;
import validation.ValidationException;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

final class TransferTest {
    void run() throws Exception {
        Path root = Files.createTempDirectory("finance-transfer");
        DataStore store = new DataStore(root);
        AuthService auth = new AuthService(store);
        FinanceService finance = new FinanceService(auth);
        TransferService transfers = new TransferService(auth, store);
        auth.open();

        expectAuth(() -> transfers.transfer("boris", "100"));

        auth.register("anna", "secret");
        auth.register("boris", "pass");
        auth.login("anna", "secret");
        finance.addIncome("Зарплата", "1000");
        finance.addCategory("expense", "Перевод");
        finance.setBudget("Перевод", "100");

        expect(IllegalArgumentException.class, () -> transfers.transfer("anna", "10"), "Нельзя перевести самому себе");
        expect(IllegalArgumentException.class, () -> transfers.transfer("unknown", "10"), "Пользователь не найден: unknown");
        expect(ValidationException.class, () -> transfers.transfer("boris", "0"), "Сумма должна быть больше нуля");
        if (auth.requireUser().getWallet().getOperations().size() != 1) {
            throw new AssertionError("отклонённый перевод изменил кошелёк");
        }

        OperationResult result = transfers.transfer("boris", "150");
        if (!result.getNotices().equals(List.of(
                "Превышен лимит бюджета по категории «Перевод»: лимит 100, превышение 50"))) {
            throw new AssertionError(result.getNotices());
        }
        Operation expense = result.getOperation();
        if (expense.getType() != OperationType.EXPENSE
                || !expense.getCategory().equals("Перевод")
                || expense.getAmount().compareTo(new BigDecimal("150")) != 0
                || !expense.getComment().equals("получатель boris")) {
            throw new AssertionError(expense);
        }

        Operation income = store.findByLogin("boris").orElseThrow().getWallet().getOperations().get(0);
        if (income.getType() != OperationType.INCOME
                || !income.getCategory().equals("Перевод")
                || income.getAmount().compareTo(new BigDecimal("150")) != 0
                || !income.getComment().equals("отправитель anna")) {
            throw new AssertionError(income);
        }

        auth.logout();
        AuthService again = new AuthService(new DataStore(root));
        again.open();
        again.login("boris", "pass");
        Operation loadedIncome = again.requireUser().getWallet().getOperations().get(0);
        if (!loadedIncome.getComment().equals("отправитель anna")
                || loadedIncome.getAmount().compareTo(new BigDecimal("150")) != 0) {
            throw new AssertionError(loadedIncome);
        }
        again.logout();
        again.login("anna", "secret");
        if (again.requireUser().getWallet().sumByCategory(OperationType.EXPENSE, "Перевод").compareTo(new BigDecimal("150")) != 0) {
            throw new AssertionError("расход отправителя не сохранился");
        }

        DataStore balanceStore = new DataStore(root.resolve("balance"));
        AuthService balanceAuth = new AuthService(balanceStore);
        TransferService balanceTransfers = new TransferService(balanceAuth, balanceStore);
        balanceAuth.open();
        balanceAuth.register("anna", "secret");
        balanceAuth.register("boris", "pass");
        balanceAuth.login("anna", "secret");
        new FinanceService(balanceAuth).addIncome("Зарплата", "100");
        OperationResult overBalance = balanceTransfers.transfer("boris", "150");
        if (!overBalance.getNotices().equals(List.of(
                "Расходы превысили доходы: расходы 150, доходы 100"))) {
            throw new AssertionError(overBalance.getNotices());
        }
        if (balanceAuth.requireUser().getWallet().sumByCategory(OperationType.EXPENSE, "Перевод").compareTo(new BigDecimal("150")) != 0) {
            throw new AssertionError("операция отменена оповещением");
        }
    }

    private static void expectAuth(Runnable action) {
        try {
            action.run();
        } catch (AuthException exception) {
            if ("Никто не авторизован".equals(exception.getMessage())) {
                return;
            }
            throw new AssertionError(exception.getMessage());
        }
        throw new AssertionError("ожидалась ошибка авторизации");
    }

    private static void expect(Class<? extends RuntimeException> type, Runnable action, String message) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            if (type.isInstance(exception) && message.equals(exception.getMessage())) {
                return;
            }
            throw new AssertionError(exception);
        }
        throw new AssertionError("ожидалось: " + message);
    }
}
