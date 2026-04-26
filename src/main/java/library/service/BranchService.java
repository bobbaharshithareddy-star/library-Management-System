package library.service;

import library.exception.BranchNotFoundException;
import library.exception.BookNotFoundException;
import library.logging.LibraryLogger;
import library.model.*;
import library.observer.*;

import java.util.*;

/**
 * Manages multiple library branches and inter-branch book transfers.
 */
public class BranchService {

    private static final LibraryLogger logger = LibraryLogger.getLogger(BranchService.class);
    private final Map<String, Branch> branches = new HashMap<>();
    private final LibraryEventPublisher publisher;

    public BranchService() {
        this.publisher = LibraryEventPublisher.getInstance();
    }

    public Branch addBranch(String branchId, String name, String address) {
        Branch branch = new Branch(branchId, name, address);
        branches.put(branchId, branch);
        logger.info("Branch added: " + branchId + " - " + name);
        return branch;
    }

    public Branch getBranchOrThrow(String branchId) {
        return Optional.ofNullable(branches.get(branchId))
                .orElseThrow(() -> new BranchNotFoundException("Branch not found: " + branchId));
    }

    public void addBookToBranch(String branchId, Book book) {
        Branch branch = getBranchOrThrow(branchId);
        branch.addBook(book);
        logger.info("Book " + book.getIsbn() + " added to branch " + branchId);
    }

    /**
     * Transfer a book from one branch to another.
     * The book must be available (not checked out).
     */
    public void transferBook(String isbn, String fromBranchId, String toBranchId) {
        Branch from = getBranchOrThrow(fromBranchId);
        Branch to = getBranchOrThrow(toBranchId);

        Book book = from.findBook(isbn)
                .orElseThrow(() -> new BookNotFoundException(
                        "Book " + isbn + " not found in branch " + fromBranchId));

        if (!book.isAvailable()) {
            throw new IllegalStateException("Cannot transfer a book that is currently checked out.");
        }

        from.removeBook(isbn);
        book.setStatus(BookStatus.AVAILABLE);
        to.addBook(book);

        logger.info(String.format("Book %s transferred from branch %s to %s", isbn, fromBranchId, toBranchId));
        publisher.publish(new BookEvent(BookEvent.EventType.BOOK_TRANSFERRED, book, null,
                String.format("'%s' transferred from %s to %s", book.getTitle(), from.getName(), to.getName())));
    }

    public List<Branch> getAllBranches() {
        return new ArrayList<>(branches.values());
    }

    public List<Book> getBooksAtBranch(String branchId) {
        return new ArrayList<>(getBranchOrThrow(branchId).getInventory().values());
    }
}
