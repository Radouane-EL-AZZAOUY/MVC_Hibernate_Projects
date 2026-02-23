package com.gestionlocation.service;

import com.gestionlocation.bo.Client;
import com.gestionlocation.dao.ClientDAO;
import com.gestionlocation.dto.ClientDTO;
import com.gestionlocation.exception.NotFoundException;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;
    
public class ClientService {

    private final ClientDAO clientDAO = new ClientDAO();

    public List<ClientDTO> findAll() {
        try {
            List<Client> list = clientDAO.findAll();
            return list.stream().map(this::toDTO).collect(Collectors.toList());
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des clients.", e);
        }
    }

    public ClientDTO findById(int id) throws NotFoundException {
        try {
            Client c = clientDAO.findById(id);
            if (c == null) {
                throw new NotFoundException("Client introuvable : id = " + id);
            }
            return toDTO(c);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération du client.", e);
        }
    }

    public void create(ClientDTO dto) {
        validate(dto);
        Client c = toBO(dto);
        try {
            clientDAO.insert(c);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'ajout du client.", e);
        }
    }

    public void update(ClientDTO dto) throws NotFoundException {
        if (dto.getIdClient() <= 0) {
            throw new IllegalArgumentException("Id client invalide.");
        }
        validate(dto);
        Client c = toBO(dto);
        c.setIdClient(dto.getIdClient());
        try {
            Client existing = clientDAO.findById(dto.getIdClient());
            if (existing == null) {
                throw new NotFoundException("Client introuvable : id = " + dto.getIdClient());
            }
            clientDAO.update(c);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la mise à jour du client.", e);
        }
    }

    public void delete(int idClient) throws NotFoundException {
        try {
            Client c = clientDAO.findById(idClient);
            if (c == null) {
                throw new NotFoundException("Client introuvable : id = " + idClient);
            }
            clientDAO.delete(idClient);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression du client.", e);
        }
    }

    public List<ClientDTO> search(String keyword) {
        try {
            List<Client> list = clientDAO.search(keyword);
            return list.stream().map(this::toDTO).collect(Collectors.toList());
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche.", e);
        }
    }

    private void validate(ClientDTO dto) {
        if (dto.getNom() == null || dto.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }
        if (dto.getPrenom() == null || dto.getPrenom().isBlank()) {
            throw new IllegalArgumentException("Le prénom est obligatoire.");
        }
        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new IllegalArgumentException("L'email est obligatoire.");
        }
    }

    private ClientDTO toDTO(Client c) {
        ClientDTO dto = new ClientDTO();
        dto.setIdClient(c.getIdClient());
        dto.setNom(c.getNom());
        dto.setPrenom(c.getPrenom());
        dto.setEmail(c.getEmail());
        dto.setTelephone(c.getTelephone());
        return dto;
    }

    private Client toBO(ClientDTO dto) {
        Client c = new Client();
        c.setNom(dto.getNom().trim());
        c.setPrenom(dto.getPrenom().trim());
        c.setEmail(dto.getEmail().trim());
        c.setTelephone(dto.getTelephone() != null ? dto.getTelephone().trim() : null);
        return c;
    }
}
