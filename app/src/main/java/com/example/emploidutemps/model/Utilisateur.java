package com.example.emploidutemps.model;

public class Utilisateur {

    public static final String ADMIN = "ADMIN";
    public static final String ENSEIGNANT = "ENSEIGNANT";
    public static final String ETUDIANT = "ETUDIANT";

    private int id;
    private String nom;
    private String email;
    private String motDePasse;
    private String role;
    private String telephone;
    private int idGroupe;

    public Utilisateur(int id, String nom, String email, String motDePasse,
                       String role, String telephone, int idGroupe) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.role = role;
        this.telephone = telephone;
        this.idGroupe = idGroupe;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getEmail() { return email; }
    public String getMotDePasse() { return motDePasse; }
    public String getRole() { return role; }
    public String getTelephone() { return telephone; }
    public int getIdGroupe() { return idGroupe; }

    @Override
    public String toString() {
        return nom;
    }
}