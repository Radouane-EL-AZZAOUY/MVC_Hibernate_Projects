package dao;

import database.ConnectionDB;
import java.util.Collection;
import models.Client;
import java.sql.*;
import java.util.ArrayList;

public class ClientDAO implements IClientDAO {

    @Override
    public boolean create(Client c) {
        String sql = "INSERT INTO clients (nom, prenom, email) VALUES (?, ?, ?)";

        try (Connection con = ConnectionDB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            if (con == null) {
                System.err.println("Connection is null! Check database connection.");
                return false;
            }

            ps.setString(1, c.getNom());
            ps.setString(2, c.getPrenom());
            ps.setString(3, c.getEmail());

            int rowsAffected = ps.executeUpdate();

            System.out.println("Insert successful. Rows affected: " + rowsAffected);
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Failed to create client: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean update(Client c) {
        String sql = "UPDATE clients set nom = ?, prenom = ?, email = ? WHERE Id=?";

        try (Connection con = ConnectionDB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            if (con == null) {
                System.err.println("Connection is null! Check database connection.");
                return false;
            }

            ps.setString(1, c.getNom());
            ps.setString(2, c.getPrenom());
            ps.setString(3, c.getEmail());
            ps.setInt(4, c.getId());

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected == 0) {
                System.err.println("⚠️  No rows affected. Possible reasons:");
                System.err.println("   - Client with ID " + c.getId() + " doesn't exist");
                System.err.println("   - New values are identical to existing values");
                System.err.println("   - WHERE condition doesn't match any row");
            }

            System.out.println("Update successful. Rows affected: " + rowsAffected);
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Failed to update client: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM clients WHERE id = ?";

        try (Connection con = ConnectionDB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rowsAffected = ps.executeUpdate();
            System.out.println("Delete successful. Rows affected: " + rowsAffected);
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Failed to delete client with id=" + id + ": " + e.getMessage());
            return false;
        }
    }

    @Override
    public Collection<Client> retreive() {
        Collection<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients";

        try (Connection con = ConnectionDB.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Client client = new Client(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("email")
                );
                clients.add(client);
                System.out.println("Found client: " + client.getNom() + " " + client.getPrenom());
            }

            System.out.println("Retrieved " + clients.size() + " clients");
            return clients;

        } catch (SQLException e) {
            System.err.println("Failed to retrieve clients: " + e.getMessage());
            return clients;
        }
    }

    @Override
    public Client retreiveByID(int id) {
        String sql = "SELECT * FROM clients WHERE id = ?";

        try (Connection con = ConnectionDB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Client client = new Client(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getString("prenom"),
                            rs.getString("email")
                    );
                    System.out.println("Found client with id=" + id + ": " + client.getNom());
                    return client;
                }
                System.out.println("No client found with id=" + id);
                return null;
            }

        } catch (SQLException e) {
            System.err.println("Failed to retrieve client by id=" + id + ": " + e.getMessage());
            return null;
        }
    }
}
