package com.gestionlocation.bo;

public class Materiel {

    public static final String ETAT_DISPONIBLE = "Disponible";
    public static final String ETAT_LOUE = "Loué";
    public static final String ETAT_MAINTENANCE = "Maintenance";

    private int idMateriel;
    private String nom;
    private String categorie;
    private int quantiteDisponible;
    private String etat;

    public Materiel() {}

    public Materiel(int idMateriel, String nom, String categorie, int quantiteDisponible, String etat) {
        this.idMateriel = idMateriel;
        this.nom = nom;
        this.categorie = categorie;
        this.quantiteDisponible = quantiteDisponible;
        this.etat = etat;
    }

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
}
