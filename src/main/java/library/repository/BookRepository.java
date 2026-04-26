package library.repository;

import library.model.Book;
import java.util.List;
import java.util.Optional;

/**
 * Repository contract for Book persistence.
 * Follows the Repository pattern and Dependency Inversion Principle.
 */
public interface BookRepository {
    void save(Book book);
    Optional<Book> findByIsbn(String isbn);
    List<Book> findAll();
    boolean delete(String isbn);
    List<Book> findByTitle(String title);
    List<Book> findByAuthor(String author);
}
