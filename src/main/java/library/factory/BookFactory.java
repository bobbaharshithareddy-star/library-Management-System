package library.factory;

import library.model.Book;

/**
 * Factory for creating Book instances.
 * Implements the Factory Method design pattern — centralises object creation
 * and can be extended to create specialised Book subtypes.
 */
public class BookFactory {

    private BookFactory() {} // prevent instantiation

    /**
     * Create a standard book with all required fields.
     */
    public static Book createBook(String isbn, String title, String author,
                                  int publicationYear, String genre) {
        return new Book(isbn, title, author, publicationYear, genre);
    }

    /**
     * Create a book using a simplified "quick" form (no genre).
     */
    public static Book createBook(String isbn, String title, String author, int publicationYear) {
        return new Book(isbn, title, author, publicationYear, "General");
    }
}
