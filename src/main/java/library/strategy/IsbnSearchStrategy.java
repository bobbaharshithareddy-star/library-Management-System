package library.strategy;

import library.model.Book;
import java.util.List;
import java.util.stream.Collectors;

/** Search by ISBN (exact or partial match). */
public class IsbnSearchStrategy implements SearchStrategy {
    @Override
    public List<Book> search(List<Book> books, String query) {
        return books.stream()
                .filter(b -> b.getIsbn().contains(query))
                .collect(Collectors.toList());
    }
}
