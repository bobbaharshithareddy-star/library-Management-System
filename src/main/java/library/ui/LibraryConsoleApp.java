package library.ui;

import library.exception.*;
import library.factory.*;
import library.model.*;
import library.observer.*;
import library.repository.*;
import library.service.*;
import library.util.DisplayUtil;

import java.util.*;

/**
 * Console-based entry point for the Library Management System.
 * Wires all services together (Composition Root) and drives the interactive menu.
 */
public class LibraryConsoleApp {

    // ── Services ──────────────────────────────────────────────────────────
    private final BookService bookService;
    private final PatronService patronService;
    private final ReservationService reservationService;
    private final LendingService lendingService;
    private final BranchService branchService;
    private final RecommendationService recommendationService;

    private final Scanner scanner = new Scanner(System.in);

    // ── Bootstrap ─────────────────────────────────────────────────────────
    public LibraryConsoleApp() {
        // Repositories
        InMemoryBookRepository bookRepo = new InMemoryBookRepository();
        InMemoryPatronRepository patronRepo = new InMemoryPatronRepository();
        InMemoryLendingRepository lendingRepo = new InMemoryLendingRepository();

        // Services
        bookService = new BookService(bookRepo);
        patronService = new PatronService(patronRepo);
        reservationService = new ReservationService();
        lendingService = new LendingService(lendingRepo, bookService, patronService, reservationService);
        branchService = new BranchService();
        recommendationService = new RecommendationService(bookRepo, patronService);

        // Observer: console notification
        LibraryEventPublisher.getInstance().subscribe(new ConsoleNotificationObserver());

        seedData();
    }

    // ── Entry point ───────────────────────────────────────────────────────
    public static void main(String[] args) {
        new LibraryConsoleApp().run();
    }

    private void run() {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║    Library Management System  v1.0       ║");
        System.out.println("╚══════════════════════════════════════════╝\n");

        while (true) {
            printMainMenu();
            String choice = prompt("Select option").trim();
            try {
                switch (choice) {
                    case "1" -> bookMenu();
                    case "2" -> patronMenu();
                    case "3" -> lendingMenu();
                    case "4" -> inventoryMenu();
                    case "5" -> branchMenu();
                    case "6" -> reservationMenu();
                    case "7" -> recommendationMenu();
                    case "0" -> { System.out.println("Goodbye!"); return; }
                    default -> System.out.println("  Invalid option.");
                }
            } catch (BookNotFoundException | PatronNotFoundException |
                     BookNotAvailableException | BranchNotFoundException e) {
                System.out.println("  ✗ Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("  ✗ Unexpected error: " + e.getMessage());
            }
        }
    }

    // ── Menus ─────────────────────────────────────────────────────────────

    private void printMainMenu() {
        System.out.println("\n┌─ MAIN MENU ─────────────────────────────┐");
        System.out.println("│  1. Book Management                      │");
        System.out.println("│  2. Patron Management                    │");
        System.out.println("│  3. Lending (Checkout / Return)          │");
        System.out.println("│  4. Inventory                            │");
        System.out.println("│  5. Branch Management                    │");
        System.out.println("│  6. Reservations                         │");
        System.out.println("│  7. Recommendations                      │");
        System.out.println("│  0. Exit                                 │");
        System.out.println("└──────────────────────────────────────────┘");
    }

    // ── Book Menu ─────────────────────────────────────────────────────────

    private void bookMenu() {
        boolean back = false;
        while (!back) {
            DisplayUtil.printHeader("BOOK MANAGEMENT");
            System.out.println("  1. Add book          2. Remove book");
            System.out.println("  3. Update book       4. Search by title");
            System.out.println("  5. Search by author  6. Search by ISBN");
            System.out.println("  7. List all books    0. Back");
            String c = prompt("Option");
            switch (c) {
                case "1" -> addBook();
                case "2" -> removeBook();
                case "3" -> updateBook();
                case "4" -> searchBooks("title");
                case "5" -> searchBooks("author");
                case "6" -> searchBooks("isbn");
                case "7" -> listAllBooks();
                case "0" -> back = true;
                default -> System.out.println("  Invalid option.");
            }
        }
    }

    private void addBook() {
        String isbn = prompt("ISBN");
        String title = prompt("Title");
        String author = prompt("Author");
        int year = parseInt(prompt("Publication year"), 0);
        String genre = prompt("Genre");
        Book book = BookFactory.createBook(isbn, title, author, year, genre);
        bookService.addBook(book);
        // Also add to default branch if one exists
        branchService.getAllBranches().stream().findFirst()
                .ifPresent(b -> { if (!b.hasBook(isbn)) b.addBook(book); });
        System.out.println("  ✓ Book added: " + book.getTitle());
    }

    private void removeBook() {
        String isbn = prompt("ISBN to remove");
        boolean removed = bookService.removeBook(isbn);
        System.out.println(removed ? "  ✓ Book removed." : "  ✗ Book not found.");
    }

    private void updateBook() {
        String isbn = prompt("ISBN to update");
        System.out.println("  (Press Enter to keep existing value)");
        String title = prompt("New title");
        String author = prompt("New author");
        String yearStr = prompt("New publication year");
        String genre = prompt("New genre");
        int year = yearStr.isBlank() ? 0 : parseInt(yearStr, 0);
        Book updated = bookService.updateBook(isbn, title, author, year, genre);
        System.out.println("  ✓ Updated: " + updated);
    }

    private void searchBooks(String by) {
        String query = prompt("Search query (" + by + ")");
        List<Book> results = switch (by) {
            case "title" -> bookService.searchByTitle(query);
            case "author" -> bookService.searchByAuthor(query);
            default -> bookService.searchByIsbn(query);
        };
        DisplayUtil.printHeader("SEARCH RESULTS (" + results.size() + " found)");
        DisplayUtil.printBooks(results);
    }

    private void listAllBooks() {
        DisplayUtil.printHeader("ALL BOOKS");
        DisplayUtil.printBooks(bookService.getAllBooks());
    }

    // ── Patron Menu ───────────────────────────────────────────────────────

    private void patronMenu() {
        boolean back = false;
        while (!back) {
            DisplayUtil.printHeader("PATRON MANAGEMENT");
            System.out.println("  1. Add patron        2. Update patron");
            System.out.println("  3. List all patrons  4. View borrowing history");
            System.out.println("  0. Back");
            String c = prompt("Option");
            switch (c) {
                case "1" -> addPatron();
                case "2" -> updatePatron();
                case "3" -> listAllPatrons();
                case "4" -> viewHistory();
                case "0" -> back = true;
                default -> System.out.println("  Invalid option.");
            }
        }
    }

    private void addPatron() {
        String name = prompt("Name");
        String email = prompt("Email");
        String phone = prompt("Phone");
        Patron patron = PatronFactory.createPatron(name, email, phone);
        patronService.addPatron(patron);
        System.out.println("  ✓ Patron added. ID: " + patron.getPatronId());
    }

    private void updatePatron() {
        String id = prompt("Patron ID");
        System.out.println("  (Press Enter to keep existing value)");
        String name = prompt("New name");
        String email = prompt("New email");
        String phone = prompt("New phone");
        Patron p = patronService.updatePatron(id, name, email, phone);
        System.out.println("  ✓ Updated: " + p);
    }

    private void listAllPatrons() {
        List<Patron> patrons = patronService.getAllPatrons();
        DisplayUtil.printHeader("ALL PATRONS (" + patrons.size() + ")");
        System.out.printf("  %-12s %-20s %-25s %s%n", "ID", "Name", "Email", "Phone");
        DisplayUtil.printSeparator();
        patrons.forEach(DisplayUtil::printPatron);
    }

    private void viewHistory() {
        String id = prompt("Patron ID");
        List<LendingRecord> records = lendingService.getPatronHistory(id);
        Patron p = patronService.getPatronOrThrow(id);
        DisplayUtil.printHeader("BORROWING HISTORY — " + p.getName());
        if (records.isEmpty()) { System.out.println("  (no history)"); return; }
        records.forEach(DisplayUtil::printLendingRecord);
    }

    // ── Lending Menu ──────────────────────────────────────────────────────

    private void lendingMenu() {
        boolean back = false;
        while (!back) {
            DisplayUtil.printHeader("LENDING");
            System.out.println("  1. Checkout book     2. Return book");
            System.out.println("  3. View all records  4. View overdue");
            System.out.println("  0. Back");
            String c = prompt("Option");
            switch (c) {
                case "1" -> checkout();
                case "2" -> returnBook();
                case "3" -> viewAllRecords();
                case "4" -> viewOverdue();
                case "0" -> back = true;
                default -> System.out.println("  Invalid option.");
            }
        }
    }

    private void checkout() {
        String isbn = prompt("Book ISBN");
        String patronId = prompt("Patron ID");
        LendingRecord r = lendingService.checkoutBook(isbn, patronId);
        System.out.printf("  ✓ Checked out. Record: %s  Due: %s%n", r.getRecordId(), r.getDueDate());
    }

    private void returnBook() {
        String isbn = prompt("Book ISBN to return");
        LendingRecord r = lendingService.returnBook(isbn);
        System.out.printf("  ✓ Returned '%s'. Record: %s%n", r.getBook().getTitle(), r.getRecordId());
    }

    private void viewAllRecords() {
        List<LendingRecord> all = lendingService.getAllLendingRecords();
        DisplayUtil.printHeader("ALL LENDING RECORDS (" + all.size() + ")");
        all.forEach(DisplayUtil::printLendingRecord);
    }

    private void viewOverdue() {
        List<LendingRecord> overdue = lendingService.getOverdueRecords();
        DisplayUtil.printHeader("OVERDUE BOOKS (" + overdue.size() + ")");
        if (overdue.isEmpty()) System.out.println("  No overdue books.");
        else overdue.forEach(DisplayUtil::printLendingRecord);
    }

    // ── Inventory Menu ────────────────────────────────────────────────────

    private void inventoryMenu() {
        List<Book> all = bookService.getAllBooks();
        long available = all.stream().filter(Book::isAvailable).count();
        long checkedOut = all.stream().filter(b -> b.getStatus() == BookStatus.CHECKED_OUT).count();
        long reserved = all.stream().filter(b -> b.getStatus() == BookStatus.RESERVED).count();

        DisplayUtil.printHeader("INVENTORY SUMMARY");
        System.out.printf("  Total books   : %d%n", all.size());
        System.out.printf("  Available     : %d%n", available);
        System.out.printf("  Checked out   : %d%n", checkedOut);
        System.out.printf("  Reserved      : %d%n", reserved);
        System.out.println();
        System.out.println("  Show full list? (y/n)");
        if (prompt("").equalsIgnoreCase("y")) DisplayUtil.printBooks(all);
    }

    // ── Branch Menu ───────────────────────────────────────────────────────

    private void branchMenu() {
        boolean back = false;
        while (!back) {
            DisplayUtil.printHeader("BRANCH MANAGEMENT");
            System.out.println("  1. Add branch        2. List branches");
            System.out.println("  3. View branch books 4. Transfer book");
            System.out.println("  0. Back");
            String c = prompt("Option");
            switch (c) {
                case "1" -> addBranch();
                case "2" -> listBranches();
                case "3" -> viewBranchBooks();
                case "4" -> transferBook();
                case "0" -> back = true;
                default -> System.out.println("  Invalid option.");
            }
        }
    }

    private void addBranch() {
        String id = prompt("Branch ID");
        String name = prompt("Branch name");
        String address = prompt("Address");
        Branch b = branchService.addBranch(id, name, address);
        System.out.println("  ✓ Branch added: " + b);
    }

    private void listBranches() {
        DisplayUtil.printHeader("BRANCHES");
        branchService.getAllBranches().forEach(b -> System.out.println("  " + b));
    }

    private void viewBranchBooks() {
        String id = prompt("Branch ID");
        List<Book> books = branchService.getBooksAtBranch(id);
        DisplayUtil.printHeader("BOOKS AT BRANCH: " + id);
        DisplayUtil.printBooks(books);
    }

    private void transferBook() {
        String isbn = prompt("Book ISBN");
        String from = prompt("From branch ID");
        String to = prompt("To branch ID");
        branchService.transferBook(isbn, from, to);
        System.out.println("  ✓ Book transferred.");
    }

    // ── Reservation Menu ──────────────────────────────────────────────────

    private void reservationMenu() {
        boolean back = false;
        while (!back) {
            DisplayUtil.printHeader("RESERVATIONS");
            System.out.println("  1. Reserve a book    2. Cancel reservation");
            System.out.println("  3. My reservations   4. All reservations");
            System.out.println("  0. Back");
            String c = prompt("Option");
            switch (c) {
                case "1" -> reserveBook();
                case "2" -> cancelReservation();
                case "3" -> myReservations();
                case "4" -> allReservations();
                case "0" -> back = true;
                default -> System.out.println("  Invalid option.");
            }
        }
    }

    private void reserveBook() {
        String isbn = prompt("Book ISBN to reserve");
        String patronId = prompt("Your Patron ID");
        Patron patron = patronService.getPatronOrThrow(patronId);
        Reservation res = reservationService.reserveBook(isbn, patron);
        System.out.println("  ✓ Reserved. Reservation ID: " + res.getReservationId());
    }

    private void cancelReservation() {
        String resId = prompt("Reservation ID to cancel");
        boolean ok = reservationService.cancelReservation(resId);
        System.out.println(ok ? "  ✓ Cancelled." : "  ✗ Reservation not found.");
    }

    private void myReservations() {
        String patronId = prompt("Patron ID");
        List<Reservation> res = reservationService.getReservationsForPatron(patronId);
        DisplayUtil.printHeader("RESERVATIONS FOR " + patronId);
        if (res.isEmpty()) System.out.println("  (none)");
        else res.forEach(r -> System.out.println("  " + r));
    }

    private void allReservations() {
        DisplayUtil.printHeader("ALL RESERVATIONS");
        reservationService.getAllReservations().forEach(r -> System.out.println("  " + r));
    }

    // ── Recommendation Menu ───────────────────────────────────────────────

    private void recommendationMenu() {
        String patronId = prompt("Patron ID for recommendations");
        String limitStr = prompt("How many recommendations? (default 5)");
        int limit = limitStr.isBlank() ? 5 : parseInt(limitStr, 5);
        List<Book> recs = recommendationService.getRecommendations(patronId, limit);
        DisplayUtil.printHeader("RECOMMENDATIONS FOR " + patronId);
        if (recs.isEmpty()) System.out.println("  No recommendations yet (borrow some books first!)");
        else DisplayUtil.printBooks(recs);
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private String prompt(String label) {
        System.out.print("  " + label + (label.isBlank() ? "" : ": "));
        return scanner.nextLine().trim();
    }

    private int parseInt(String s, int fallback) {
        try { return Integer.parseInt(s.trim()); }
        catch (NumberFormatException e) { return fallback; }
    }

    // ── Seed data ─────────────────────────────────────────────────────────

    private void seedData() {
        // Branches
        branchService.addBranch("B01", "Central Library", "1 High Street, Luton");
        branchService.addBranch("B02", "North Branch", "45 Park Road, Luton");

        // Books
        Book b1 = BookFactory.createBook("978-0-06-112008-4", "To Kill a Mockingbird", "Harper Lee", 1960, "Fiction");
        Book b2 = BookFactory.createBook("978-0-7432-7356-5", "1984", "George Orwell", 1949, "Dystopian");
        Book b3 = BookFactory.createBook("978-0-14-028329-7", "Of Mice and Men", "John Steinbeck", 1937, "Fiction");
        Book b4 = BookFactory.createBook("978-0-06-093546-9", "To Have and Have Not", "Ernest Hemingway", 1937, "Fiction");
        Book b5 = BookFactory.createBook("978-0-14-303943-3", "Animal Farm", "George Orwell", 1945, "Dystopian");
        Book b6 = BookFactory.createBook("978-0-385-33348-1", "The Hobbit", "J.R.R. Tolkien", 1937, "Fantasy");
        Book b7 = BookFactory.createBook("978-0-06-112241-5", "Brave New World", "Aldous Huxley", 1932, "Dystopian");
        Book b8 = BookFactory.createBook("978-0-7432-7357-2", "The Great Gatsby", "F. Scott Fitzgerald", 1925, "Fiction");

        for (Book b : List.of(b1, b2, b3, b4, b5, b6)) bookService.addBook(b);
        for (Book b : List.of(b7, b8)) bookService.addBook(b);

        branchService.addBookToBranch("B01", b1);
        branchService.addBookToBranch("B01", b2);
        branchService.addBookToBranch("B01", b3);
        branchService.addBookToBranch("B01", b4);
        branchService.addBookToBranch("B02", b5);
        branchService.addBookToBranch("B02", b6);
        branchService.addBookToBranch("B01", b7);
        branchService.addBookToBranch("B01", b8);

        // Patrons
        Patron p1 = PatronFactory.createPatron("P001", "Alice Johnson", "alice@email.com", "07700111222");
        Patron p2 = PatronFactory.createPatron("P002", "Bob Smith", "bob@email.com", "07700333444");
        Patron p3 = PatronFactory.createPatron("P003", "Carol White", "carol@email.com", "07700555666");
        patronService.addPatron(p1);
        patronService.addPatron(p2);
        patronService.addPatron(p3);

        System.out.println("  ✓ Sample data loaded (2 branches, 8 books, 3 patrons).\n");
    }
}
