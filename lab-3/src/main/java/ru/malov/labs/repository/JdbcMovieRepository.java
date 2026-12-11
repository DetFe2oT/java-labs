package ru.malov.labs.repository;

import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;
import org.springframework.stereotype.Repository;
import ru.malov.labs.dto.MovieEntity;
import ru.malov.labs.exception.RepositoryException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcMovieRepository implements MovieRepository {

    private static final String COLUMNS = "id, title, rating";

    private final DataSource dataSource;

    public JdbcMovieRepository(DataSource dataSource) {
        this.dataSource = new TransactionAwareDataSourceProxy(dataSource);
    }

    @Override
    public int save(MovieEntity movie) {
        String sql = "INSERT INTO movies (title, rating) VALUES (?, ?)";
        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, movie.getTitle());
            statement.setDouble(2, movie.getRating());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new RepositoryException("База данных не вернула идентификатор созданного фильма");
                }
                return generatedKeys.getInt(1);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось сохранить фильм", e);
        }
    }

    @Override
    public Optional<MovieEntity> findById(int id) {
        String sql = "SELECT " + COLUMNS + " FROM movies WHERE id = ?";
        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            return findSingle(statement);
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось найти фильм по id " + id, e);
        }
    }

    @Override
    public Optional<MovieEntity> findByTitle(String title) {
        String sql = "SELECT " + COLUMNS + " FROM movies WHERE title = ? ORDER BY id LIMIT 1";
        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, title);
            return findSingle(statement);
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось найти фильм с названием " + title, e);
        }
    }

    @Override
    public List<MovieEntity> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM movies ORDER BY id";
        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {

            List<MovieEntity> movies = new ArrayList<>();
            while (resultSet.next()) {
                movies.add(map(resultSet));
            }
            return movies;
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось получить список фильмов", e);
        }
    }

    @Override
    public boolean update(MovieEntity movie) {
        if (movie.getId() == null) {
            throw new IllegalArgumentException("Для обновления фильма требуется идентификатор");
        }
        String sql = "UPDATE movies SET title = ?, rating = ? WHERE id = ?";
        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, movie.getTitle());
            statement.setDouble(2, movie.getRating());
            statement.setInt(3, movie.getId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось обновить фильм с id " + movie.getId(), e);
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM movies WHERE id = ?";
        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Не удалось удалить фильм с id " + id, e);
        }
    }

    private Optional<MovieEntity> findSingle(PreparedStatement statement) throws SQLException {
        try (ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return Optional.of(map(resultSet));
            }
            return Optional.empty();
        }
    }

    private MovieEntity map(ResultSet resultSet) throws SQLException {
        return new MovieEntity(
                resultSet.getInt("id"),
                resultSet.getString("title"),
                resultSet.getDouble("rating")
        );
    }
}
