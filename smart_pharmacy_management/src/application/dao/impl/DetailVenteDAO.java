package application.dao.impl;

import application.model.DetailVente;

import java.sql.Connection;
import java.util.List;

public interface DetailVenteDAO {

    void ajouter (Connection cn, DetailVente detail) throws Exception;

    List<DetailVente> listerParVente (int idVente) throws Exception;
}