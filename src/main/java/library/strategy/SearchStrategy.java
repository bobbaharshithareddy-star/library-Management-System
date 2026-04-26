package library.strategy;

import library.model.Book;
import java.util.List;

/**
 * Strategy interface for book search algorithms.
 * Implements the Strategy design pattern — search behaviour is interchangeable
 * without altering the BookRepository.
 */
public interface SearchStrategy {
    /**
     * Search within the given collection.
     * @param books     full book collection to search in
     * @param query     the search term
     * @return matching books
     */
    List<Book> search(List<Book> books, String query);
}
