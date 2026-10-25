package application.service;

import application.dao.ClientDAOImpl;
import application.dao.impl.ClientDAO;
import application.exception.DAOException;
import application.model.Client;
import application.model.Utilisateur;
import application.util.AccessControl;
import application.util.Permission;
import application.util.SessionManager;

import java.util.List;

public class ClientService {

    private final ClientDAO clientDAO = new ClientDAOImpl();
    private final JournalActiviteService journalActiviteService = new JournalActiviteService();

    public void ajouter(Client client) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_CLIENTS);
        validerClient(client);
        clientDAO.ajouter(client);
        journalActiviteService.enregistrer("Client ajouté : " + client.getPrenom() + " " + client.getNom());
    }

    public void modifier(Client client) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_CLIENTS);
        validerClient(client);
        if (client.getIdClient() == null) {
            throw new DAOException("Impossible de modifier un client sans id.");
        }
        clientDAO.modifier(client);
        journalActiviteService.enregistrer("Client modifié : " + client.getPrenom() + " " + client.getNom());
    }

    public void supprimer(Integer idClient) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_CLIENTS);
        Client client = clientDAO.trouverParId(idClient);
        clientDAO.supprimer(idClient);
        journalActiviteService.enregistrer("Client supprimé : "
                + (client != null ? client.getPrenom() + " " + client.getNom() : "#" + idClient));
    }

    public Client trouverParId(Integer idClient) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_CLIENTS);
        return clientDAO.trouverParId(idClient);
    }

    public List<Client> trouverTous() {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_CLIENTS);
        return clientDAO.trouverTous();
    }

    public List<Client> rechercherParNom(String motCle) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_CLIENTS);
        return clientDAO.rechercherParNom(motCle);
    }

    public Client trouverMonProfil() {
        Client client = clientConnecte();
        Client profil = clientDAO.trouverParId(client.getIdClient());
        if (profil == null) {
            throw new DAOException("Profil client introuvable.");
        }
        return profil;
    }

    public void modifierMonProfil(Client client) {
        Client connecte = clientConnecte();
        if (client == null || client.getIdClient() == null
                || !connecte.getIdClient().equals(client.getIdClient())) {
            throw new DAOException("Vous ne pouvez modifier que votre propre profil.");
        }
        validerClient(client);
        if (client.getEmail() == null || client.getEmail().isBlank()) {
            throw new DAOException("L'email est obligatoire.");
        }

        client.setIdUser(connecte.getIdUser());
        clientDAO.modifier(client);

        connecte.setPrenom(client.getPrenom());
        connecte.setNom(client.getNom());
        connecte.setEmail(client.getEmail());
        connecte.setTelephone(client.getTelephone());
        connecte.setAdresse(client.getAdresse());
        journalActiviteService.enregistrer("Profil client modifié");
    }

    private Client clientConnecte() {
        Utilisateur utilisateur = SessionManager.getUtilisateurConnecte();
        if (!(utilisateur instanceof Client client)) {
            throw new DAOException("Cette action est réservée aux clients connectés.");
        }
        return client;
    }

    private void validerClient(Client client) {
        if (client.getNom() == null || client.getNom().isBlank()) {
            throw new DAOException("Le nom du client est obligatoire.");
        }
        if (client.getPrenom() == null || client.getPrenom().isBlank()) {
            throw new DAOException("Le prénom du client est obligatoire.");
        }
        if (client.getTelephone() == null || client.getTelephone().isBlank()) {
            throw new DAOException("Le téléphone du client est obligatoire.");
        }
    }

    public Client inscrire(Client client) {
        validerClient(client);
        if (client.getEmail() == null || client.getEmail().isBlank()) {
            throw new DAOException("L'email est obligatoire pour créer un compte.");
        }
        if (client.getMotDePasse() == null || client.getMotDePasse().isBlank()) {
            throw new DAOException("Le mot de passe est obligatoire.");
        }
        clientDAO.ajouter(client);
        return client;
    }
}