package library.strategy;

import library.model.Book;
import java.util.List;
import java.util.stream.Collectors;

/** Search by author (case-insensitive, partial match). */
public class AuthorSearchStrategy implements SearchStrategy {
    @Override
    public List<Book> search(List<Book> books, String query) {
        String q = query.toLowerCase();
        return books.stream()
                .filter(b -> b.getAuthor().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }
}
