package com.example.emploidutemps.model;

/** Modèle : une notification enregistrée pour un utilisateur (table "notification"). */
public class Alerte {

    private int id;
    private int idUtilisateur;
    private String message;
    private String date;
    private boolean lue;

    public Alerte(int id, int idUtilisateur, String message, String date, boolean lue) {
        this.id = id;
        this.idUtilisateur = idUtilisateur;
        this.message = message;
        this.date = date;
        this.lue = lue;
    }

    public int getId() { return id; }
    public int getIdUtilisateur() { return idUtilisateur; }
    public String getMessage() { return message; }
    public String getDate() { return date; }
    public boolean isLue() { return lue; }
}