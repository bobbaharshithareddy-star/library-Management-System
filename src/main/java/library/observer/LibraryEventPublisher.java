package library.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Central event publisher (Subject) for the Observer pattern.
 * All library services publish events through this class.
 */
public class LibraryEventPublisher {

    private static LibraryEventPublisher instance;
    private final List<LibraryEventObserver> observers = new ArrayList<>();

    private LibraryEventPublisher() {}

    /** Singleton accessor. */
    public static LibraryEventPublisher getInstance() {
        if (instance == null) {
            instance = new LibraryEventPublisher();
        }
        return instance;
    }

    public void subscribe(LibraryEventObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void unsubscribe(LibraryEventObserver observer) {
        observers.remove(observer);
    }

    public void publish(BookEvent event) {
        for (LibraryEventObserver observer : observers) {
            observer.onEvent(event);
        }
    }
}
