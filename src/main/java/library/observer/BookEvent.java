package library.observer;

import library.model.Book;
import library.model.Patron;

/**
 * Represents an event that can occur on a book in the library system.
 * Part of the Observer design pattern.
 */
public class BookEvent {

    public enum EventType {
        BOOK_RETURNED,
        BOOK_CHECKED_OUT,
        BOOK_ADDED,
        BOOK_TRANSFERRED,
        RESERVATION_NOTIFIED
    }

    private final EventType type;
    private final Book book;
    private final Patron patron; // may be null for non-patron events
    private final String message;

    public BookEvent(EventType type, Book book, Patron patron, String message) {
        this.type = type;
        this.book = book;
        this.patron = patron;
        this.message = message;
    }

    public EventType getType() { return type; }
    public Book getBook() { return book; }
    public Patron getPatron() { return patron; }
    public String getMessage() { return message; }

    @Override
    public String toString() {
        return String.format("[%s] %s", type, message);
    }
}
