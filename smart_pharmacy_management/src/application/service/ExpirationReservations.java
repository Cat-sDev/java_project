package application.service;

import application.util.Log;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public final class ExpirationReservations {

    private static final long PERIODE_SECONDES = 30;
    private static final ReservationService RESERVATION_SERVICE = new ReservationService();
    private static ScheduledExecutorService executor;

    private ExpirationReservations() {}

    public static synchronized void demarrer() {
        if (executor != null && !executor.isShutdown()) {
            return;
        }
        executor = Executors.newSingleThreadScheduledExecutor(tache -> {
            Thread thread = new Thread(tache, "expiration-reservations");
            thread.setDaemon(true);
            return thread;
        });
        executor.scheduleWithFixedDelay(() -> {
            try {
                RESERVATION_SERVICE.annulerExpirees();
            } catch (RuntimeException e) {
                Log.erreur("Expiration automatique des réservations", e);
            }
        }, 0, PERIODE_SECONDES, TimeUnit.SECONDS);
    }

    public static synchronized void arreter() {
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
    }
}
