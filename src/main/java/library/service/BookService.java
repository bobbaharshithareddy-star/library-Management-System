package library.service;

import library.exception.BookNotFoundException;
import library.logging.LibraryLogger;
import library.model.Book;
import library.observer.*;
import library.repository.BookRepository;
import library.strategy.*;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for book management operations.
 * Delegates persistence to BookRepository and search to pluggable SearchStrategy.
 * Publishes events via LibraryEventPublisher (Observer pattern).
 */
public class BookService {

    private static final LibraryLogger logger = LibraryLogger.getLogger(BookService.class);

    private final BookRepository bookRepository;
    private final LibraryEventPublisher publisher;

    // Strategy pattern: default strategies
    private SearchStrategy titleStrategy = new TitleSearchStrategy();
    private SearchStrategy authorStrategy = new AuthorSearchStrategy();
    private SearchStrategy isbnStrategy = new IsbnSearchStrategy();

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
        this.publisher = LibraryEventPublisher.getInstance();
    }

    // ---- Allow injecting custom strategies (OCP) ----
    public void setTitleStrategy(SearchStrategy s) { this.titleStrategy = s; }
    public void setAuthorStrategy(SearchStrategy s) { this.authorStrategy = s; }
    public void setIsbnStrategy(SearchStrategy s) { this.isbnStrategy = s; }

    /** Add a new book to the system. */
    public void addBook(Book book) {
        bookRepository.save(book);
        logger.info("Book added: " + book.getIsbn() + " - " + book.getTitle());
        publisher.publish(new BookEvent(BookEvent.EventType.BOOK_ADDED, book, null,
                "Book added to inventory: " + book.getTitle()));
    }

    /** Remove a book by ISBN. */
    public boolean removeBook(String isbn) {
        Optional<Book> book = bookRepository.findByIsbn(isbn);
        if (book.isEmpty()) {
            logger.warn("Remove failed — book not found: " + isbn);
            return false;
        }
        boolean removed = bookRepository.delete(isbn);
        if (removed) logger.info("Book removed: " + isbn);
        return removed;
    }

    /** Update mutable fields of an existing book. */
    public Book updateBook(String isbn, String newTitle, String newAuthor,
                           int newYear, String newGenre) {
        Book book = getBookOrThrow(isbn);
        if (newTitle != null && !newTitle.isBlank()) book.setTitle(newTitle);
        if (newAuthor != null && !newAuthor.isBlank()) book.setAuthor(newAuthor);
        if (newYear > 0) book.setPublicationYear(newYear);
        if (newGenre != null && !newGenre.isBlank()) book.setGenre(newGenre);
        bookRepository.save(book);
        logger.info("Book updated: " + isbn);
        return book;
    }

    /** Find a book by ISBN; throws if absent. */
    public Book getBookOrThrow(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException("Book not found with ISBN: " + isbn));
    }

    public Optional<Book> findByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn);
    }

    public List<Book> searchByTitle(String title) {
        return titleStrategy.search(bookRepository.findAll(), title);
    }

    public List<Book> searchByAuthor(String author) {
        return authorStrategy.search(bookRepository.findAll(), author);
    }

    public List<Book> searchByIsbn(String isbn) {
        return isbnStrategy.search(bookRepository.findAll(), isbn);
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    /** Internal: mark a book as checked out. */
    public void markCheckedOut(Book book) {
        book.setStatus(library.model.BookStatus.CHECKED_OUT);
        bookRepository.save(book);
    }

    /** Internal: mark a book as available again. */
    public void markAvailable(Book book) {
        book.setStatus(library.model.BookStatus.AVAILABLE);
        bookRepository.save(book);
    }
}
