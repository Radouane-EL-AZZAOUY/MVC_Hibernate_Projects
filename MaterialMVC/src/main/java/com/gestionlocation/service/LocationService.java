package com.gestionlocation.service;

import com.gestionlocation.bo.Client;
import com.gestionlocation.bo.Location;
import com.gestionlocation.bo.Materiel;
import com.gestionlocation.dao.ClientDAO;
import com.gestionlocation.dao.LocationDAO;
import com.gestionlocation.dao.MaterielDAO;
import com.gestionlocation.dto.LocationDTO;
import com.gestionlocation.exception.BusinessException;
import com.gestionlocation.exception.NotFoundException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LocationService {

    private final LocationDAO locationDAO = new LocationDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final MaterielDAO materielDAO = new MaterielDAO();

    public List<LocationDTO> findAll() {
        try {
            List<Location> list = locationDAO.findAll();
            return toDTOList(list);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des locations.", e);
        }
    }

    public List<LocationDTO> findEnCours() {
        try {
            List<Location> list = locationDAO.findEnCours();
            return toDTOList(list);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des locations en cours.", e);
        }
    }

    public List<LocationDTO> findEnRetard() {
        try {
            List<Location> list = locationDAO.findEnRetard();
            return toDTOList(list);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des retards.", e);
        }
    }

    public LocationDTO findById(int id) throws NotFoundException {
        try {
            Location loc = locationDAO.findById(id);
            if (loc == null) {
                throw new NotFoundException("Location introuvable : id = " + id);
            }
            return toDTO(loc);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération de la location.", e);
        }
    }

    /**
     * Créer une location (emprunt). Vérifie la disponibilité du matériel.
     */
    public void creerLocation(int idClient, int idMateriel, LocalDate dateLocation, LocalDate dateRetourPrevue) throws NotFoundException, BusinessException {
        if (dateRetourPrevue.isBefore(dateLocation)) {
            throw new BusinessException("La date de retour prévue doit être après la date de location.");
        }
        try {
            Client c = clientDAO.findById(idClient);
            if (c == null) {
                throw new NotFoundException("Client introuvable : id = " + idClient);
            }
            Materiel m = materielDAO.findById(idMateriel);
            if (m == null) {
                throw new NotFoundException("Matériel introuvable : id = " + idMateriel);
            }
            if (m.getQuantiteDisponible() <= 0) {
                throw new BusinessException("Quantité insuffisante pour ce matériel.");
            }
            Location loc = new Location();
            loc.setIdClient(idClient);
            loc.setIdMateriel(idMateriel);
            loc.setDateLocation(dateLocation);
            loc.setDateRetourPrevue(dateRetourPrevue);
            loc.setStatut(Location.STATUT_EN_COURS);
            locationDAO.insert(loc);
            // Décrémenter la quantité disponible
            m.setQuantiteDisponible(m.getQuantiteDisponible() - 1);
            materielDAO.update(m);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la création de la location.", e);
        }
    }

    /**
     * Enregistrer le retour d'un matériel. Remet à jour la quantité disponible et le statut.
     */
    public void enregistrerRetour(int idLocation, LocalDate dateRetourReelle) throws NotFoundException, BusinessException {
        try {
            Location loc = locationDAO.findById(idLocation);
            if (loc == null) {
                throw new NotFoundException("Location introuvable : id = " + idLocation);
            }
            if (Location.STATUT_RETOURNE.equals(loc.getStatut())) {
                throw new BusinessException("Cette location est déjà retournée.");
            }
            locationDAO.enregistrerRetour(idLocation, dateRetourReelle);
            // Réincrémenter la quantité disponible
            Materiel m = materielDAO.findById(loc.getIdMateriel());
            if (m != null) {
                m.setQuantiteDisponible(m.getQuantiteDisponible() + 1);
                materielDAO.update(m);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors du retour.", e);
        }
    }

    /**
     * Met à jour les locations en retard (date_retour_prevue < aujourd'hui et non retournées).
     * À appeler au chargement ou périodiquement.
     */
    public void mettreAJourRetards() {
        try {
            List<Location> enCours = locationDAO.findEnCours();
            LocalDate today = LocalDate.now();
            for (Location loc : enCours) {
                if (loc.getDateRetourPrevue().isBefore(today) && !Location.STATUT_EN_RETARD.equals(loc.getStatut())) {
                    locationDAO.updateStatut(loc.getIdLocation(), Location.STATUT_EN_RETARD);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la mise à jour des retards.", e);
        }
    }

    private LocationDTO toDTO(Location loc) {
        LocationDTO dto = new LocationDTO();
        dto.setIdLocation(loc.getIdLocation());
        dto.setIdClient(loc.getIdClient());
        dto.setIdMateriel(loc.getIdMateriel());
        dto.setDateLocation(loc.getDateLocation());
        dto.setDateRetourPrevue(loc.getDateRetourPrevue());
        dto.setDateRetourReelle(loc.getDateRetourReelle());
        dto.setStatut(loc.getStatut());
        try {
            Client c = clientDAO.findById(loc.getIdClient());
            if (c != null) {
                dto.setNomClient(c.getNom() + " " + c.getPrenom());
            }
            Materiel m = materielDAO.findById(loc.getIdMateriel());
            if (m != null) {
                dto.setNomMateriel(m.getNom());
            }
        } catch (SQLException ignored) {}
        return dto;
    }

    private List<LocationDTO> toDTOList(List<Location> list) throws SQLException {
        List<LocationDTO> result = new ArrayList<>();
        for (Location loc : list) {
            result.add(toDTO(loc));
        }
        return result;
    }
}
