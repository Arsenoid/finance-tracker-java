package io;

import validation.ValidationException;

import java.util.ArrayList;
import java.util.List;

public final class CommandParser {
    public List<String> parse(String line) {
        if (line == null) {
            throw new IllegalArgumentException("Команда не задана");
        }
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        boolean tokenStarted = false;
        for (int i = 0; i < line.length(); i++) {
            char symbol = line.charAt(i);
            if (symbol == '"') {
                inQuotes = !inQuotes;
                tokenStarted = true;
                continue;
            }
            if (!inQuotes && Character.isWhitespace(symbol)) {
                if (tokenStarted) {
                    tokens.add(current.toString());
                    current.setLength(0);
                    tokenStarted = false;
                }
                continue;
            }
            current.append(symbol);
            tokenStarted = true;
        }
        if (inQuotes) {
            throw new ValidationException("Незакрытая кавычка");
        }
        if (tokenStarted) {
            tokens.add(current.toString());
        }
        return tokens;
    }
}
