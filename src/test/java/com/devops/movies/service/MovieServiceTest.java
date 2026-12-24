package com.devops.movies.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import com.devops.movies.exception.MovieNotFoundException;
import com.devops.movies.model.Movie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MovieServiceTest {

    private MovieService movieService;

    @BeforeEach
    void setUp() {
        movieService = new MovieService();
    }

    @Test
    void getAllReturnsInitialMoviesSortedById() {
        List<Movie> movies = movieService.getAll();

        assertEquals(2, movies.size());
        assertEquals("Inception", movies.get(0).title());
        assertEquals("The Matrix", movies.get(1).title());
    }

    @Test
    void getByIdReturnsMovie() {
        Movie movie = movieService.getById(1);

        assertEquals("Inception", movie.title());
        assertEquals(2010, movie.year());
    }

    @Test
    void getByIdThrowsWhenMovieDoesNotExist() {
        assertThrows(MovieNotFoundException.class, () -> movieService.getById(99));
    }

    @Test
    void createAddsUnwatchedMovieWithNextId() {
        Movie created = movieService.create("Interstellar", 2014);

        assertEquals(3, created.id());
        assertEquals("Interstellar", created.title());
        assertEquals(2014, created.year());
        assertFalse(created.watched());
        assertEquals(created, movieService.getById(3));
    }

    @Test
    void markAsWatchedChangesOnlyWatched() {
        movieService.markAsWatched(1);

        Movie movie = movieService.getById(1);
        assertTrue(movie.watched());
        assertEquals("Inception", movie.title());
        assertEquals(2010, movie.year());
    }

    @Test
    void markAsWatchedThrowsWhenMovieDoesNotExist() {
        assertThrows(MovieNotFoundException.class, () -> movieService.markAsWatched(99));
    }

    @Test
    void getUnwatchedSkipsWatchedMovies() {
        movieService.markAsWatched(1);

        List<Movie> unwatched = movieService.getUnwatched();

        assertEquals(1, unwatched.size());
        assertEquals("The Matrix", unwatched.getFirst().title());
    }

    @Test
    void deleteRemovesMovie() {
        movieService.delete(1);

        assertEquals(1, movieService.getAll().size());
        assertThrows(MovieNotFoundException.class, () -> movieService.getById(1));
    }

    @Test
    void deleteThrowsWhenMovieDoesNotExist() {
        assertThrows(MovieNotFoundException.class, () -> movieService.delete(99));
    }
}