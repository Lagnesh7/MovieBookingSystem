package com.example.MovieBookingApplication.repository;

import com.example.MovieBookingApplication.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShowRepository extends JpaRepository<Show, Long> {

    List<Show> findByMovieId(Long movieid);

    List<Show> findByTheaterId(Long theaterid);
}
