package com.devops.movies.service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import com.devops.movies.exception.MovieNotFoundException;
import com.devops.movies.model.Movie;
import org.springframework.stereotype.Service;

@Service
public class MovieService {

    private final Map<Long, Movie> movies = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public MovieService() {
        create("Inception", 2010);
        create("The Matrix", 1999);
    }

    public List<Movie> getAll() {
        return movies.values().stream()
                .sorted(Comparator.comparingLong(Movie::id))
                .toList();
    }

    public List<Movie> getUnwatched() {
        return getAll().stream()
                .filter(movie -> !movie.watched())
                .toList();
    }

    public Movie getById(long id) {
        Movie movie = movies.get(id);
        if (movie == null) {
            throw new MovieNotFoundException(id);
        }
        return movie;
    }

    public Movie create(String title, int year) {
        Movie movie = new Movie(nextId.getAndIncrement(), title, year, false);
        movies.put(movie.id(), movie);
        return movie;
    }

    public Movie markAsWatched(long id) {
        Movie old = getById(id);
        Movie updated = new Movie(old.id(), old.title(), old.year(), true);
        movies.put(id, updated);
        return updated;
    }

    public void delete(long id) {
        if (movies.remove(id) == null) {
            throw new MovieNotFoundException(id);
        }
    }
}
