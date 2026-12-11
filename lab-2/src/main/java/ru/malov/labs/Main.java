package ru.malov.labs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.malov.labs.config.DatabaseConfig;
import ru.malov.labs.config.DatabaseMigrator;
import ru.malov.labs.entity.MovieEntity;
import ru.malov.labs.repository.MovieRepository;
import ru.malov.labs.repository.MovieRepositoryJdbc;

import java.util.UUID;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        DatabaseConfig config = DatabaseConfig.load();
        try (var dataSource = config.createDataSource()) {
            DatabaseMigrator.migrate(dataSource, config.getSchema());
            MovieRepository repository = new MovieRepositoryJdbc(dataSource, config.getSchema());
            demonstrateCrud(repository);
        }
    }

    private static void demonstrateCrud(MovieRepository repository) {
        String title = "Lab 2 demo " + UUID.randomUUID();
        int id = repository.save(new MovieEntity(title, 8.5));
        try {
            log.info("save: создан фильм с id={}", id);
            log.info("findById: {}", repository.findById(id));
            log.info("findByTitle: {}", repository.findByTitle(title));
            log.info("findAll: {}", repository.findAll());

            MovieEntity updated = new MovieEntity(id, title, 9.0);
            log.info("update: {}", repository.update(updated));
            log.info("Повторный update: {}", repository.update(updated));
            log.info("После обновления: {}", repository.findById(id));

            repository.deleteById(id);
            repository.deleteById(id);
            log.info("После двух deleteById, findById: {}", repository.findById(id));
            log.info("findByTitle удалённого фильма: {}", repository.findByTitle(title));
            log.info("update удалённого фильма: {}", repository.update(updated));
        } finally {
            repository.deleteById(id);
        }
    }
}
