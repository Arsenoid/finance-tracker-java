package storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

final class TextFiles {
    private TextFiles() {
    }

    static boolean exists(Path file) {
        return Files.exists(file);
    }

    static String read(Path file) {
        try {
            return Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new StorageException("Не удалось прочитать файл: " + file.getFileName(), exception);
        }
    }

    static void write(Path file, String content) {
        Path temp = file.resolveSibling(file.getFileName().toString() + ".tmp");
        try {
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(temp, content, StandardCharsets.UTF_8);
            moveIntoPlace(temp, file);
        } catch (IOException exception) {
            try {
                Files.deleteIfExists(temp);
            } catch (IOException ignored) {
                // Сообщаем об ошибке записи, а не об удалении временного файла.
            }
            throw new StorageException("Не удалось записать файл: " + file.getFileName(), exception);
        }
    }

    private static void moveIntoPlace(Path temp, Path file) throws IOException {
        try {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
