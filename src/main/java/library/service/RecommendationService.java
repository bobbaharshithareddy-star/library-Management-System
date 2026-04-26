package library.service;

import library.logging.LibraryLogger;
import library.model.*;
import library.repository.BookRepository;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Generates personalised book recommendations based on:
 * 1. Patron's top genres (primary signal)
 * 2. Authors the patron has read before (secondary signal)
 * 3. Collaborative filtering: books liked by patrons who share top genres
 *
 * Uses a weighted scoring approach so recommendations are ranked meaningfully.
 */
public class RecommendationService {

    private static final LibraryLogger logger = LibraryLogger.getLogger(RecommendationService.class);

    private final BookRepository bookRepository;
    private final PatronService patronService;

    public RecommendationService(BookRepository bookRepository, PatronService patronService) {
        this.bookRepository = bookRepository;
        this.patronService = patronService;
    }

    /**
     * Return up to {@code limit} recommended books for the given patron.
     * Books the patron has already borrowed are excluded.
     */
    public List<Book> getRecommendations(String patronId, int limit) {
        Patron patron = patronService.getPatronOrThrow(patronId);

        // Books already read
        Set<String> alreadyRead = patron.getBorrowingHistory().stream()
                .map(r -> r.getBook().getIsbn())
                .collect(Collectors.toSet());

        List<String> topGenres = patron.getTopGenres(3);
        Set<String> readAuthors = patron.getBorrowingHistory().stream()
                .map(r -> r.getBook().getAuthor())
                .collect(Collectors.toSet());

        // Collaborative: patrons with overlapping genres
        Set<String> collaborativeIsbns = getCollaborativeIsbns(patron, topGenres, alreadyRead);

        // Score every unread book
        Map<Book, Integer> scores = new LinkedHashMap<>();
        for (Book book : bookRepository.findAll()) {
            if (alreadyRead.contains(book.getIsbn())) continue;
            int score = 0;

            // +3 for each genre match
            if (topGenres.contains(book.getGenre())) score += 3;

            // +2 for a favourite author
            if (readAuthors.contains(book.getAuthor())) score += 2;

            // +1 for collaborative signal
            if (collaborativeIsbns.contains(book.getIsbn())) score += 1;

            if (score > 0) scores.put(book, score);
        }

        List<Book> recommendations = scores.entrySet().stream()
                .sorted(Map.Entry.<Book, Integer>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        logger.info(String.format("Generated %d recommendations for patron %s", recommendations.size(), patronId));
        return recommendations;
    }

    /** Simple collaborative filter: find ISBNs borrowed by other patrons with overlapping genres. */
    private Set<String> getCollaborativeIsbns(Patron target, List<String> topGenres, Set<String> alreadyRead) {
        Set<String> result = new HashSet<>();
        for (Patron other : patronService.getAllPatrons()) {
            if (other.getPatronId().equals(target.getPatronId())) continue;
            List<String> sharedGenres = new ArrayList<>(other.getTopGenres(3));
            sharedGenres.retainAll(topGenres);
            if (!sharedGenres.isEmpty()) {
                for (LendingRecord r : other.getBorrowingHistory()) {
                    if (!alreadyRead.contains(r.getBook().getIsbn())) {
                        result.add(r.getBook().getIsbn());
                    }
                }
            }
        }
        return result;
    }
}
