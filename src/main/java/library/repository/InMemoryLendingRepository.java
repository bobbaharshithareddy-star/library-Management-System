package library.repository;

import library.model.LendingRecord;
import java.util.*;
import java.util.stream.Collectors;

public class InMemoryLendingRepository implements LendingRepository {

    private final Map<String, LendingRecord> store = new HashMap<>();

    @Override
    public void save(LendingRecord record) { store.put(record.getRecordId(), record); }

    @Override
    public Optional<LendingRecord> findById(String recordId) { return Optional.ofNullable(store.get(recordId)); }

    @Override
    public List<LendingRecord> findAll() { return new ArrayList<>(store.values()); }

    @Override
    public List<LendingRecord> findByPatronId(String patronId) {
        return store.values().stream()
                .filter(r -> r.getPatron().getPatronId().equals(patronId))
                .collect(Collectors.toList());
    }

    @Override
    public List<LendingRecord> findByIsbn(String isbn) {
        return store.values().stream()
                .filter(r -> r.getBook().getIsbn().equals(isbn))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<LendingRecord> findActiveByIsbn(String isbn) {
        return store.values().stream()
                .filter(r -> r.getBook().getIsbn().equals(isbn) && !r.isReturned())
                .findFirst();
    }
}
