package library.factory;

import library.model.Patron;
import java.util.UUID;

/**
 * Factory for creating Patron instances.
 * Auto-generates patron IDs when not provided.
 */
public class PatronFactory {

    private PatronFactory() {}

    public static Patron createPatron(String name, String email, String phone) {
        String id = "P-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new Patron(id, name, email, phone);
    }

    public static Patron createPatron(String patronId, String name, String email, String phone) {
        return new Patron(patronId, name, email, phone);
    }
}
