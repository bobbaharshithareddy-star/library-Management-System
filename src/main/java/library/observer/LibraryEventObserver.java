package library.observer;

/**
 * Observer interface for the Observer design pattern.
 * Implementors receive notifications when library events occur.
 */
public interface LibraryEventObserver {
    void onEvent(BookEvent event);
}
