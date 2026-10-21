package application.service;

import application.model.ResumeDemandesClient;

import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.ScheduledService;
import javafx.concurrent.Task;
import javafx.util.Duration;

import java.util.List;

public final class SuiviDemandes {

    private static final ObservableList<ResumeDemandesClient> RESUMES = FXCollections.observableArrayList();
    private static final ReadOnlyIntegerWrapper CLIENTS_EN_ATTENTE = new ReadOnlyIntegerWrapper(0);
    private static final ReservationService RESERVATION_SERVICE = new ReservationService();
    private static ScheduledService<List<ResumeDemandesClient>> service;

    private SuiviDemandes() {}

    public static ObservableList<ResumeDemandesClient> getResumes() { return RESUMES; }

    // Nombre de clients ayant au moins une demande "En attente" (compteur de la sidebar).
    public static ReadOnlyIntegerProperty clientsEnAttenteProperty() {
        return CLIENTS_EN_ATTENTE.getReadOnlyProperty();
    }

    public static void demarrer() {
        arreter();

        ScheduledService<List<ResumeDemandesClient>> nouveau = new ScheduledService<>() {
            @Override
            protected Task<List<ResumeDemandesClient>> createTask() {
                return new Task<>() {
                    @Override
                    protected List<ResumeDemandesClient> call() {
                        // Exécuté sur un thread de travail : l'interface ne se fige jamais.
                        return RESERVATION_SERVICE.resumerDemandes();
                    }
                };
            }
        };
        nouveau.setPeriod(Duration.seconds(10));
        // onSucceeded s'exécute sur le thread de l'interface : on peut y modifier la liste.
        // Le test "service == nouveau" ignore le résultat tardif d'un service déjà arrêté.
        nouveau.setOnSucceeded(e -> {
            if (service == nouveau) appliquer(nouveau.getValue());
        });
        // Pas de fenêtre d'erreur : elle surgirait toutes les 10 secondes. Le service
        // retente tout seul au prochain cycle.
        nouveau.setOnFailed(e -> System.err.println("Suivi des demandes : " + nouveau.getException()));

        service = nouveau;
        nouveau.start();
    }

    // À la déconnexion : on vide aussi les données, pour qu'elles ne restent pas en
    // mémoire pour la personne qui se connectera ensuite.
    public static void arreter() {
        if (service != null) {
            service.cancel();
            service = null;
        }
        RESUMES.clear();
        CLIENTS_EN_ATTENTE.set(0);
    }

    // Rafraîchissement immédiat après une action du pharmacien (confirmer, refuser, vendre).
    public static void rafraichir() {
        if (service != null) service.restart();
    }

    private static void appliquer(List<ResumeDemandesClient> nouveaux) {
        // On ne touche à la liste que si elle a changé : sinon le tableau se
        // reconstruirait toutes les 10 secondes et le pharmacien perdrait sa sélection.
        if (!RESUMES.equals(nouveaux)) {
            RESUMES.setAll(nouveaux);
        }
        CLIENTS_EN_ATTENTE.set((int) nouveaux.stream().filter(r -> r.getEnAttente() > 0).count());
    }
}