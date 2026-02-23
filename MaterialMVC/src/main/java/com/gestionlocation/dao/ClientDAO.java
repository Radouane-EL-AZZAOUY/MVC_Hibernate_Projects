package com.gestionlocation.dao;

import com.gestionlocation.bo.Client;
import com.gestionlocation.util.DbConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class ClientDAO {

    private static final String SELECT_ALL = "SELECT id_client, nom, prenom, email, telephone FROM client ORDER BY nom, prenom";
    private static final String SELECT_BY_ID = "SELECT id_client, nom, prenom, email, telephone FROM client WHERE id_client = ?";
    private static final String INSERT = "INSERT INTO client (nom, prenom, email, telephone) VALUES (?, ?, ?, ?)";
    private static final String UPDATE = "UPDATE client SET nom = ?, prenom = ?, email = ?, telephone = ? WHERE id_client = ?";
    private static final String DELETE = "DELETE FROM client WHERE id_client = ?";
    private static final String SEARCH = "SELECT id_client, nom, prenom, email, telephone FROM client WHERE nom LIKE ? OR prenom LIKE ? OR email LIKE ? ORDER BY nom, prenom";

    public List<Client> findAll() throws SQLException {
        List<Client> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(SELECT_ALL)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Client findById(int id) throws SQLException {
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public int insert(Client c) throws SQLException {
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getPrenom());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getTelephone());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public void update(Client c) throws SQLException {
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getPrenom());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getTelephone());
            ps.setInt(5, c.getIdClient());
            ps.executeUpdate();
        }
    }

    public void delete(int idClient) throws SQLException {
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, idClient);
            ps.executeUpdate();
        }
    }

    public List<Client> search(String keyword) throws SQLException {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        List<Client> list = new ArrayList<>();
        String pattern = "%" + keyword.trim() + "%";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SEARCH)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private static Client mapRow(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setIdClient(rs.getInt("id_client"));
        c.setNom(rs.getString("nom"));
        c.setPrenom(rs.getString("prenom"));
        c.setEmail(rs.getString("email"));
        c.setTelephone(rs.getString("telephone"));
        return c;
    }
}
