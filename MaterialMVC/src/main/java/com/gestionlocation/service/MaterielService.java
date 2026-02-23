package com.gestionlocation.service;

import com.gestionlocation.bo.Materiel;
import com.gestionlocation.dao.MaterielDAO;
import com.gestionlocation.dto.MaterielDTO;
import com.gestionlocation.exception.NotFoundException;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class MaterielService {

    private final MaterielDAO materielDAO = new MaterielDAO();

    public List<MaterielDTO> findAll() {
        try {
            return materielDAO.findAll().stream().map(this::toDTO).collect(Collectors.toList());
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération du matériel.", e);
        }
    }

    public MaterielDTO findById(int id) throws NotFoundException {
        try {
            Materiel m = materielDAO.findById(id);
            if (m == null) {
                throw new NotFoundException("Matériel introuvable : id = " + id);
            }
            return toDTO(m);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération du matériel.", e);
        }
    }

    public void create(MaterielDTO dto) {
        validate(dto);
        Materiel m = toBO(dto);
        if (m.getEtat() == null || m.getEtat().isBlank()) {
            m.setEtat(Materiel.ETAT_DISPONIBLE);
        }
        try {
            materielDAO.insert(m);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'ajout du matériel.", e);
        }
    }

    public void update(MaterielDTO dto) throws NotFoundException {
        if (dto.getIdMateriel() <= 0) {
            throw new IllegalArgumentException("Id matériel invalide.");
        }
        validate(dto);
        Materiel m = toBO(dto);
        m.setIdMateriel(dto.getIdMateriel());
        try {
            Materiel existing = materielDAO.findById(dto.getIdMateriel());
            if (existing == null) {
                throw new NotFoundException("Matériel introuvable : id = " + dto.getIdMateriel());
            }
            materielDAO.update(m);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la mise à jour du matériel.", e);
        }
    }

    public void delete(int idMateriel) throws NotFoundException {
        try {
            Materiel m = materielDAO.findById(idMateriel);
            if (m == null) {
                throw new NotFoundException("Matériel introuvable : id = " + idMateriel);
            }
            materielDAO.delete(idMateriel);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression du matériel.", e);
        }
    }

    public List<MaterielDTO> search(String keyword) {
        try {
            return materielDAO.search(keyword).stream().map(this::toDTO).collect(Collectors.toList());
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche.", e);
        }
    }

    private void validate(MaterielDTO dto) {
        if (dto.getNom() == null || dto.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }
        if (dto.getCategorie() == null || dto.getCategorie().isBlank()) {
            throw new IllegalArgumentException("La catégorie est obligatoire.");
        }
        if (dto.getQuantiteDisponible() < 0) {
            throw new IllegalArgumentException("La quantité disponible ne peut pas être négative.");
        }
    }

    private MaterielDTO toDTO(Materiel m) {
        MaterielDTO dto = new MaterielDTO();
        dto.setIdMateriel(m.getIdMateriel());
        dto.setNom(m.getNom());
        dto.setCategorie(m.getCategorie());
        dto.setQuantiteDisponible(m.getQuantiteDisponible());
        dto.setEtat(m.getEtat());
        return dto;
    }

    private Materiel toBO(MaterielDTO dto) {
        Materiel m = new Materiel();
        m.setNom(dto.getNom().trim());
        m.setCategorie(dto.getCategorie().trim());
        m.setQuantiteDisponible(dto.getQuantiteDisponible());
        m.setEtat(dto.getEtat() != null ? dto.getEtat() : Materiel.ETAT_DISPONIBLE);
        return m;
    }
}
