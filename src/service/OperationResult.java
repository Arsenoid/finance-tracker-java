package service;

import model.Operation;

import java.util.List;

public final class OperationResult {
    private final Operation operation;
    private final List<String> notices;

    public OperationResult(Operation operation, List<String> notices) {
        if (operation == null) {
            throw new IllegalArgumentException("Операция не задана");
        }
        if (notices == null) {
            throw new IllegalArgumentException("Оповещения не заданы");
        }
        this.operation = operation;
        this.notices = List.copyOf(notices);
    }

    public Operation getOperation() {
        return operation;
    }

    public List<String> getNotices() {
        return notices;
    }
}
