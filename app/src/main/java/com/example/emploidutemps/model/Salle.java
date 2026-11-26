package com.example.emploidutemps.model;

/** Modèle : une salle de cours. */
public class Salle {

    private int id;
    private String nom;

    public Salle(int id, String nom) {
        this.id = id;
        this.nom = nom;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }

    @Override
    public String toString() {
        return nom;
    }
}