package ru.malov.labs.repository;

import ru.malov.labs.entity.CartoonCharacter;

import java.util.List;

public interface CharacterRepository {

    List<CartoonCharacter> findAll();

    CartoonCharacter create(CartoonCharacter character);

    CartoonCharacter update(CartoonCharacter character);

    boolean deleteById(long id);
}
