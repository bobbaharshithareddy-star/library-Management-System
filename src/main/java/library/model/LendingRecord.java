package library.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents a single lending transaction — checkout and optional return.
 */
public class LendingRecord {

    private final String recordId;
    private final Book book;
    private final Patron patron;
    private final LocalDate checkoutDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private String branchId;

    public LendingRecord(String recordId, Book book, Patron patron,
                         LocalDate checkoutDate, LocalDate dueDate, String branchId) {
        this.recordId = Objects.requireNonNull(recordId);
        this.book = Objects.requireNonNull(book);
        this.patron = Objects.requireNonNull(patron);
        this.checkoutDate = Objects.requireNonNull(checkoutDate);
        this.dueDate = Objects.requireNonNull(dueDate);
        this.branchId = branchId;
    }

    // --- Getters ---
    public String getRecordId() { return recordId; }
    public Book getBook() { return book; }
    public Patron getPatron() { return patron; }
    public LocalDate getCheckoutDate() { return checkoutDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public String getBranchId() { return branchId; }

    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public boolean isReturned() { return returnDate != null; }

    public boolean isOverdue() {
        return !isReturned() && LocalDate.now().isAfter(dueDate);
    }

    @Override
    public String toString() {
        return String.format("LendingRecord{ID='%s', Book='%s', Patron='%s', Checkout=%s, Due=%s, Returned=%s}",
                recordId, book.getTitle(), patron.getName(), checkoutDate, dueDate,
                returnDate != null ? returnDate.toString() : "Not yet");
    }
}
