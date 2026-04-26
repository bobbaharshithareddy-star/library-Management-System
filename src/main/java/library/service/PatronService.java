package library.service;

import library.exception.PatronNotFoundException;
import library.logging.LibraryLogger;
import library.model.Patron;
import library.repository.PatronRepository;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for patron management.
 */
public class PatronService {

    private static final LibraryLogger logger = LibraryLogger.getLogger(PatronService.class);
    private final PatronRepository patronRepository;

    public PatronService(PatronRepository patronRepository) {
        this.patronRepository = patronRepository;
    }

    public void addPatron(Patron patron) {
        patronRepository.save(patron);
        logger.info("Patron added: " + patron.getPatronId() + " - " + patron.getName());
    }

    public Patron updatePatron(String patronId, String newName, String newEmail, String newPhone) {
        Patron patron = getPatronOrThrow(patronId);
        if (newName != null && !newName.isBlank()) patron.setName(newName);
        if (newEmail != null && !newEmail.isBlank()) patron.setEmail(newEmail);
        if (newPhone != null && !newPhone.isBlank()) patron.setPhone(newPhone);
        patronRepository.save(patron);
        logger.info("Patron updated: " + patronId);
        return patron;
    }

    public boolean removePatron(String patronId) {
        boolean removed = patronRepository.delete(patronId);
        if (removed) logger.info("Patron removed: " + patronId);
        else logger.warn("Remove failed — patron not found: " + patronId);
        return removed;
    }

    public Patron getPatronOrThrow(String patronId) {
        return patronRepository.findById(patronId)
                .orElseThrow(() -> new PatronNotFoundException("Patron not found: " + patronId));
    }

    public Optional<Patron> findById(String patronId) {
        return patronRepository.findById(patronId);
    }

    public List<Patron> getAllPatrons() {
        return patronRepository.findAll();
    }
}
