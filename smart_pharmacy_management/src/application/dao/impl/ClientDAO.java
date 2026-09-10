package application.dao.impl;

import application.model.Client;

import java.util.List;

public interface ClientDAO {

    void ajouter(Client client);

    void modifier(Client client);

    void supprimer(Integer idClient);

    Client trouverParId(Integer idClient);

    List<Client> trouverTous();

    List<Client> rechercherParNom(String motCle);
}