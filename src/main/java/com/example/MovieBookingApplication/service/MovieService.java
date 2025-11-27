package com.example.MovieBookingApplication.service;

import com.example.MovieBookingApplication.dto.MovieDto;
import com.example.MovieBookingApplication.entity.Movie;
import com.example.MovieBookingApplication.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MovieService {

    private MovieRepository movieRepository;

    public Movie addMovie(MovieDto movieDto){
        Movie movie = new Movie();
        movie.setName(movieDto.getName());
        movie.setDescription(movieDto.getDescription());
        movie.setGenre(movieDto.getGenre());
        movie.setReleaseDate(movieDto.getReleaseDate());
        movie.setDuration(movieDto.getDuration());
        movie.setLanguage(movieDto.getLanguage());

        return movieRepository.save(movie);
    }

    public Movie updateMovie(Long id, MovieDto movieDto){
        Movie movie = movieRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("No Movie Found with Id: " + id));

        movie.setName(movieDto.getName());
        movie.setDescription(movieDto.getDescription());
        movie.setGenre(movieDto.getGenre());
        movie.setReleaseDate(movieDto.getReleaseDate());
        movie.setDuration(movieDto.getDuration());
        movie.setLanguage(movieDto.getLanguage());

        return movieRepository.save(movie);

    }

    public void deleteMovie(Long id){
        movieRepository.deleteById(id);
    }

    public List<Movie> getAllMovies(){
        return movieRepository.findAll();
    }

    public List<Movie> getMoviesByGenre(String genre){
        List<Movie> movies = movieRepository.findByGenre(genre);
        if (movies.isEmpty()) {
            throw new RuntimeException("No movies found with genre: " + genre);
        }
        return movies;
    }

    public List<Movie> getMoviesByLanguage(String language){
        List<Movie> movies = movieRepository.findByLanguage(language);
        if (movies.isEmpty()) {
            throw new RuntimeException("No movies found with language: " + language);
        }
        return movies;
    }


    public List<Movie> getMovieByTittle(String tittle){
        List<Movie> movies = movieRepository.findByName(tittle);
        if (movies.isEmpty()) {
            throw new RuntimeException("No movies found with tittle: " + tittle);
        }
        return movies;
    }

}
