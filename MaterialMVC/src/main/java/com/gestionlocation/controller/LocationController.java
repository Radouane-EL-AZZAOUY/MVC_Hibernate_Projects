package com.gestionlocation.controller;

import com.gestionlocation.dto.LocationDTO;
import com.gestionlocation.exception.BusinessException;
import com.gestionlocation.exception.NotFoundException;
import com.gestionlocation.service.LocationService;

import java.time.LocalDate;
import java.util.List;

public class LocationController {

    private final LocationService locationService = new LocationService();

    public List<LocationDTO> getAllLocations() {
        return locationService.findAll();
    }

    public List<LocationDTO> getLocationsEnCours() {
        locationService.mettreAJourRetards();
        return locationService.findEnCours();
    }

    public List<LocationDTO> getLocationsEnRetard() {
        locationService.mettreAJourRetards();
        return locationService.findEnRetard();
    }

    public LocationDTO getLocationById(int id) throws NotFoundException {
        return locationService.findById(id);
    }

    public void creerLocation(int idClient, int idMateriel, LocalDate dateLocation, LocalDate dateRetourPrevue) throws NotFoundException, BusinessException {
        locationService.creerLocation(idClient, idMateriel, dateLocation, dateRetourPrevue);
    }

    public void enregistrerRetour(int idLocation, LocalDate dateRetourReelle) throws NotFoundException, BusinessException {
        locationService.enregistrerRetour(idLocation, dateRetourReelle);
    }
}
