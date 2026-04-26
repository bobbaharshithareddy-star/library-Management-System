package library.service;

import library.exception.*;
import library.logging.LibraryLogger;
import library.model.*;
import library.observer.*;
import library.repository.LendingRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service layer for the lending process (checkout and return).
 * Coordinates between BookService, PatronService, and LendingRepository.
 * Publishes Observer events on state changes.
 */
public class LendingService {

    private static final LibraryLogger logger = LibraryLogger.getLogger(LendingService.class);
    private static final int LOAN_PERIOD_DAYS = 14;

    private final LendingRepository lendingRepository;
    private final BookService bookService;
    private final PatronService patronService;
    private final ReservationService reservationService;
    private final LibraryEventPublisher publisher;

    public LendingService(LendingRepository lendingRepository,
                          BookService bookService,
                          PatronService patronService,
                          ReservationService reservationService) {
        this.lendingRepository = lendingRepository;
        this.bookService = bookService;
        this.patronService = patronService;
        this.reservationService = reservationService;
        this.publisher = LibraryEventPublisher.getInstance();
    }

    /**
     * Check out a book to a patron.
     * @return the created LendingRecord
     */
    public LendingRecord checkoutBook(String isbn, String patronId) {
        Book book = bookService.getBookOrThrow(isbn);
        Patron patron = patronService.getPatronOrThrow(patronId);

        if (!book.isAvailable()) {
            throw new BookNotAvailableException(
                    "Book '" + book.getTitle() + "' is not available (status: " + book.getStatus() + ")");
        }

        String recordId = "LR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        LocalDate checkoutDate = LocalDate.now();
        LocalDate dueDate = checkoutDate.plusDays(LOAN_PERIOD_DAYS);

        LendingRecord record = new LendingRecord(recordId, book, patron, checkoutDate, dueDate, book.getBranchId());
        lendingRepository.save(record);
        patron.addBorrowingRecord(record);
        bookService.markCheckedOut(book);

        logger.info(String.format("Checkout: Book '%s' to Patron '%s', due %s", isbn, patronId, dueDate));
        publisher.publish(new BookEvent(BookEvent.EventType.BOOK_CHECKED_OUT, book, patron,
                String.format("'%s' checked out by %s — due %s", book.getTitle(), patron.getName(), dueDate)));

        return record;
    }

    /**
     * Return a book.
     * @return the updated LendingRecord
     */
    public LendingRecord returnBook(String isbn) {
        Book book = bookService.getBookOrThrow(isbn);
        LendingRecord record = lendingRepository.findActiveByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException("No active lending record found for ISBN: " + isbn));

        record.setReturnDate(LocalDate.now());
        lendingRepository.save(record);

        // Check for pending reservations before marking available
        Optional<String> nextPatronId = reservationService.fulfillNextReservation(isbn);
        if (nextPatronId.isPresent()) {
            book.setStatus(BookStatus.RESERVED);
        } else {
            bookService.markAvailable(book);
        }

        logger.info(String.format("Return: Book '%s' returned by Patron '%s'",
                isbn, record.getPatron().getPatronId()));
        publisher.publish(new BookEvent(BookEvent.EventType.BOOK_RETURNED, book, record.getPatron(),
                String.format("'%s' returned by %s", book.getTitle(), record.getPatron().getName())));

        return record;
    }

    public List<LendingRecord> getPatronHistory(String patronId) {
        patronService.getPatronOrThrow(patronId); // validates existence
        return lendingRepository.findByPatronId(patronId);
    }

    public List<LendingRecord> getAllLendingRecords() {
        return lendingRepository.findAll();
    }

    public Optional<LendingRecord> getActiveLending(String isbn) {
        return lendingRepository.findActiveByIsbn(isbn);
    }

    public List<LendingRecord> getOverdueRecords() {
        return lendingRepository.findAll().stream()
                .filter(LendingRecord::isOverdue)
                .collect(java.util.stream.Collectors.toList());
    }
}
