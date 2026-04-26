package library.repository;

import library.model.Book;
import java.util.*;
import java.util.stream.Collectors;

/**
 * In-memory implementation of BookRepository.
 * Could be swapped for a JDBC/JPA implementation without touching service code (DIP).
 */
public class InMemoryBookRepository implements BookRepository {

    private final Map<String, Book> store = new HashMap<>();

    @Override
    public void save(Book book) {
        store.put(book.getIsbn(), book);
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        return Optional.ofNullable(store.get(isbn));
    }

    @Override
    public List<Book> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public boolean delete(String isbn) {
        return store.remove(isbn) != null;
    }

    @Override
    public List<Book> findByTitle(String title) {
        String q = title.toLowerCase();
        return store.values().stream()
                .filter(b -> b.getTitle().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    @Override
    public List<Book> findByAuthor(String author) {
        String q = author.toLowerCase();
        return store.values().stream()
                .filter(b -> b.getAuthor().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }
}
