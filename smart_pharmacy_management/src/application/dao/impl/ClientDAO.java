package application.dao.impl;

import application.model.Client;

import java.util.List;

public interface ClientDAO {

    void ajouter(Client client);

    void modifier(Client client);

    void modifierSuspension(Integer idClient, boolean suspendu);

    Client trouverParId(Integer idClient);

    Client trouverParTelephone(String telephone);

    List<Client> trouverTous();

    List<Client> rechercherParNom(String motCle);

    List<Client> rechercherClients(String motCle);
}