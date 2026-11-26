package com.example.emploidutemps.model;

/** Modèle : une matière, enseignée par un enseignant. */
public class Matiere {

    private int id;
    private String nom;
    private int idEnseignant;
    private String enseignantNom;

    public Matiere(int id, String nom, int idEnseignant, String enseignantNom) {
        this.id = id;
        this.nom = nom;
        this.idEnseignant = idEnseignant;
        this.enseignantNom = enseignantNom;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public int getIdEnseignant() { return idEnseignant; }
    public String getEnseignantNom() { return enseignantNom; }

    /** Affiché dans les listes déroulantes. */
    @Override
    public String toString() {
        return nom + " (" + enseignantNom + ")";
    }
}