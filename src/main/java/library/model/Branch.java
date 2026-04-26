package library.model;

import java.util.*;

/**
 * Represents a library branch location.
 * Each branch maintains its own inventory.
 */
public class Branch {

    private final String branchId;
    private String name;
    private String address;
    private final Map<String, Book> inventory; // ISBN -> Book

    public Branch(String branchId, String name, String address) {
        if (branchId == null || branchId.isBlank()) throw new IllegalArgumentException("Branch ID cannot be blank");
        this.branchId = branchId;
        this.name = name;
        this.address = address;
        this.inventory = new HashMap<>();
    }

    public String getBranchId() { return branchId; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public Map<String, Book> getInventory() { return Collections.unmodifiableMap(inventory); }

    public void setName(String name) { this.name = name; }
    public void setAddress(String address) { this.address = address; }

    public void addBook(Book book) {
        inventory.put(book.getIsbn(), book);
        book.setBranchId(branchId);
    }

    public boolean removeBook(String isbn) {
        return inventory.remove(isbn) != null;
    }

    public Optional<Book> findBook(String isbn) {
        return Optional.ofNullable(inventory.get(isbn));
    }

    public boolean hasBook(String isbn) {
        return inventory.containsKey(isbn);
    }

    public List<Book> getAvailableBooks() {
        List<Book> available = new ArrayList<>();
        for (Book b : inventory.values()) {
            if (b.isAvailable()) available.add(b);
        }
        return available;
    }

    @Override
    public String toString() {
        return String.format("Branch{ID='%s', Name='%s', Address='%s', Books=%d}",
                branchId, name, address, inventory.size());
    }
}
