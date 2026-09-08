package application.service;

import application.dao.MedicamentDAOImp;
import application.dao.impl.MedicamentDAO;
import application.exception.DAOException;
import application.model.Medicament;

import java.sql.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class MedicamentService {

    private final MedicamentDAO medicamentDAO = new MedicamentDAOImp();


    private static final int JOURS_ALERTE_EXPIRATION = 30;

    public void ajouter(Medicament medicament) {
        validerMedicament(medicament);
        medicamentDAO.ajouter(medicament);
    }

    public void modifier(Medicament medicament) {
        validerMedicament(medicament);
        if (medicament.getIdMedicament() == null) {
            throw new DAOException("Impossible de modifier un médicament sans id.");
        }
        medicamentDAO.modifier(medicament);
    }

    public void supprimer(Integer idMedicament) {
        medicamentDAO.supprimer(idMedicament);
    }

    public Medicament trouverParId(Integer idMedicament) {
        return medicamentDAO.trouverParId(idMedicament);
    }

    public List<Medicament> trouverTous() {
        return medicamentDAO.trouverTous();
    }

    public List<Medicament> rechercherParNom(String motCle) {
        return medicamentDAO.rechercherParNom(motCle);
    }

    public List<Medicament> rechercheParCategorie(Integer idCategorie) {
        return medicamentDAO.rechercheParCategorie(idCategorie);
    }

    public List<Medicament> trouverExpirationProche() {
        long alert = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(JOURS_ALERTE_EXPIRATION);
        return medicamentDAO.trouverAvantExpiration(new Date(alert));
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


    // c'est pour le ventServicepa
    public boolean peutEtreVendu(Medicament medicament) {
        return medicament.getDateDExpirationMedicament().getTime() >= System.currentTimeMillis();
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