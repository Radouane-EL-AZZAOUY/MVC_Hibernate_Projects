package com.gestionlocation.bo;

import java.time.LocalDate;

public class Location {

    public static final String STATUT_EN_COURS = "EN_COURS";
    public static final String STATUT_RETOURNE = "RETOURNE";
    public static final String STATUT_EN_RETARD = "EN_RETARD";

    private int idLocation;
    private int idClient;
    private int idMateriel;
    private LocalDate dateLocation;
    private LocalDate dateRetourPrevue;
    private LocalDate dateRetourReelle;
    private String statut;

    public Location() {}

    public int getIdLocation() { return idLocation; }
    public void setIdLocation(int idLocation) { this.idLocation = idLocation; }
    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }
    public int getIdMateriel() { return idMateriel; }
    public void setIdMateriel(int idMateriel) { this.idMateriel = idMateriel; }
    public LocalDate getDateLocation() { return dateLocation; }
    public void setDateLocation(LocalDate dateLocation) { this.dateLocation = dateLocation; }
    public LocalDate getDateRetourPrevue() { return dateRetourPrevue; }
    public void setDateRetourPrevue(LocalDate dateRetourPrevue) { this.dateRetourPrevue = dateRetourPrevue; }
    public LocalDate getDateRetourReelle() { return dateRetourReelle; }
    public void setDateRetourReelle(LocalDate dateRetourReelle) { this.dateRetourReelle = dateRetourReelle; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}
