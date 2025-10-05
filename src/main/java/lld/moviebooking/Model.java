package lld.moviebooking;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class Model {
}

@Data
@Builder
class Movie {
    private String id;
    private String title;
    private String language;
    private int duration; // in minutes
    private String genre;
    private List<Show> shows;

    // Constructors, Getters, Setters
}

@Data
@Builder
class Theatre {
    private String id;
    private String name;
    private String city;
    private List<Auditorium> auditoriums;

    // Constructors, Getters, Setters
}

@Data
@Builder
class Auditorium {
    private String id;
    private String name;
    private List<Seat> seats;
    private List<Show> shows;

    // Constructors, Getters, Setters
}

@Data
@Builder
class Seat {
    private String id;
    private String seatNumber; // e.g. "A1"
    private SeatType seatType;
    private SeatStatus seatStatus;

    // Constructors, Getters, Setters
}

@Data
@Builder
class SeatLock {
    private Seat seat;
    private Show show;
    private User lockedBy;
    private LocalDateTime lockTime;
    private int lockDurationSeconds;

    public boolean isLockExpired() {
        return lockTime.plusSeconds(lockDurationSeconds).isBefore(LocalDateTime.now());
    }

    // Constructors, Getters, Setters
}

@Data
@Builder
class Show {
    private String id;
    private Movie movie;
    private Auditorium auditorium;
    private LocalDateTime startTime;
    private Map<SeatType, Double> seatPricing;  // GOLD -> 250, etc.
    private List<Seat> seats;

    // Constructors, Getters, Setters
}

@Data
@Builder
class User {
    private String id;
    private String name;
    private String email;

    // Constructors, Getters, Setters
}

@Data
@Builder
class Booking {
    private String id;
    private User user;
    private Show show;
    private List<Seat> seats;
    private BookingStatus status;
    private Payment payment;
    private LocalDateTime createdAt;

    public double getTotalAmount() {
        return seats.stream()
                .mapToDouble(seat -> show.getSeatPricing().get(seat.getSeatType()))
                .sum();
    }

    // Constructors, Getters, Setters
}

@Data
@Builder
class Ticket {
    private String id;
    private String movie;
    private String auditorium;
    private LocalDateTime startTime;
    private List<String> seats;
}

@Data
@Builder
class Payment {
    private String id;
    private double amount;
    private PaymentStatus status;
    private String paymentMode;  // UPI, CARD, WALLET, etc.
    private String transactionId;
    private LocalDateTime createdAt;

    // Constructors, Getters, Setters
}