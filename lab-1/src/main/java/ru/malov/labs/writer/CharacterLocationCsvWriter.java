package ru.malov.labs.writer;

import ru.malov.labs.csv.CsvCodec;
import ru.malov.labs.exception.CharacterFileException;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class CharacterLocationCsvWriter {

    public void write(Path outputFile, LinkedHashMap<String, String> characterLocations) {
        Objects.requireNonNull(outputFile, "Путь к выходному файлу не должен быть null");
        Objects.requireNonNull(characterLocations, "Коллекция локаций не должна быть null");

        try {
            Path parentDirectory = outputFile.toAbsolutePath().getParent();
            Files.createDirectories(parentDirectory);

            try (BufferedWriter writer = Files.newBufferedWriter(outputFile, StandardCharsets.UTF_8)) {
                writer.write(CsvCodec.formatLine(List.of("name", "location")));
                writer.newLine();

                for (Map.Entry<String, String> entry : characterLocations.entrySet()) {
                    writer.write(CsvCodec.formatLine(List.of(entry.getKey(), entry.getValue())));
                    writer.newLine();
                }
            }
        } catch (IOException exception) {
            throw new CharacterFileException("Не удалось записать файл " + outputFile, exception);
        }
    }
}
