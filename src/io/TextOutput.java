package io;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class TextOutput {
    public void toTerminal(String text) {
        requireText(text);
        System.out.print(text);
    }

    public void to(Appendable target, String text) {
        if (target == null) {
            throw new IllegalArgumentException("Поток вывода не задан");
        }
        requireText(text);
        try {
            target.append(text);
        } catch (IOException exception) {
            throw new UncheckedIOException("Не удалось вывести отчёт", exception);
        }
    }

    public void toFile(Path path, String text) {
        if (path == null) {
            throw new IllegalArgumentException("Путь к файлу не задан");
        }
        requireText(text);
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(path, text, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new UncheckedIOException("Не удалось записать отчёт: " + path.getFileName(), exception);
        }
    }

    private void requireText(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Текст отчёта не задан");
        }
    }
}
