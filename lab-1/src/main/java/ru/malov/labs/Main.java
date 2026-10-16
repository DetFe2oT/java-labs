package ru.malov.labs;

import ru.malov.labs.entity.CartoonCharacter;
import ru.malov.labs.exception.CharacterFileException;
import ru.malov.labs.repository.CsvCharacterRepository;
import ru.malov.labs.service.CharacterLocationService;
import ru.malov.labs.writer.CharacterLocationCsvWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;

public class Main {

    private static final Path DEFAULT_INPUT_FILE = Path.of("src", "main", "resources", "characters.csv");
    private static final Path DEFAULT_OUTPUT_FILE = Path.of("result", "character-locations.csv");

    public static void main(String[] args) {
        Path inputFile = args.length > 0 ? Path.of(args[0]) : DEFAULT_INPUT_FILE;
        Path outputFile = args.length > 1 ? Path.of(args[1]) : DEFAULT_OUTPUT_FILE;

        CsvCharacterRepository characterRepository = new CsvCharacterRepository(inputFile);
        CharacterLocationService locationService = new CharacterLocationService(characterRepository);
        CharacterLocationCsvWriter locationWriter = new CharacterLocationCsvWriter();

        LinkedHashMap<String, String> characterLocations = locationService.getCharacterLocations();
        locationWriter.write(outputFile, characterLocations);
        System.out.printf("Записано %d пар персонаж — локация в %s%n", characterLocations.size(), outputFile);

        runCrudDemo(inputFile, outputFile.resolveSibling("characters-crud-demo.csv"));
    }

    private static void runCrudDemo(Path sourceFile, Path demoFile) {
        copyFile(sourceFile, demoFile);
        CsvCharacterRepository demoRepository = new CsvCharacterRepository(demoFile);

        CartoonCharacter createdCharacter = new CartoonCharacter(
                21,
                "Laboratory Character",
                "Alive",
                "Human",
                "Student",
                "unknown",
                "Earth",
                "University",
                "2026-09-26T00:00:00.000Z"
        );
        demoRepository.create(createdCharacter);

        CartoonCharacter updatedCharacter = new CartoonCharacter(
                21,
                "Laboratory Character",
                "Alive",
                "Human",
                "Student",
                "unknown",
                "Earth",
                "Computer Lab",
                "2026-09-26T00:00:00.000Z"
        );
        demoRepository.update(updatedCharacter);
        demoRepository.deleteById(1);

        System.out.println("CRUD-демонстрация записана в " + demoFile);
    }

    private static void copyFile(Path sourceFile, Path targetFile) {
        try {
            Path parentDirectory = targetFile.toAbsolutePath().getParent();
            Files.createDirectories(parentDirectory);
            Files.copy(sourceFile, targetFile, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            throw new CharacterFileException(
                    "Не удалось создать копию CSV для CRUD-демонстрации",
                    exception
            );
        }
    }
}
