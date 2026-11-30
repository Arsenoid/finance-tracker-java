package model;

public final class Category {
    private final String name;
    private final OperationType type;

    public Category(String name, OperationType type) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя категории не может быть пустым");
        }
        if (type == null) {
            throw new IllegalArgumentException("Тип категории не задан");
        }
        this.name = name.trim();
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public OperationType getType() {
        return type;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Category category)) {
            return false;
        }
        return name.equals(category.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public String toString() {
        return name;
    }
}
