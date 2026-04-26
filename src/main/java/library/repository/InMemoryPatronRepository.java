package library.repository;

import library.model.Patron;
import java.util.*;

public class InMemoryPatronRepository implements PatronRepository {

    private final Map<String, Patron> store = new HashMap<>();

    @Override
    public void save(Patron patron) { store.put(patron.getPatronId(), patron); }

    @Override
    public Optional<Patron> findById(String patronId) { return Optional.ofNullable(store.get(patronId)); }

    @Override
    public List<Patron> findAll() { return new ArrayList<>(store.values()); }

    @Override
    public boolean delete(String patronId) { return store.remove(patronId) != null; }
}
