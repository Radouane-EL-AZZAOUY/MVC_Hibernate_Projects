package com.gestionlocation.dto;

public class ClientDTO {

    private int idClient;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;

    public ClientDTO() {}

    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    /** Affichage lisible dans les listes (ex. JComboBox). */
    @Override
    public String toString() {
        String n = (nom != null ? nom : "").trim();
        String p = (prenom != null ? prenom : "").trim();
        String name = (n + " " + p).trim();
        if (name.isEmpty()) {
            name = email != null ? email : "—";
        } else if (email != null && !email.isBlank()) {
            name += " (" + email + ")";
        }
        return name.isEmpty() ? "—" : name;
    }
}
