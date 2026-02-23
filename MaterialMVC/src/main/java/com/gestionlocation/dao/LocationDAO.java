package com.gestionlocation.dao;

import com.gestionlocation.bo.Location;
import com.gestionlocation.util.DbConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LocationDAO {

    private static final String SELECT_ALL = "SELECT id_location, id_client, id_materiel, date_location, date_retour_prevue, date_retour_reelle, statut FROM location ORDER BY date_location DESC";
    private static final String SELECT_BY_ID = "SELECT id_location, id_client, id_materiel, date_location, date_retour_prevue, date_retour_reelle, statut FROM location WHERE id_location = ?";
    private static final String SELECT_EN_COURS = "SELECT id_location, id_client, id_materiel, date_location, date_retour_prevue, date_retour_reelle, statut FROM location WHERE statut IN ('EN_COURS', 'EN_RETARD') ORDER BY date_retour_prevue";
    private static final String SELECT_EN_RETARD = "SELECT id_location, id_client, id_materiel, date_location, date_retour_prevue, date_retour_reelle, statut FROM location WHERE statut = 'EN_RETARD' ORDER BY date_retour_prevue";
    private static final String INSERT = "INSERT INTO location (id_client, id_materiel, date_location, date_retour_prevue, statut) VALUES (?, ?, ?, ?, 'EN_COURS')";
    private static final String UPDATE_RETOUR = "UPDATE location SET date_retour_reelle = ?, statut = 'RETOURNE' WHERE id_location = ?";
    private static final String UPDATE_STATUT = "UPDATE location SET statut = ? WHERE id_location = ?";

    public List<Location> findAll() throws SQLException {
        List<Location> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(SELECT_ALL)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Location findById(int id) throws SQLException {
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Location> findEnCours() throws SQLException {
        List<Location> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_EN_COURS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Location> findEnRetard() throws SQLException {
        List<Location> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_EN_RETARD);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public int insert(Location loc) throws SQLException {
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, loc.getIdClient());
            ps.setInt(2, loc.getIdMateriel());
            ps.setDate(3, Date.valueOf(loc.getDateLocation()));
            ps.setDate(4, Date.valueOf(loc.getDateRetourPrevue()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public void enregistrerRetour(int idLocation, LocalDate dateRetourReelle) throws SQLException {
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_RETOUR)) {
            ps.setDate(1, Date.valueOf(dateRetourReelle));
            ps.setInt(2, idLocation);
            ps.executeUpdate();
        }
    }

    public void updateStatut(int idLocation, String statut) throws SQLException {
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_STATUT)) {
            ps.setString(1, statut);
            ps.setInt(2, idLocation);
            ps.executeUpdate();
        }
    }

    private static Location mapRow(ResultSet rs) throws SQLException {
        Location loc = new Location();
        loc.setIdLocation(rs.getInt("id_location"));
        loc.setIdClient(rs.getInt("id_client"));
        loc.setIdMateriel(rs.getInt("id_materiel"));
        loc.setDateLocation(rs.getObject("date_location", LocalDate.class));
        loc.setDateRetourPrevue(rs.getObject("date_retour_prevue", LocalDate.class));
        Date dr = rs.getDate("date_retour_reelle");
        loc.setDateRetourReelle(dr != null ? dr.toLocalDate() : null);
        loc.setStatut(rs.getString("statut"));
        return loc;
    }
}
