package application.util;

import application.exception.DAOException;
import application.model.Utilisateur;

import java.util.EnumSet;
import java.util.Map;

public final class AccessControl {

    // Source unique de vérité — reflète directement la matrice de droits tirée
    // du cahier des charges (sections 3, 4.1.1, 4.1.2).
    private static final Map<String, EnumSet<Permission>> DROITS = Map.of(
            "Administrateur", EnumSet.of(
                    Permission.GERER_UTILISATEURS,
                    Permission.SUPERVISER_SYSTEME,
                    Permission.CONSULTER_STATISTIQUES,
                    Permission.CONSULTER_DASHBOARD,
                    Permission.GERER_STOCK,
                    Permission.GERER_CATALOGUE,
                    Permission.GERER_CLIENTS,
                    Permission.GERER_FOURNISSEUR),
            "Pharmacien", EnumSet.of(
                    Permission.GERER_CATALOGUE,
                    Permission.GERER_STOCK,
                    Permission.ENREGISTRER_VENTE,
                    Permission.GERER_CLIENTS,
                    Permission.CONSULTER_DASHBOARD,
                    Permission.GERER_RESERVATION
                    ),
            "Client", EnumSet.of(
                    Permission.CONSULTER_HISTORIQUE
            )
    );

    private AccessControl() {}

    // Couche 1 (UI) : interrogation silencieuse, pour cacher/désactiver un bouton.
    public static boolean possede(Utilisateur utilisateur, Permission permission) {
        if (utilisateur == null) return false;
        return DROITS.getOrDefault(utilisateur.getRole(), EnumSet.noneOf(Permission.class)).contains(permission);
    }

    // Couche 2 (Service) : la vraie barrière — lève une exception si le droit manque.
    // Ne dépend jamais de ce que l'UI a déjà filtré (défense en profondeur, OWASP A01:2025).
    public static void exiger(Utilisateur utilisateur, Permission permission) {
        if (!possede(utilisateur, permission)) {
            String role = utilisateur == null ? "aucun utilisateur connecté" : utilisateur.getRole();
            throw new DAOException("Accès refusé (" + role + ") : action réservée à un rôle autorisé pour " + permission + ".");
        }
    }
}