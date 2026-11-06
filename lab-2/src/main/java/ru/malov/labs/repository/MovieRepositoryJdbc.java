package ru.malov.labs.repository;

import ru.malov.labs.entity.MovieEntity;
import ru.malov.labs.exception.MovieDatabaseException;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class MovieRepositoryJdbc implements MovieRepository {

    private final DataSource dataSource;
    private final String table;

    public MovieRepositoryJdbc(DataSource dataSource, String schema) {
        this.dataSource = Objects.requireNonNull(dataSource);
        if (schema == null || !schema.matches("[a-z_][a-z0-9_]{0,62}") || schema.equals("public")) {
            throw new IllegalArgumentException("Укажите собственную схему из строчных латинских букв, цифр и _");
        }
        table = "\"" + schema + "\".movie";
        initializeTable(schema);
    }

    private void initializeTable(String schema) {
        try (var connection = dataSource.getConnection();
             var statement = connection.createStatement()) {
            statement.executeUpdate("CREATE SCHEMA IF NOT EXISTS \"" + schema + "\"");
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS %s (
                        id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        title TEXT NOT NULL CHECK (length(trim(title)) > 0),
                        rating DOUBLE PRECISION NOT NULL
                    )
                    """.formatted(table));
        } catch (SQLException exception) {
            throw new MovieDatabaseException("Не удалось создать схему и таблицу " + table, exception);
        }
    }

    @Override
    public int save(MovieEntity movie) {
        Objects.requireNonNull(movie);
        if (movie.getId() != null) {
            throw new IllegalArgumentException("При сохранении нового фильма id назначает база данных");
        }
        String sql = "INSERT INTO " + table + " (title, rating) VALUES (?, ?) RETURNING id";
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, movie.getTitle());
            statement.setDouble(2, movie.getRating());
            try (var result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("База данных не вернула id созданного фильма");
                }
                return result.getInt("id");
            }
        } catch (SQLException exception) {
            throw new MovieDatabaseException("Не удалось сохранить фильм", exception);
        }
    }

    @Override
    public MovieEntity findById(int id) {
        String sql = "SELECT id, title, rating FROM " + table + " WHERE id = ?";
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (var result = statement.executeQuery()) {
                return result.next() ? readMovie(result) : null;
            }
        } catch (SQLException exception) {
            throw new MovieDatabaseException("Не удалось найти фильм с id=" + id, exception);
        }
    }

    @Override
    public MovieEntity findByTitle(String title) {
        Objects.requireNonNull(title);
        String sql = "SELECT id, title, rating FROM " + table + " WHERE title = ? ORDER BY id LIMIT 1";
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, title);
            try (var result = statement.executeQuery()) {
                return result.next() ? readMovie(result) : null;
            }
        } catch (SQLException exception) {
            throw new MovieDatabaseException("Не удалось найти фильм по названию", exception);
        }
    }

    @Override
    public List<MovieEntity> findAll() {
        String sql = "SELECT id, title, rating FROM " + table + " ORDER BY id";
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql);
             var result = statement.executeQuery()) {
            List<MovieEntity> movies = new ArrayList<>();
            while (result.next()) {
                movies.add(readMovie(result));
            }
            return movies;
        } catch (SQLException exception) {
            throw new MovieDatabaseException("Не удалось получить список фильмов", exception);
        }
    }

    @Override
    public boolean update(MovieEntity movie) {
        Objects.requireNonNull(movie);
        if (movie.getId() == null) {
            throw new IllegalArgumentException("Для обновления фильма нужен id");
        }
        String sql = "UPDATE " + table + " SET title = ?, rating = ? WHERE id = ?";
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, movie.getTitle());
            statement.setDouble(2, movie.getRating());
            statement.setInt(3, movie.getId());
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new MovieDatabaseException("Не удалось обновить фильм с id=" + movie.getId(), exception);
        }
    }

    @Override
    public void deleteById(int id) {
        String sql = "DELETE FROM " + table + " WHERE id = ?";
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new MovieDatabaseException("Не удалось удалить фильм с id=" + id, exception);
        }
    }

    private MovieEntity readMovie(ResultSet result) throws SQLException {
        return new MovieEntity(result.getInt("id"), result.getString("title"), result.getDouble("rating"));
    }
}
