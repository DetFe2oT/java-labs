package ru.malov.labs.entity;

import java.util.Objects;

public class CartoonCharacter {

    private final long id;
    private final String name;
    private final String status;
    private final String species;
    private final String type;
    private final String gender;
    private final String origin;
    private final String location;
    private final String created;

    public CartoonCharacter(
            long id,
            String name,
            String status,
            String species,
            String type,
            String gender,
            String origin,
            String location,
            String created
    ) {
        this.id = id;
        this.name = Objects.requireNonNull(name, "Имя не должно быть null");
        this.status = Objects.requireNonNull(status, "Статус не должен быть null");
        this.species = Objects.requireNonNull(species, "Вид не должен быть null");
        this.type = Objects.requireNonNull(type, "Тип не должен быть null");
        this.gender = Objects.requireNonNull(gender, "Пол не должен быть null");
        this.origin = Objects.requireNonNull(origin, "Происхождение не должно быть null");
        this.location = Objects.requireNonNull(location, "Локация не должна быть null");
        this.created = Objects.requireNonNull(created, "Дата создания не должна быть null");
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getStatus() {
        return status;
    }

    public String getSpecies() {
        return species;
    }

    public String getType() {
        return type;
    }

    public String getGender() {
        return gender;
    }

    public String getOrigin() {
        return origin;
    }

    public String getLocation() {
        return location;
    }

    public String getCreated() {
        return created;
    }
}
