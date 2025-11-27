package com.example.MovieBookingApplication.dto;


import lombok.Data;

@Data
public class TheaterDto {
    private String theaterName;
    private String theaterLocation;
    private int theaterCapacity;
    private String theaterScreenType;
}
