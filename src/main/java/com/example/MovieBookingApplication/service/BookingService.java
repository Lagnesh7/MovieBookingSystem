package com.example.MovieBookingApplication.service;

import com.example.MovieBookingApplication.dto.BookingDto;
import com.example.MovieBookingApplication.entity.Booking;
import com.example.MovieBookingApplication.entity.Show;
import com.example.MovieBookingApplication.entity.User;
import com.example.MovieBookingApplication.entity.enums.BookingStatus;
import com.example.MovieBookingApplication.repository.BookingRepository;
import com.example.MovieBookingApplication.repository.ShowRepository;
import com.example.MovieBookingApplication.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private UserRepository userRepository;

    public Booking createBooking(BookingDto bookingDto){
        Show show = showRepository.findById(bookingDto.getShowId())
                .orElseThrow(()-> new RuntimeException("Show not found"));

        if(! (isAvailable(show,bookingDto.getNumberOfSeats()))){
            throw new RuntimeException("Not enough seat are available");
        }

        if(bookingDto.getSeatNumbers().size() != bookingDto.getNumberOfSeats()){
            throw new RuntimeException("seat Number and Number of Seats must be equal");
        }

        validateDuplicateSeats(show, bookingDto.getSeatNumbers());

        User user = userRepository.findById(bookingDto.getUserId())
                .orElseThrow(()-> new RuntimeException("User not Found"));

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setShow(show);
        booking.setNumberOfSeats(bookingDto.getNumberOfSeats());
        booking.setSeatNumbers(bookingDto.getSeatNumbers());
        booking.setPrice(calculateTotalAmount(show.getPrice(),bookingDto.getNumberOfSeats()));
        booking.setBookingTime(bookingDto.getBookingTime());
        booking.setBookingStatus(BookingStatus.PENDING);

        return bookingRepository.save(booking);
    }

    public List<Booking> getUserBookings(Long userid){
        return bookingRepository.findByUserId(userid);
    }

    public List<Booking> getShowBookings(Long showid){
        return bookingRepository.findByShowId(showid);
    }

    public Booking confirmBooking(Long bookingid){
        Booking booking = bookingRepository.findById(bookingid)
                .orElseThrow(()->new RuntimeException("Booking not found"));

        if((booking.getBookingStatus() != BookingStatus.PENDING)){
            throw new RuntimeException("Booking is not in pending state");
        }

        //Payment API
        booking.setBookingStatus(BookingStatus.CONFIRMED);
        return bookingRepository.save(booking);
    }

    public Booking cancelBooking(Long bookingid){
        Booking booking = bookingRepository.findById(bookingid)
                .orElseThrow(()->new RuntimeException("Booking not found"));

        validateCancellation(booking);

        booking.setBookingStatus(BookingStatus.CANCELLED);
        return bookingRepository.save(booking);
    }

    public List<Booking> getBookingsByStatus(BookingStatus bookingStatus){
        return bookingRepository.findByBookingStatus(bookingStatus);
    }

    public void validateCancellation(Booking booking){
        LocalDateTime showTime = booking.getShow().getShowTime();
        LocalDateTime deadlineTime = showTime.minusHours(2);

        if(LocalDateTime.now().isAfter(deadlineTime)){
            throw new RuntimeException("Cannot cancel the booking");
        }

        if(booking.getBookingStatus() == BookingStatus.CANCELLED){
            throw new RuntimeException("Booking already cancelled");
        }
    }

    public boolean isAvailable(Show show, Integer numberOfSeats){
        int bookedSeats = show.getBookings().stream()
                .filter(booking -> booking.getBookingStatus() != BookingStatus.CANCELLED)
                .mapToInt(Booking::getNumberOfSeats)
                .sum();

        return (show.getTheater().getTheaterCapacity() - bookedSeats) >= numberOfSeats;
    }

    public void validateDuplicateSeats(Show show, List<String> seatNumbers){
        Set<String> occupiedSeats = show.getBookings().stream()
                .filter(booking -> booking.getBookingStatus() != BookingStatus.CANCELLED)
                .flatMap(booking -> booking.getSeatNumbers().stream())
                .collect(Collectors.toSet());

        List<String> duplicateSeats = seatNumbers.stream()
                .filter(occupiedSeats::contains)
                .collect(Collectors.toList());

        if(!(duplicateSeats.isEmpty())){
            throw new RuntimeException("Seats are already booked");
        }
    }

    public Double calculateTotalAmount(Double price, Integer numberOfSeats){
        return price * numberOfSeats;
    }
}
