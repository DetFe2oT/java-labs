package ru.malov.labs;

import ru.malov.labs.config.DatabaseConfig;
import ru.malov.labs.entity.MovieEntity;
import ru.malov.labs.repository.MovieRepository;
import ru.malov.labs.repository.MovieRepositoryJdbc;

import java.util.UUID;

public class Main {

    public static void main(String[] args) {
        DatabaseConfig config = DatabaseConfig.load();
        MovieRepository repository = new MovieRepositoryJdbc(config.createDataSource(), config.getSchema());
        demonstrateCrud(repository);
    }

    private static void demonstrateCrud(MovieRepository repository) {
        String title = "Lab 2 demo " + UUID.randomUUID();
        int id = repository.save(new MovieEntity(title, 8.5));
        try {
            System.out.println("save: создан фильм с id=" + id);
            System.out.println("findById: " + repository.findById(id));
            System.out.println("findByTitle: " + repository.findByTitle(title));
            System.out.println("findAll: " + repository.findAll());

            MovieEntity updated = new MovieEntity(id, title, 9.0);
            System.out.println("update: " + repository.update(updated));
            System.out.println("Повторный update: " + repository.update(updated));
            System.out.println("После обновления: " + repository.findById(id));

            repository.deleteById(id);
            repository.deleteById(id);
            System.out.println("После двух deleteById, findById: " + repository.findById(id));
            System.out.println("findByTitle удалённого фильма: " + repository.findByTitle(title));
            System.out.println("update удалённого фильма: " + repository.update(updated));
        } finally {
            repository.deleteById(id);
        }
    }
}
