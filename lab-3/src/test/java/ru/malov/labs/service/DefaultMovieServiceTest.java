package ru.malov.labs.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.malov.labs.dto.MovieEntity;
import ru.malov.labs.exception.MovieNotFoundException;
import ru.malov.labs.repository.MovieRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultMovieServiceTest {

    @Mock
    private MovieRepository repository;

    @InjectMocks
    private DefaultMovieService service;

    @Test
    void savePassesMovieFieldsAndReturnsGeneratedId() {
        when(repository.save(any(MovieEntity.class))).thenReturn(17);

        assertEquals(17, service.save("Анна", 42.5));

        ArgumentCaptor<MovieEntity> captor = ArgumentCaptor.forClass(MovieEntity.class);
        verify(repository).save(captor.capture());
        MovieEntity movie = captor.getValue();
        assertNull(movie.getId());
        assertEquals("Анна", movie.getTitle());
        assertEquals(42.5, movie.getRating());
    }

    @Test
    void findByIdReturnsMovie() {
        MovieEntity movie = new MovieEntity(17, "Анна", 42.5);
        when(repository.findById(17)).thenReturn(Optional.of(movie));

        assertEquals(movie, service.findById(17));
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(17)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> service.findById(17));
    }

    @Test
    void findByTitleReturnsMovie() {
        MovieEntity movie = new MovieEntity(17, "Анна", 42.5);
        when(repository.findByTitle("Анна")).thenReturn(Optional.of(movie));

        assertEquals(movie, service.findByTitle("Анна"));
    }

    @Test
    void findByTitleThrowsWhenMissing() {
        when(repository.findByTitle("Анна")).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> service.findByTitle("Анна"));
    }

    @Test
    void findAllReturnsMovies() {
        List<MovieEntity> movies = List.of(new MovieEntity(17, "Анна", 42.5));
        when(repository.findAll()).thenReturn(movies);

        assertEquals(movies, service.findAll());
    }

    @Test
    void findAllReturnsEmptyListWhenNoMoviesExist() {
        when(repository.findAll()).thenReturn(List.of());

        assertTrue(service.findAll().isEmpty());
    }

    @Test
    void updateSavesChangesById() {
        MovieEntity movie = new MovieEntity(17, "Ирина", 85);
        when(repository.update(movie)).thenReturn(true);

        service.update(movie);

        verify(repository).update(movie);
    }

    @Test
    void updateThrowsWhenMovieIsMissing() {
        MovieEntity movie = new MovieEntity(17, "Ирина", 85);
        when(repository.update(movie)).thenReturn(false);

        assertThrows(MovieNotFoundException.class, () -> service.update(movie));
    }

    @Test
    void updateRequiresId() {
        MovieEntity movie = new MovieEntity("Ирина", 85);

        assertThrows(IllegalArgumentException.class, () -> service.update(movie));
    }

    @Test
    void deleteRemovesMovieById() {
        when(repository.deleteById(17)).thenReturn(true);

        service.deleteById(17);

        verify(repository).deleteById(17);
    }

    @Test
    void deleteThrowsWhenMovieIsMissing() {
        when(repository.deleteById(17)).thenReturn(false);

        assertThrows(MovieNotFoundException.class, () -> service.deleteById(17));
    }
}
