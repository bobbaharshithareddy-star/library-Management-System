package library.util;

import library.model.*;
import java.util.List;

/**
 * Utility class for console display helpers.
 */
public class DisplayUtil {

    private DisplayUtil() {}

    public static void printSeparator() {
        System.out.println("─".repeat(70));
    }

    public static void printHeader(String title) {
        printSeparator();
        System.out.printf("  %s%n", title);
        printSeparator();
    }

    public static void printBook(Book book) {
        System.out.printf("  %-14s %-30s %-22s %d  [%s]%n",
                book.getIsbn(), truncate(book.getTitle(), 28),
                truncate(book.getAuthor(), 20),
                book.getPublicationYear(), book.getStatus());
    }

    public static void printPatron(Patron patron) {
        System.out.printf("  %-12s %-20s %-25s %s%n",
                patron.getPatronId(), truncate(patron.getName(), 18),
                patron.getEmail(), patron.getPhone());
    }

    public static void printLendingRecord(LendingRecord r) {
        System.out.printf("  %-12s %-25s %-12s Checkout:%-11s Due:%-11s Returned:%s%n",
                r.getRecordId(), truncate(r.getBook().getTitle(), 23),
                r.getPatron().getName().split(" ")[0],
                r.getCheckoutDate(), r.getDueDate(),
                r.getReturnDate() != null ? r.getReturnDate() : "Pending");
    }

    public static void printBooks(List<Book> books) {
        if (books.isEmpty()) { System.out.println("  (no books found)"); return; }
        System.out.printf("  %-14s %-30s %-22s %-6s %s%n",
                "ISBN", "Title", "Author", "Year", "Status");
        printSeparator();
        books.forEach(DisplayUtil::printBook);
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
