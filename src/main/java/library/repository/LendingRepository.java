package library.repository;

import library.model.LendingRecord;
import java.util.List;
import java.util.Optional;

public interface LendingRepository {
    void save(LendingRecord record);
    Optional<LendingRecord> findById(String recordId);
    List<LendingRecord> findAll();
    List<LendingRecord> findByPatronId(String patronId);
    List<LendingRecord> findByIsbn(String isbn);
    /** Returns active (not-yet-returned) record for a given ISBN, if any. */
    Optional<LendingRecord> findActiveByIsbn(String isbn);
}
