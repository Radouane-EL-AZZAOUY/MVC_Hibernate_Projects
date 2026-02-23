package com.gestionlocation.dto;

public class MaterielDTO {

    private int idMateriel;
    private String nom;
    private String categorie;
    private int quantiteDisponible;
    private String etat;

    public MaterielDTO() {}

    public int getIdMateriel() { return idMateriel; }
    public void setIdMateriel(int idMateriel) { this.idMateriel = idMateriel; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }
    public int getQuantiteDisponible() { return quantiteDisponible; }
    public void setQuantiteDisponible(int quantiteDisponible) { this.quantiteDisponible = quantiteDisponible; }
    public String getEtat() { return etat; }
    public void setEtat(String etat) { this.etat = etat; }

    /** Affichage lisible dans les listes (ex. JComboBox). */
    @Override
    public String toString() {
        String n = nom != null ? nom : "—";
        String c = categorie != null ? categorie : "";
        String s = n + (c.isEmpty() ? "" : " - " + c) + " (dispo: " + quantiteDisponible + ")";
        return s;
    }
}
