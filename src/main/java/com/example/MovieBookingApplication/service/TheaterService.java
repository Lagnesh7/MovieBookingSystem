package com.example.MovieBookingApplication.service;

import com.example.MovieBookingApplication.dto.TheaterDto;
import com.example.MovieBookingApplication.entity.Theater;
import com.example.MovieBookingApplication.repository.TheaterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TheaterService {

    @Autowired
    private TheaterRepository theaterRepository;

    public Theater addTheater(TheaterDto theaterDto){
        Theater theater = new Theater();
        theater.setTheaterName(theaterDto.getTheaterName());
        theater.setTheaterCapacity(theaterDto.getTheaterCapacity());
        theater.setTheaterLocation(theaterDto.getTheaterLocation());
        theater.setTheaterScreenType(theaterDto.getTheaterScreenType());

        return theaterRepository.save(theater);
    }

    public List<Theater> getTheaterByLocation(String location){
        List<Theater> theaters = theaterRepository.findByLocation(location);
        if(theaters.isEmpty()) {
            throw new RuntimeException("No movies found with location: " + location);
        }
        return theaters;
    }

    public Theater updateTheater(Long id, TheaterDto theaterDto){
        Theater theater = theaterRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("No Theater Found with id: " + id));
        theater.setTheaterName(theaterDto.getTheaterName());
        theater.setTheaterCapacity(theaterDto.getTheaterCapacity());
        theater.setTheaterLocation(theaterDto.getTheaterLocation());
        theater.setTheaterScreenType(theaterDto.getTheaterScreenType());

        return theaterRepository.save(theater);
    }

    public void deleteTheater(Long id){
        theaterRepository.deleteById(id);
    }
}
