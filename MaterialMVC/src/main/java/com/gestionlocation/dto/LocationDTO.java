package com.gestionlocation.dto;

import java.time.LocalDate;

public class LocationDTO {

    private int idLocation;
    private int idClient;
    private int idMateriel;
    private String nomClient;
    private String nomMateriel;
    private LocalDate dateLocation;
    private LocalDate dateRetourPrevue;
    private LocalDate dateRetourReelle;
    private String statut;

    public LocationDTO() {}

    public int getIdLocation() { return idLocation; }
    public void setIdLocation(int idLocation) { this.idLocation = idLocation; }
    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }
    public int getIdMateriel() { return idMateriel; }
    public void setIdMateriel(int idMateriel) { this.idMateriel = idMateriel; }
    public String getNomClient() { return nomClient; }
    public void setNomClient(String nomClient) { this.nomClient = nomClient; }
    public String getNomMateriel() { return nomMateriel; }
    public void setNomMateriel(String nomMateriel) { this.nomMateriel = nomMateriel; }
    public LocalDate getDateLocation() { return dateLocation; }
    public void setDateLocation(LocalDate dateLocation) { this.dateLocation = dateLocation; }
    public LocalDate getDateRetourPrevue() { return dateRetourPrevue; }
    public void setDateRetourPrevue(LocalDate dateRetourPrevue) { this.dateRetourPrevue = dateRetourPrevue; }
    public LocalDate getDateRetourReelle() { return dateRetourReelle; }
    public void setDateRetourReelle(LocalDate dateRetourReelle) { this.dateRetourReelle = dateRetourReelle; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}
