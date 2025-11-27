package com.example.MovieBookingApplication.service;


import com.example.MovieBookingApplication.dto.ShowDto;
import com.example.MovieBookingApplication.entity.Booking;
import com.example.MovieBookingApplication.entity.Movie;
import com.example.MovieBookingApplication.entity.Show;
import com.example.MovieBookingApplication.entity.Theater;
import com.example.MovieBookingApplication.repository.MovieRepository;
import com.example.MovieBookingApplication.repository.ShowRepository;
import com.example.MovieBookingApplication.repository.TheaterRepository;
import jakarta.persistence.Entity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ShowService {

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private TheaterRepository theaterRepository;

    public Show createShow(ShowDto showDto){
        Movie movie = movieRepository.findById(showDto.getMovieId())
                .orElseThrow(()-> new RuntimeException("No Movie found with id: " + showDto.getMovieId()));

        Theater theater = theaterRepository.findById(showDto.getTheaterId())
                .orElseThrow(()-> new RuntimeException("No Theater Found with id: " + showDto.getTheaterId()));

        Show show = new Show();
        show.setShowTime(showDto.getShowTime());
        show.setPrice(showDto.getPrice());
        show.setMovie(movie);
        show.setTheater(theater);

        return showRepository.save(show);
    }


    public List<Show> getAllShows(){
        return showRepository.findAll();
    }

    public List<Show> getShowsByMovie(Long movieid){
        List <Show> shows = showRepository.findByMovieId(movieid);
        if(shows.isEmpty()){
            throw new RuntimeException("No movies found with movie id: " + movieid);
        }

        return shows;
    }

    public List<Show> getShowsByTheater(Long theaterid){
        List <Show> shows = showRepository.findByTheaterId(theaterid);
        if(shows.isEmpty()){
            throw new RuntimeException("No theater found with theater id: " + theaterid);
        }

        return shows;
    }

    public Show updateShow(Long id, ShowDto showDto){
        Show show = showRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No Show found with id: " + id));

        Movie movie = movieRepository.findById(showDto.getMovieId())
                .orElseThrow(()-> new RuntimeException("No Movie found with id: " + showDto.getMovieId()));

        Theater theater = theaterRepository.findById(showDto.getTheaterId())
                .orElseThrow(()-> new RuntimeException("No Theater Found with id: " + showDto.getTheaterId()));

        show.setShowTime(showDto.getShowTime());
        show.setPrice(showDto.getPrice());
        show.setMovie(movie);
        show.setTheater(theater);

        return showRepository.save(show);
    }

    public void deleteShow(Long id){
        if(!showRepository.existsById(id)){
            throw new RuntimeException("No Shows available with id: "+ id);
        }

        List<Booking> bookings = showRepository.findById(id).get().getBookings();
        if(!bookings.isEmpty()){
            throw new RuntimeException("Show Can't be deleted with existing bookings");
        }

        showRepository.deleteById(id);
    }
}
