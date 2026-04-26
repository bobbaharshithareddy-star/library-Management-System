package library.model;

import java.util.*;

/**
 * Represents a library patron (member).
 * Tracks borrowing history and genre preferences for recommendations.
 */
public class Patron {

    private final String patronId;
    private String name;
    private String email;
    private String phone;
    private final List<LendingRecord> borrowingHistory;
    private final Map<String, Integer> genrePreferences; // genre -> borrow count

    public Patron(String patronId, String name, String email, String phone) {
        if (patronId == null || patronId.isBlank()) throw new IllegalArgumentException("Patron ID cannot be blank");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be blank");
        this.patronId = patronId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.borrowingHistory = new ArrayList<>();
        this.genrePreferences = new HashMap<>();
    }

    // --- Getters ---
    public String getPatronId() { return patronId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public List<LendingRecord> getBorrowingHistory() { return Collections.unmodifiableList(borrowingHistory); }
    public Map<String, Integer> getGenrePreferences() { return Collections.unmodifiableMap(genrePreferences); }

    // --- Setters ---
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }

    public void addBorrowingRecord(LendingRecord record) {
        borrowingHistory.add(record);
        if (record.getBook().getGenre() != null) {
            genrePreferences.merge(record.getBook().getGenre(), 1, Integer::sum);
        }
    }

    /** Returns the top N preferred genres by borrow count. */
    public List<String> getTopGenres(int n) {
        return genrePreferences.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(n)
                .map(Map.Entry::getKey)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Patron)) return false;
        Patron patron = (Patron) o;
        return Objects.equals(patronId, patron.patronId);
    }

    @Override
    public int hashCode() { return Objects.hash(patronId); }

    @Override
    public String toString() {
        return String.format("Patron{ID='%s', Name='%s', Email='%s', Phone='%s'}",
                patronId, name, email, phone);
    }
}
