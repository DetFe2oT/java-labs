package ru.malov.labs.csv;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class CsvCodec {

    private CsvCodec() {
    }

    public static List<String> parseLine(String line) {
        Objects.requireNonNull(line, "CSV-строка не должна быть null");

        List<String> fields = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean insideQuotes = false;

        for (int index = 0; index < line.length(); index++) {
            char currentCharacter = line.charAt(index);

            if (currentCharacter == '"') {
                if (insideQuotes && index + 1 < line.length() && line.charAt(index + 1) == '"') {
                    currentField.append('"');
                    index++;
                } else {
                    insideQuotes = !insideQuotes;
                }
            } else if (currentCharacter == ',' && !insideQuotes) {
                fields.add(currentField.toString());
                currentField.setLength(0);
            } else {
                currentField.append(currentCharacter);
            }
        }

        if (insideQuotes) {
            throw new IllegalArgumentException("Незакрытая кавычка в CSV-строке");
        }

        fields.add(currentField.toString());
        return fields;
    }

    public static String formatLine(List<String> fields) {
        Objects.requireNonNull(fields, "Список CSV-полей не должен быть null");

        StringBuilder line = new StringBuilder();
        for (int index = 0; index < fields.size(); index++) {
            if (index > 0) {
                line.append(',');
            }
            line.append(escapeField(fields.get(index)));
        }
        return line.toString();
    }

    private static String escapeField(String field) {
        String value = Objects.requireNonNullElse(field, "");
        boolean requiresQuotes = value.indexOf(',') >= 0
                || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0
                || value.indexOf('\r') >= 0;

        if (!requiresQuotes) {
            return value;
        }

        return '"' + value.replace("\"", "\"\"") + '"';
    }
}
