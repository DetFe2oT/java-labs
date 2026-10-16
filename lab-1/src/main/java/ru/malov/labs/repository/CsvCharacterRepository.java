package ru.malov.labs.repository;

import ru.malov.labs.csv.CsvCodec;
import ru.malov.labs.entity.CartoonCharacter;
import ru.malov.labs.exception.CharacterFileException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CsvCharacterRepository implements CharacterRepository {

    private static final List<String> HEADER = List.of(
            "id",
            "name",
            "status",
            "species",
            "type",
            "gender",
            "origin/name",
            "location/name",
            "created"
    );

    private final Path csvFile;

    public CsvCharacterRepository(Path csvFile) {
        this.csvFile = Objects.requireNonNull(csvFile, "Путь к CSV-файлу не должен быть null");
    }

    @Override
    public List<CartoonCharacter> findAll() {
        List<CartoonCharacter> characters = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(csvFile, StandardCharsets.UTF_8)) {
            validateHeader(reader.readLine());

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (!line.isBlank()) {
                    characters.add(parseCharacter(line, lineNumber));
                }
            }
        } catch (IOException exception) {
            throw new CharacterFileException("Не удалось прочитать файл " + csvFile, exception);
        }

        return characters;
    }

    @Override
    public CartoonCharacter create(CartoonCharacter character) {
        Objects.requireNonNull(character, "Персонаж не должен быть null");
        List<CartoonCharacter> characters = findAll();

        boolean idAlreadyExists = characters.stream()
                .anyMatch(existingCharacter -> existingCharacter.getId() == character.getId());
        if (idAlreadyExists) {
            throw new IllegalArgumentException("Персонаж с id=" + character.getId() + " уже существует");
        }

        characters.add(character);
        saveAll(characters);
        return character;
    }

    @Override
    public CartoonCharacter update(CartoonCharacter character) {
        Objects.requireNonNull(character, "Персонаж не должен быть null");
        List<CartoonCharacter> characters = findAll();

        for (int index = 0; index < characters.size(); index++) {
            if (characters.get(index).getId() == character.getId()) {
                characters.set(index, character);
                saveAll(characters);
                return character;
            }
        }

        throw new IllegalArgumentException("Персонаж с id=" + character.getId() + " не найден");
    }

    @Override
    public boolean deleteById(long id) {
        List<CartoonCharacter> characters = findAll();
        boolean removed = characters.removeIf(character -> character.getId() == id);

        if (removed) {
            saveAll(characters);
        }
        return removed;
    }

    private void validateHeader(String headerLine) {
        if (headerLine == null) {
            throw new CharacterFileException("Файл " + csvFile + " пуст");
        }

        String normalizedHeader = headerLine.startsWith("\uFEFF")
                ? headerLine.substring(1)
                : headerLine;
        List<String> actualHeader = CsvCodec.parseLine(normalizedHeader);
        if (!HEADER.equals(actualHeader)) {
            throw new CharacterFileException("Некорректный заголовок CSV-файла " + csvFile);
        }
    }

    private CartoonCharacter parseCharacter(String line, int lineNumber) {
        List<String> columns;
        try {
            columns = CsvCodec.parseLine(line);
        } catch (IllegalArgumentException exception) {
            throw new CharacterFileException("Некорректная CSV-строка " + lineNumber, exception);
        }

        if (columns.size() != HEADER.size()) {
            throw new CharacterFileException(
                    "В строке " + lineNumber + " ожидалось " + HEADER.size()
                            + " колонок, получено " + columns.size()
            );
        }

        try {
            return new CartoonCharacter(
                    Long.parseLong(columns.get(0)),
                    columns.get(1),
                    columns.get(2),
                    columns.get(3),
                    columns.get(4),
                    columns.get(5),
                    columns.get(6),
                    columns.get(7),
                    columns.get(8)
            );
        } catch (NumberFormatException exception) {
            throw new CharacterFileException("Некорректный id в строке " + lineNumber, exception);
        }
    }

    private void saveAll(List<CartoonCharacter> characters) {
        Path absoluteFile = csvFile.toAbsolutePath();
        Path parentDirectory = absoluteFile.getParent();
        Path temporaryFile = null;

        try {
            Files.createDirectories(parentDirectory);
            temporaryFile = Files.createTempFile(parentDirectory, csvFile.getFileName().toString(), ".tmp");
            writeCharacters(temporaryFile, characters);
            replaceOriginalFile(temporaryFile, absoluteFile);
        } catch (IOException exception) {
            deleteTemporaryFile(temporaryFile);
            throw new CharacterFileException("Не удалось обновить файл " + csvFile, exception);
        }
    }

    private void writeCharacters(Path targetFile, List<CartoonCharacter> characters) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(targetFile, StandardCharsets.UTF_8)) {
            writer.write(CsvCodec.formatLine(HEADER));
            writer.newLine();

            for (CartoonCharacter character : characters) {
                writer.write(CsvCodec.formatLine(toColumns(character)));
                writer.newLine();
            }
        }
    }

    private List<String> toColumns(CartoonCharacter character) {
        return List.of(
                Long.toString(character.getId()),
                character.getName(),
                character.getStatus(),
                character.getSpecies(),
                character.getType(),
                character.getGender(),
                character.getOrigin(),
                character.getLocation(),
                character.getCreated()
        );
    }

    private void replaceOriginalFile(Path temporaryFile, Path absoluteFile) throws IOException {
        try {
            Files.move(
                    temporaryFile,
                    absoluteFile,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
            );
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(temporaryFile, absoluteFile, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void deleteTemporaryFile(Path temporaryFile) {
        if (temporaryFile == null) {
            return;
        }

        try {
            Files.deleteIfExists(temporaryFile);
        } catch (IOException ignored) {
            // Исходное исключение записи важнее ошибки удаления временного файла.
        }
    }
}
