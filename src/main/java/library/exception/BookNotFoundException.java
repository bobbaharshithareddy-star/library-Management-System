package library.exception;

/** Thrown when a book is not found in the system or a branch. */
public class BookNotFoundException extends RuntimeException {
    public BookNotFoundException(String message) { super(message); }
}
