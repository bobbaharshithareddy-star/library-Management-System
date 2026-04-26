package library.model;

import java.util.Objects;

/**
 * Represents a book in the library system.
 * Encapsulates all book-related attributes and provides immutable core identity fields.
 */
public class Book {

    private final String isbn;
    private String title;
    private String author;
    private int publicationYear;
    private String genre;
    private BookStatus status;
    private String branchId;

    public Book(String isbn, String title, String author, int publicationYear, String genre) {
        if (isbn == null || isbn.isBlank()) throw new IllegalArgumentException("ISBN cannot be null or blank");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Title cannot be null or blank");
        if (author == null || author.isBlank()) throw new IllegalArgumentException("Author cannot be null or blank");
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
        this.genre = genre;
        this.status = BookStatus.AVAILABLE;
    }

    // --- Getters ---
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getPublicationYear() { return publicationYear; }
    public String getGenre() { return genre; }
    public BookStatus getStatus() { return status; }
    public String getBranchId() { return branchId; }

    // --- Setters ---
    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setPublicationYear(int publicationYear) { this.publicationYear = publicationYear; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setStatus(BookStatus status) { this.status = status; }
    public void setBranchId(String branchId) { this.branchId = branchId; }

    public boolean isAvailable() { return status == BookStatus.AVAILABLE; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book)) return false;
        Book book = (Book) o;
        return Objects.equals(isbn, book.isbn);
    }

    @Override
    public int hashCode() { return Objects.hash(isbn); }

    @Override
    public String toString() {
        return String.format("Book{ISBN='%s', Title='%s', Author='%s', Year=%d, Genre='%s', Status=%s, Branch='%s'}",
                isbn, title, author, publicationYear, genre, status, branchId);
    }
}
