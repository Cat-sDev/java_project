package application.service;

import application.dao.MedicamentDAOImp;
import application.dao.impl.MedicamentDAO;
import application.exception.DAOException;
import application.model.Medicament;
import application.util.AccessControl;
import application.util.Permission;
import application.util.SessionManager;

import java.sql.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class MedicamentService {

    private final MedicamentDAO medicamentDAO = new MedicamentDAOImp();
    private final JournalActiviteService journalActiviteService = new JournalActiviteService();

    private static final int JOURS_ALERTE_EXPIRATION = 30;

    public void ajouter(Medicament medicament) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_CATALOGUE);
        validerMedicament(medicament);
        medicamentDAO.ajouter(medicament);
        journalActiviteService.enregistrer("Médicament ajouté : \"" + medicament.getNomMedicament() + "\"");
    }

    public void modifier(Medicament medicament) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_CATALOGUE);
        validerMedicament(medicament);
        if (medicament.getIdMedicament() == null) {
            throw new DAOException("Impossible de modifier un médicament sans id.");
        }
        medicamentDAO.modifier(medicament);
        journalActiviteService.enregistrer("Médicament modifié : \"" + medicament.getNomMedicament() + "\"");
    }

    public void supprimer(Integer idMedicament) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_CATALOGUE);
        Medicament medicament = medicamentDAO.trouverParId(idMedicament);
        medicamentDAO.supprimer(idMedicament);
        journalActiviteService.enregistrer("Médicament supprimé : \""
                + (medicament != null ? medicament.getNomMedicament() : "#" + idMedicament) + "\"");
    }

    public Medicament trouverParId(Integer idMedicament) {
        return medicamentDAO.trouverParId(idMedicament);
    }

    public List<Medicament> trouverTous() {
        return medicamentDAO.trouverTous();
    }

    /**
     * Effectif du catalogue, calculé en base : charger tout le catalogue pour
     * en compter les lignes était inutile et coûteux sur un grand catalogue.
     */
    public int compter() {
        return medicamentDAO.compterMedicaments();
    }

    public List<Medicament> rechercherParNom(String motCle) {
        return medicamentDAO.rechercherParNom(motCle);
    }

    public List<Medicament> rechercheParCategorie(Integer idCategorie) {
        return medicamentDAO.rechercheParCategorie(idCategorie);
    }

    // Section 7 : filtre "Expirés" — pas de limite basse, seuls les produits
    // déjà périmés.
    public List<Medicament> trouverExpires() {
        return medicamentDAO.trouverExpires();
    }

    /**
     * Expirations proches (< 30 jours) sans les produits déjà périmés : ces
     * derniers sont comptés à part, sinon une même alerte serait comptée deux
     * fois dans le tableau de bord.
     */
    public List<Medicament> trouverExpirationProcheValide() {
        long alert = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(JOURS_ALERTE_EXPIRATION);
        return medicamentDAO.trouverAvantExpirationNonExpiree(new Date(alert));
    }

    // Null-safe : le DAO garantit une date non nulle (NOT NULL en base) ; le garde
    // évite uniquement un NPE sur des objets construits en mémoire.
    public boolean estExpire(Medicament medicament) {
        java.util.Date expiration = medicament == null ? null
                : medicament.getDateDExpirationMedicament();
        return expiration != null
                && expiration.getTime() < System.currentTimeMillis();
    }


    public String niveauExpiration(Medicament medicament) {
        long aujourdHui = System.currentTimeMillis();
        long expiration = medicament.getDateDExpirationMedicament().getTime();

        if (expiration < aujourdHui) {
            return "🔴 Expiré";
        }
        long joursRestants = TimeUnit.MILLISECONDS.toDays(expiration - aujourdHui);
        if (joursRestants <= JOURS_ALERTE_EXPIRATION) {
            return "\uD83D\uDFE1 Expiration proche";
        }
        return "🟢 Valide";
    }


    // Utilisé par VenteService pour refuser un produit périmé (section 10).
    public boolean peutEtreVendu(Medicament medicament) {
        return !estExpire(medicament);
    }

    private void validerMedicament(Medicament medicament) {
        if (medicament.getNomMedicament() == null || medicament.getNomMedicament().isBlank()) {
            throw new DAOException("Le nom du médicament est obligatoire.");
        }
        if (medicament.getCategorieMedicament() == null || medicament.getCategorieMedicament().getIdCategorie() == null) {
            throw new DAOException("La catégorie du médicament est obligatoire.");
        }
        if (medicament.getFournisseurMedicament() == null || medicament.getFournisseurMedicament().getIdFournisseur() == null) {
            throw new DAOException("Le fournisseur du médicament est obligatoire.");
        }
        if (medicament.getPrixDAchatMedicament() < 0 || medicament.getPrixDeVenteMedicament() < 0) {
            throw new DAOException("Les prix ne peuvent pas être négatifs.");
        }
        if (medicament.getPrixDeVenteMedicament() < medicament.getPrixDAchatMedicament()) {
            throw new DAOException("Le prix de vente doit être supérieur ou égal au prix d'achat.");
        }
        if (medicament.getSeuilMinimalMedicament() <= 0) {
            throw new DAOException("Le seuil minimal doit être supérieur à 0.");
        }
        if (medicament.getDateDExpirationMedicament() == null || medicament.getDateDeFabricationMedicament() == null) {
            throw new DAOException("Les dates de fabrication et d'expiration sont obligatoires.");
        }
        if (!medicament.getDateDExpirationMedicament().after(medicament.getDateDeFabricationMedicament())) {
            throw new DAOException("La date d'expiration doit être postérieure à la date de fabrication.");
        }
    }
}