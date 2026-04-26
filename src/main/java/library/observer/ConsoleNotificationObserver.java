package library.observer;

import library.logging.LibraryLogger;

/**
 * Observer that prints notifications to the console and logs them.
 * Simulates the notification system (email/SMS would plug in here).
 */
public class ConsoleNotificationObserver implements LibraryEventObserver {

    private static final LibraryLogger logger = LibraryLogger.getLogger(ConsoleNotificationObserver.class);

    @Override
    public void onEvent(BookEvent event) {
        String msg = "[NOTIFICATION] " + event;
        System.out.println(msg);
        logger.info(msg);
    }
}
