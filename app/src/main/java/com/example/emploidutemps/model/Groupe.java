package com.example.emploidutemps.model;

/** Modèle : un groupe d'étudiants (par exemple LI3-G2). */
public class Groupe {

    private int id;
    private String nom;

    public Groupe(int id, String nom) {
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