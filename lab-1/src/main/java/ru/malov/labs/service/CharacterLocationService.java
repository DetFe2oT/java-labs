package ru.malov.labs.service;

import ru.malov.labs.entity.CartoonCharacter;
import ru.malov.labs.repository.CharacterRepository;

import java.util.LinkedHashMap;
import java.util.Objects;

public class CharacterLocationService {

    private final CharacterRepository characterRepository;

    public CharacterLocationService(CharacterRepository characterRepository) {
        this.characterRepository = Objects.requireNonNull(
                characterRepository,
                "Репозиторий персонажей не должен быть null"
        );
    }

    public LinkedHashMap<String, String> getCharacterLocations() {
        LinkedHashMap<String, String> characterLocations = new LinkedHashMap<>();

        for (CartoonCharacter character : characterRepository.findAll()) {
            characterLocations.put(character.getName(), character.getLocation());
        }

        return characterLocations;
    }
}
