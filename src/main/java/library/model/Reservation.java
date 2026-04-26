package library.model;

import java.time.LocalDate;

/**
 * Represents a patron's reservation for a currently checked-out book.
 */
public class Reservation {

    public enum ReservationStatus { PENDING, NOTIFIED, FULFILLED, CANCELLED }

    private final String reservationId;
    private final String isbn;
    private final String patronId;
    private final LocalDate reservationDate;
    private ReservationStatus status;

    public Reservation(String reservationId, String isbn, String patronId, LocalDate reservationDate) {
        this.reservationId = reservationId;
        this.isbn = isbn;
        this.patronId = patronId;
        this.reservationDate = reservationDate;
        this.status = ReservationStatus.PENDING;
    }

    public String getReservationId() { return reservationId; }
    public String getIsbn() { return isbn; }
    public String getPatronId() { return patronId; }
    public LocalDate getReservationDate() { return reservationDate; }
    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("Reservation{ID='%s', ISBN='%s', PatronID='%s', Date=%s, Status=%s}",
                reservationId, isbn, patronId, reservationDate, status);
    }
}
