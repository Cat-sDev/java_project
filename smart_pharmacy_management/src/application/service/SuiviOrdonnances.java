package application.service;

import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.concurrent.ScheduledService;
import javafx.concurrent.Task;
import javafx.util.Duration;

/**
 * Compteur du nombre d'ordonnances envoyées par les clients et pas encore
 * traitées par le pharmacien. Alimente le badge de la sidebar.
 */
public final class SuiviOrdonnances {

    private static final ReadOnlyIntegerWrapper EN_ATTENTE = new ReadOnlyIntegerWrapper(0);
    private static final OrdonnanceService ORDONNANCE_SERVICE = new OrdonnanceService();
    private static ScheduledService<Integer> service;

    private SuiviOrdonnances() {}

    public static ReadOnlyIntegerProperty enAttenteProperty() {
        return EN_ATTENTE.getReadOnlyProperty();
    }

    public static void demarrer() {
        arreter();

        ScheduledService<Integer> nouveau = new ScheduledService<>() {
            @Override
            protected Task<Integer> createTask() {
                return new Task<>() {
                    @Override
                    protected Integer call() {
                        return ORDONNANCE_SERVICE.compterEnAttenteSansReservation();
                    }
                };
            }
        };
        nouveau.setPeriod(Duration.seconds(15));
        nouveau.setOnSucceeded(e -> {
            if (service == nouveau) {
                EN_ATTENTE.set(nouveau.getValue() == null ? 0 : nouveau.getValue());
            }
        });
        nouveau.setOnFailed(e -> System.err.println(
                "Suivi des ordonnances : " + nouveau.getException()));

        service = nouveau;
        nouveau.start();
    }

    public static void arreter() {
        if (service != null) {
            service.cancel();
            service = null;
        }
        EN_ATTENTE.set(0);
    }

    public static void rafraichir() {
        if (service != null) service.restart();
    }
}
