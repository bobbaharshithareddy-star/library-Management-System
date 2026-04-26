package library.service;

import library.logging.LibraryLogger;
import library.model.*;
import library.observer.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Manages book reservations and patron notification when a book becomes available.
 * Maintains a per-ISBN FIFO queue of reservations.
 */
public class ReservationService {

    private static final LibraryLogger logger = LibraryLogger.getLogger(ReservationService.class);

    // ISBN -> ordered queue of reservations (FIFO)
    private final Map<String, Deque<Reservation>> reservationQueues = new HashMap<>();
    private final Map<String, Reservation> allReservations = new HashMap<>();
    private final LibraryEventPublisher publisher;

    public ReservationService() {
        this.publisher = LibraryEventPublisher.getInstance();
    }

    /** Reserve a book for a patron. */
    public Reservation reserveBook(String isbn, Patron patron) {
        String resId = "RES-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Reservation reservation = new Reservation(resId, isbn, patron.getPatronId(), LocalDate.now());

        reservationQueues.computeIfAbsent(isbn, k -> new ArrayDeque<>()).addLast(reservation);
        allReservations.put(resId, reservation);

        logger.info(String.format("Reservation created: %s for ISBN '%s' by patron '%s'",
                resId, isbn, patron.getPatronId()));
        return reservation;
    }

    /** Cancel a reservation by ID. */
    public boolean cancelReservation(String reservationId) {
        Reservation res = allReservations.get(reservationId);
        if (res == null) return false;
        res.setStatus(Reservation.ReservationStatus.CANCELLED);
        Deque<Reservation> queue = reservationQueues.get(res.getIsbn());
        if (queue != null) queue.remove(res);
        logger.info("Reservation cancelled: " + reservationId);
        return true;
    }

    /**
     * Called by LendingService on return: notifies the next patron in the queue.
     * @return Optional patron ID of the notified patron, empty if no reservations
     */
    public Optional<String> fulfillNextReservation(String isbn) {
        Deque<Reservation> queue = reservationQueues.get(isbn);
        if (queue == null || queue.isEmpty()) return Optional.empty();

        Reservation next = queue.peekFirst();
        next.setStatus(Reservation.ReservationStatus.NOTIFIED);

        publisher.publish(new BookEvent(BookEvent.EventType.RESERVATION_NOTIFIED, null, null,
                String.format("[RESERVATION] Book ISBN '%s' is now available for patron '%s'",
                        isbn, next.getPatronId())));
        logger.info("Notified patron " + next.getPatronId() + " that ISBN " + isbn + " is available");
        return Optional.of(next.getPatronId());
    }

    /** Mark a reservation as fulfilled (patron collected the book). */
    public void markFulfilled(String reservationId) {
        Reservation res = allReservations.get(reservationId);
        if (res != null) {
            res.setStatus(Reservation.ReservationStatus.FULFILLED);
            Deque<Reservation> queue = reservationQueues.get(res.getIsbn());
            if (queue != null) queue.remove(res);
        }
    }

    public List<Reservation> getReservationsForIsbn(String isbn) {
        Deque<Reservation> queue = reservationQueues.get(isbn);
        return queue == null ? Collections.emptyList() : new ArrayList<>(queue);
    }

    public List<Reservation> getReservationsForPatron(String patronId) {
        return allReservations.values().stream()
                .filter(r -> r.getPatronId().equals(patronId))
                .filter(r -> r.getStatus() != Reservation.ReservationStatus.CANCELLED
                          && r.getStatus() != Reservation.ReservationStatus.FULFILLED)
                .collect(Collectors.toList());
    }

    public List<Reservation> getAllReservations() {
        return new ArrayList<>(allReservations.values());
    }
}
