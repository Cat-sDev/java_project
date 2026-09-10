package application.dao.impl;

import application.model.Client;

import java.util.List;

public interface ClientDAO {

    void ajouter(Client client) throws Exception;
    void modifier(Client client) throws Exception;
    void supprimer(int idClient) throws Exception;
    Client rechercherParId(int idClient) throws Exception;
    List<Client> rechercherParNomOuTelephone(String motCle) throws Exception;
    List<Client> listerTous() throws Exception;
}