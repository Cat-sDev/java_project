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

    public Client trouverParTelephone(String telephone) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_CLIENTS);
        String numero = normaliserTelephone(telephone);
        if (numero.isBlank()) {
            return null;
        }
        return clientDAO.trouverParTelephone(numero);
    }

    public Client ajouterClientComptoir(Client client) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_CLIENTS);
        if (client == null) {
            throw new DAOException("Client invalide.");
        }

        String numero = normaliserTelephone(client.getTelephone());
        client.setTelephone(numero);
        client.setEmail(null);
        client.setMotDePasse(null);
        client.setAdresse(null);
        validerClient(client);

        if (clientDAO.trouverParTelephone(numero) != null) {
            throw new DAOException("Un client avec ce numéro de téléphone existe déjà.");
        }

        clientDAO.ajouter(client);
        journalActiviteService.enregistrer("Client comptoir ajouté : "
                + client.getPrenom() + " " + client.getNom());
        return client;
    }

    public void modifier(Client client) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.MODIFIER_CLIENT);
        validerClient(client);
        if (client.getIdClient() == null) {
            throw new DAOException("Impossible de modifier un client sans id.");
        }
        if ((client.getEmail() == null || client.getEmail().isBlank())
                && client.getMotDePasse() != null && !client.getMotDePasse().isBlank()) {
            throw new DAOException("L'email est obligatoire pour un compte client.");
        }
        clientDAO.modifier(client);
        journalActiviteService.enregistrer("Client modifié : " + client.getPrenom() + " " + client.getNom());
    }

    public void modifierSuspensionClient(Integer idClient, boolean suspendu) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_UTILISATEURS);
        Client client = clientDAO.trouverParId(idClient);
        if (client == null) {
            throw new DAOException("Client introuvable.");
        }
        clientDAO.modifierSuspension(idClient, suspendu);
        journalActiviteService.enregistrer("Compte client " + (suspendu ? "suspendu" : "réactivé")
                + " : " + client.getPrenom() + " " + client.getNom());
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

    public List<Client> rechercherClients(String motCle) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_CLIENTS);
        return clientDAO.rechercherClients(motCle);
    }

    public Client trouverMonProfil() {
        Client client = clientConnecte();
        AccessControl.exiger(client, Permission.GERER_PROFIL);
        Client profil = clientDAO.trouverParId(client.getIdClient());
        if (profil == null) {
            throw new DAOException("Profil client introuvable.");
        }
        return profil;
    }

    public void modifierMonProfil(Client client) {
        Client connecte = clientConnecte();
        AccessControl.exiger(connecte, Permission.GERER_PROFIL);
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

    private String normaliserTelephone(String telephone) {
        return telephone == null ? "" : telephone.replaceAll("[\\s.()-]", "");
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