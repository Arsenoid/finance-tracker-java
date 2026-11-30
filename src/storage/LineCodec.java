package storage;

import java.util.ArrayList;
import java.util.List;

final class LineCodec {
    private LineCodec() {
    }

    static String escape(String value) {
        return value.replace("\\", "\\\\")
                .replace("|", "\\|")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }

    static List<String> split(String line) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char symbol = line.charAt(i);
            if (symbol == '\\' && i + 1 < line.length()) {
                current.append(symbol).append(line.charAt(++i));
            } else if (symbol == '|') {
                parts.add(unescape(current.toString()));
                current.setLength(0);
            } else {
                current.append(symbol);
            }
        }
        parts.add(unescape(current.toString()));
        return parts;
    }

    private static String unescape(String value) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char symbol = value.charAt(i);
            if (symbol == '\\' && i + 1 < value.length()) {
                char next = value.charAt(++i);
                switch (next) {
                    case '\\' -> result.append('\\');
                    case '|' -> result.append('|');
                    case 'n' -> result.append('\n');
                    case 'r' -> result.append('\r');
                    default -> result.append(next);
                }
            } else {
                result.append(symbol);
            }
        }
        return result.toString();
    }
}
