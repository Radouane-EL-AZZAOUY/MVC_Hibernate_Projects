package com.gestionlocation.dao;

import com.gestionlocation.bo.Materiel;
import com.gestionlocation.util.DbConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MaterielDAO {

    private static final String SELECT_ALL = "SELECT id_materiel, nom, categorie, quantite_disponible, etat FROM materiel ORDER BY categorie, nom";
    private static final String SELECT_BY_ID = "SELECT id_materiel, nom, categorie, quantite_disponible, etat FROM materiel WHERE id_materiel = ?";
    private static final String INSERT = "INSERT INTO materiel (nom, categorie, quantite_disponible, etat) VALUES (?, ?, ?, ?)";
    private static final String UPDATE = "UPDATE materiel SET nom = ?, categorie = ?, quantite_disponible = ?, etat = ? WHERE id_materiel = ?";
    private static final String DELETE = "DELETE FROM materiel WHERE id_materiel = ?";
    private static final String SEARCH = "SELECT id_materiel, nom, categorie, quantite_disponible, etat FROM materiel WHERE nom LIKE ? OR categorie LIKE ? ORDER BY categorie, nom";

    public List<Materiel> findAll() throws SQLException {
        List<Materiel> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(SELECT_ALL)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Materiel findById(int id) throws SQLException {
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public int insert(Materiel m) throws SQLException {
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getNom());
            ps.setString(2, m.getCategorie());
            ps.setInt(3, m.getQuantiteDisponible());
            ps.setString(4, m.getEtat() != null ? m.getEtat() : Materiel.ETAT_DISPONIBLE);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public void update(Materiel m) throws SQLException {
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, m.getNom());
            ps.setString(2, m.getCategorie());
            ps.setInt(3, m.getQuantiteDisponible());
            ps.setString(4, m.getEtat());
            ps.setInt(5, m.getIdMateriel());
            ps.executeUpdate();
        }
    }

    public void delete(int idMateriel) throws SQLException {
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, idMateriel);
            ps.executeUpdate();
        }
    }

    public List<Materiel> search(String keyword) throws SQLException {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        List<Materiel> list = new ArrayList<>();
        String pattern = "%" + keyword.trim() + "%";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SEARCH)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private static Materiel mapRow(ResultSet rs) throws SQLException {
        Materiel m = new Materiel();
        m.setIdMateriel(rs.getInt("id_materiel"));
        m.setNom(rs.getString("nom"));
        m.setCategorie(rs.getString("categorie"));
        m.setQuantiteDisponible(rs.getInt("quantite_disponible"));
        m.setEtat(rs.getString("etat"));
        return m;
    }
}
