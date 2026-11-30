package service;

import model.Category;
import model.Operation;
import model.OperationType;
import model.User;
import model.Wallet;
import storage.DataStore;
import validation.InputValidator;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class TransferService {
    static final String CATEGORY = "Перевод";

    private final AuthService auth;
    private final DataStore store;
    private final InputValidator validator;
    private final NotificationService notifications;

    public TransferService(AuthService auth, DataStore store) {
        this(auth, store, new InputValidator(), new NotificationService());
    }

    public TransferService(AuthService auth, DataStore store, InputValidator validator, NotificationService notifications) {
        if (auth == null) {
            throw new IllegalArgumentException("Авторизация не задана");
        }
        if (store == null) {
            throw new IllegalArgumentException("Хранилище не задано");
        }
        if (validator == null) {
            throw new IllegalArgumentException("Проверка ввода не задана");
        }
        if (notifications == null) {
            throw new IllegalArgumentException("Оповещения не заданы");
        }
        this.auth = auth;
        this.store = store;
        this.validator = validator;
        this.notifications = notifications;
    }

    public OperationResult transfer(String rawRecipient, String rawAmount) {
        User sender = auth.requireUser();
        String recipientLogin = validator.login(rawRecipient);
        BigDecimal amount = validator.amount(rawAmount);
        if (sender.getLogin().equals(recipientLogin)) {
            throw new IllegalArgumentException("Нельзя перевести самому себе");
        }
        User recipient = store.findByLogin(recipientLogin)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден: " + recipientLogin));
        assertCompatible(sender.getWallet(), OperationType.EXPENSE);
        assertCompatible(recipient.getWallet(), OperationType.INCOME);

        LocalDateTime moment = LocalDateTime.now();
        Operation expense = record(sender.getWallet(), OperationType.EXPENSE, amount, moment,
                "получатель " + recipient.getLogin());
        record(recipient.getWallet(), OperationType.INCOME, amount, moment,
                "отправитель " + sender.getLogin());
        store.markChanged(sender.getLogin());
        store.markChanged(recipient.getLogin());
        return new OperationResult(expense, notifications.afterExpense(sender.getWallet(), CATEGORY));
    }

    private void assertCompatible(Wallet wallet, OperationType type) {
        wallet.findCategory(CATEGORY).ifPresent(category -> {
            if (category.getType() != type) {
                throw new IllegalArgumentException(typeMismatch(type));
            }
        });
    }

    private Operation record(Wallet wallet, OperationType type, BigDecimal amount, LocalDateTime moment, String comment) {
        if (wallet.findCategory(CATEGORY).isEmpty()) {
            wallet.addCategory(new Category(CATEGORY, type));
        }
        Operation operation = new Operation(type, CATEGORY, amount, moment, comment);
        wallet.addOperation(operation);
        return operation;
    }

    private static String typeMismatch(OperationType expected) {
        String expectedTitle = expected == OperationType.INCOME ? "доходам" : "расходам";
        return "Категория «" + CATEGORY + "» не относится к " + expectedTitle;
    }
}
