package application.service;

import application.dao.OrdonnanceDAOImp;
import application.dao.impl.OrdonnanceDAO;
import application.exception.DAOException;
import application.model.Client;
import application.model.Ordonnance;
import application.model.Utilisateur;
import application.util.AccessControl;
import application.util.Permission;
import application.util.SessionManager;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public class OrdonnanceService {

    public static final long TAILLE_MAX_OCTETS = 5L * 1024 * 1024;

    private final OrdonnanceDAO ordonnanceDAO = new OrdonnanceDAOImp();
    private final JournalActiviteService journalActiviteService = new JournalActiviteService();

    public Ordonnance preparer(File fichier) {
        if (fichier == null) {
            throw new DAOException("Aucune ordonnance sélectionnée.");
        }
        if (!fichier.isFile()) {
            throw new DAOException("Le fichier d'ordonnance est introuvable.");
        }
        if (fichier.length() <= 0) {
            throw new DAOException("Le fichier d'ordonnance est vide.");
        }
        if (fichier.length() > TAILLE_MAX_OCTETS) {
            throw new DAOException("L'ordonnance ne doit pas dépasser 5 Mo.");
        }

        String extension = extension(fichier.getName());
        String typeMime = typeMime(extension);
        if (typeMime == null) {
            throw new DAOException("Format d'ordonnance non accepté. Utilisez un PDF, JPG ou PNG.");
        }

        try {
            byte[] contenu = Files.readAllBytes(fichier.toPath());
            verifierSignature(contenu, extension);
            Ordonnance ordonnance = new Ordonnance(null, nomSecurise(fichier.getName()),
                    typeMime, contenu.length, contenu);
            ordonnance.setDateUpload(new java.sql.Timestamp(System.currentTimeMillis()));
            return ordonnance;
        } catch (IOException e) {
            throw new DAOException("Impossible de lire le fichier d'ordonnance.", e);
        }
    }

    public Ordonnance trouverParId(Integer idOrdonnance) {
        Utilisateur connecte = SessionManager.getUtilisateurConnecte();
        if (connecte == null) {
            throw new DAOException("Vous devez être connecté.");
        }

        Ordonnance ordonnance = ordonnanceDAO.trouverParId(idOrdonnance);
        if (ordonnance == null) {
            throw new DAOException("Ordonnance introuvable.");
        }

        if (connecte instanceof Client client) {
            if (!client.getIdClient().equals(ordonnance.getIdClient())) {
                throw new DAOException("Cette ordonnance ne vous appartient pas.");
            }
        } else {
            AccessControl.exiger(connecte, Permission.GERER_ORDONNANCE);
        }
        return ordonnance;
    }

    public void envoyer(File fichier) {
        Utilisateur connecte = SessionManager.getUtilisateurConnecte();
        if (!(connecte instanceof Client client)) {
            throw new DAOException("Vous devez être connecté en tant que client pour envoyer une ordonnance.");
        }

        Ordonnance ordonnance = preparer(fichier);
        ordonnance.setIdClient(client.getIdClient());
        ordonnanceDAO.ajouter(ordonnance);
        journalActiviteService.enregistrer("Ordonnance envoyée : " + ordonnance.getNomOriginal());
    }

    public List<Ordonnance> trouverMesOrdonnances() {
        Utilisateur connecte = SessionManager.getUtilisateurConnecte();
        if (!(connecte instanceof Client client)) {
            throw new DAOException("Cette action est réservée aux clients connectés.");
        }
        AccessControl.exiger(client, Permission.CONSULTER_HISTORIQUE);
        return ordonnanceDAO.trouverParClient(client.getIdClient());
    }

    public List<Ordonnance> trouverEnAttenteSansReservation() {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_ORDONNANCE);
        return ordonnanceDAO.trouverEnAttenteSansReservation();
    }

    public int compterEnAttenteSansReservation() {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_ORDONNANCE);
        return ordonnanceDAO.compterEnAttenteSansReservation();
    }

    public void valider(Integer idOrdonnance) {
        Utilisateur connecte = SessionManager.getUtilisateurConnecte();
        AccessControl.exiger(connecte, Permission.GERER_ORDONNANCE);
        ordonnanceDAO.modifierStatut(idOrdonnance, Ordonnance.STATUT_VALIDEE, connecte.getIdUser());
        journalActiviteService.enregistrer("Ordonnance n°" + idOrdonnance + " validée");
    }

    public void refuser(Integer idOrdonnance) {
        Utilisateur connecte = SessionManager.getUtilisateurConnecte();
        AccessControl.exiger(connecte, Permission.GERER_ORDONNANCE);
        ordonnanceDAO.modifierStatut(idOrdonnance, Ordonnance.STATUT_REFUSEE, connecte.getIdUser());
        journalActiviteService.enregistrer("Ordonnance n°" + idOrdonnance + " refusée");
    }

    public Path creerFichierTemporaire(Ordonnance ordonnance) {
        if (ordonnance == null || ordonnance.getContenu() == null) {
            throw new DAOException("Le contenu de l'ordonnance est indisponible.");
        }
        try {
            Path fichier = Files.createTempFile("ordonnance-", extensionDepuisMime(ordonnance.getTypeMime()));
            Files.write(fichier, ordonnance.getContenu());
            fichier.toFile().deleteOnExit();
            return fichier;
        } catch (IOException e) {
            throw new DAOException("Impossible de préparer l'ordonnance pour la consultation.", e);
        }
    }

    private String extension(String nom) {
        int point = nom == null ? -1 : nom.lastIndexOf('.');
        if (point < 0 || point == nom.length() - 1) {
            return "";
        }
        return nom.substring(point + 1).toLowerCase(Locale.ROOT);
    }

    private String typeMime(String extension) {
        return switch (extension) {
            case "pdf" -> "application/pdf";
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            default -> null;
        };
    }

    private String extensionDepuisMime(String typeMime) {
        if (typeMime == null) return ".bin";
        return switch (typeMime) {
            case "application/pdf" -> ".pdf";
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            default -> ".bin";
        };
    }

    private void verifierSignature(byte[] contenu, String extension) {
        boolean valide = switch (extension) {
            case "pdf" -> commencePar(contenu, new int[]{'%', 'P', 'D', 'F'});
            case "jpg", "jpeg" -> commencePar(contenu, new int[]{0xFF, 0xD8, 0xFF});
            case "png" -> commencePar(contenu, new int[]{0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A});
            default -> false;
        };
        if (!valide) {
            throw new DAOException("Le contenu du fichier ne correspond pas à son extension.");
        }
    }

    private boolean commencePar(byte[] contenu, int[] signature) {
        if (contenu == null || contenu.length < signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if ((contenu[i] & 0xFF) != signature[i]) {
                return false;
            }
        }
        return true;
    }

    private String nomSecurise(String nom) {
        String base = nom == null ? "ordonnance" : new File(nom).getName();
        if (base.isBlank()) {
            base = "ordonnance";
        }
        return base.length() > 255 ? base.substring(0, 255) : base;
    }
}
