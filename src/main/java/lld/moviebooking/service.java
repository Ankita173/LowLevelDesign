package lld.moviebooking;


import java.time.LocalDateTime;
import java.util.*;

public class service {
    public static void main(String[] args) {

        BookingService bookingService = new BookingService();

        // Dummy data
        User user = new User("U1", "Malkin", "malkin@example.com");
        Movie movie = new Movie("M1", "Interstellar", "English", 169, "Sci-Fi", null);
        Auditorium audi = new Auditorium("A1", "Audi 1", new ArrayList<>(), new ArrayList<>());

        Seat s1 = new Seat("S1", "A1", SeatType.GOLD, SeatStatus.AVAILABLE);
        Seat s2 = new Seat("S2", "A2", SeatType.GOLD, SeatStatus.AVAILABLE);
        audi.getSeats().addAll(Arrays.asList(s1, s2));

        Show show = new Show("SH1", movie, audi, LocalDateTime.now(),
                Map.of(SeatType.GOLD, 300.0), new ArrayList<>(List.of(s1, s2)));

        List<Seat> selectedSeats = Arrays.asList(s1, s2);

        // Step 1: Book seats (lock + provisional booking)
        Booking booking = bookingService.bookSeats(user, show, selectedSeats);

        // Step 2: Confirm payment
        PaymentStrategy paymentStrategy = new UPIPayment(); // Could be CardPayment, WalletPayment, etc.
        booking = bookingService.confirmPayment(booking, paymentStrategy);

        System.out.println("Final Booking Status: " + bookingService.getTicket(booking));
    }
}

class SeatLockService {
    private Map<String, SeatLock> locks = new HashMap<>();
    private static final int DEFAULT_LOCK_DURATION = 120; // seconds

    public synchronized boolean lockSeats(Show show, List<Seat> seats, User user) {
        for (Seat seat : seats) {
            String key = generateKey(show, seat);
            if (locks.containsKey(key) && !locks.get(key).isLockExpired()) {
                return false; // seat already locked
            }
        }

        for (Seat seat : seats) {
            locks.put(generateKey(show, seat),
                    new SeatLock(seat, show, user, LocalDateTime.now(), DEFAULT_LOCK_DURATION));
            seat.setSeatStatus(SeatStatus.LOCKED);
        }
        return true;
    }

    public synchronized void releaseSeats(Show show, List<Seat> seats, User user) {
        for (Seat seat : seats) {
            String key = generateKey(show, seat);
            SeatLock lock = locks.get(key);
            if (lock != null && lock.getLockedBy().equals(user)) {
                locks.remove(key);
                seat.setSeatStatus(SeatStatus.AVAILABLE);
            }
        }
    }

    public boolean validateLock(Show show, List<Seat> seats, User user) {
        for (Seat seat : seats) {
            String key = generateKey(show, seat);
            SeatLock lock = locks.get(key);
            if (lock == null || !lock.getLockedBy().equals(user) || lock.isLockExpired()) {
                return false;
            }
        }
        return true;
    }

    private String generateKey(Show show, Seat seat) {
        return show.getId() + "_" + seat.getId();
    }
}

interface PaymentStrategy {
    Payment pay(double amount, User user);
}

class CardPayment implements PaymentStrategy {
    @Override
    public Payment pay(double amount, User user) {
        return Payment.builder()
        .id(UUID.randomUUID().toString())
        .amount(amount)
        .createdAt(LocalDateTime.now())
        .paymentMode("CARD")
        .status(Math.random() > 0.2 ? PaymentStatus.SUCCESS : PaymentStatus.FAILED)
        .transactionId("CARD-" + UUID.randomUUID()).build();

    }
}
class UPIPayment implements PaymentStrategy {
    @Override
    public Payment pay(double amount, User user) {
        return Payment.builder()
        .id(UUID.randomUUID().toString())
        .amount(amount)
        .createdAt(LocalDateTime.now())
        .paymentMode("UPI")
        .status(Math.random() > 0.1 ? PaymentStatus.SUCCESS : PaymentStatus.FAILED)
        .transactionId("UPI-" + UUID.randomUUID()).build();
    }
}

class PaymentService {

    private PaymentStrategy paymentStrategy;

    public PaymentService(PaymentStrategy paymentStrategy) {
        this.paymentStrategy = paymentStrategy;
    }

    public Payment makePayment(double amount, User user) {
        return paymentStrategy.pay(amount, user);
    }

    // Optional: change strategy at runtime
    public void setPaymentStrategy(PaymentStrategy paymentStrategy) {
        this.paymentStrategy = paymentStrategy;
    }
}

class BookingService {
    private final SeatLockService seatLockService;

    public BookingService() {
        this.seatLockService = new SeatLockService();
    }

    /**
     * Step 1: Lock seats and create provisional booking
     */
    public Booking bookSeats(User user, Show show, List<Seat> seats) {
        boolean locked = seatLockService.lockSeats(show, seats, user);
        if (!locked) {
            System.out.println("Seat locking failed for user: " + user.getName());
            return null;
        }

        Booking booking =
            Booking.builder()
                    .id(UUID.randomUUID().toString())
                    .user(user)
                    .show(show)
                    .seats(seats)
                    .status(BookingStatus.CREATED)
                    .createdAt(LocalDateTime.now())
                    .build();


        System.out.println("Seats locked and provisional booking created for user: " + user.getName());
        return booking;
    }

    /**
     * Step 2: Confirm payment and finalize booking
     */
    public Booking confirmPayment(Booking booking, PaymentStrategy paymentStrategy) {
        if (booking == null) {
            System.out.println("Invalid booking.");
            return null;
        }

        PaymentService paymentService = new PaymentService(paymentStrategy);
        Payment payment = paymentService.makePayment(booking.getTotalAmount(), booking.getUser());

        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            booking.setPayment(payment);
            booking.setStatus(BookingStatus.CONFIRMED);
            for (Seat seat : booking.getSeats()) {
                seat.setSeatStatus(SeatStatus.BOOKED);
            }
            seatLockService.releaseSeats(booking.getShow(), booking.getSeats(), booking.getUser());
            System.out.println("Booking CONFIRMED for user: " + booking.getUser().getName());
        } else {
            booking.setStatus(BookingStatus.CANCELLED);
            seatLockService.releaseSeats(booking.getShow(), booking.getSeats(), booking.getUser());
            System.out.println("Booking FAILED for user: " + booking.getUser().getName());
        }

        return booking;
    }

    public Ticket getTicket(Booking booking) {
        return Ticket.builder()
                .id(booking.getId())
                .movie(booking.getShow().getMovie().getTitle())
                .auditorium(booking.getShow().getAuditorium().getName())
                .startTime(booking.getShow().getStartTime())
                .seats(booking.getSeats().stream().map(Seat::getSeatNumber).toList())
                .build();

    }
}
