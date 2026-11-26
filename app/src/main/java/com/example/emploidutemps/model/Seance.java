package com.example.emploidutemps.model;

/** Modèle : une séance de l'emploi du temps. */
public class Seance {

    public static final String TYPE_COURS = "COURS";
    public static final String TYPE_RATTRAPAGE = "RATTRAPAGE";

    public static final String STATUT_NORMAL = "NORMAL";
    public static final String STATUT_MODIFIEE = "MODIFIEE";
    public static final String STATUT_ABSENT = "ABSENT";

    private int id;
    private int idMatiere;
    private int idGroupe;
    private int idSalle;
    private int jour; // 1 = lundi ... 6 = samedi
    private String heureDebut;
    private String heureFin;
    private String type;
    private String statut;

    // Informations venant des jointures (lecture seule)
    private String matiereNom;
    private int idEnseignant;
    private String enseignantNom;
    private String groupeNom;
    private String salleNom;

    public Seance(int id, int idMatiere, int idGroupe, int idSalle, int jour,
                  String heureDebut, String heureFin, String type, String statut) {
        this.id = id;
        this.idMatiere = idMatiere;
        this.idGroupe = idGroupe;
        this.idSalle = idSalle;
        this.jour = jour;
        this.heureDebut = heureDebut;
        this.heureFin = heureFin;
        this.type = type;
        this.statut = statut;
    }

    public void setDetails(String matiereNom, int idEnseignant, String enseignantNom,
                           String groupeNom, String salleNom) {
        this.matiereNom = matiereNom;
        this.idEnseignant = idEnseignant;
        this.enseignantNom = enseignantNom;
        this.groupeNom = groupeNom;
        this.salleNom = salleNom;
    }

    public int getId() { return id; }
    public int getIdMatiere() { return idMatiere; }
    public int getIdGroupe() { return idGroupe; }
    public int getIdSalle() { return idSalle; }
    public int getJour() { return jour; }
    public String getHeureDebut() { return heureDebut; }
    public String getHeureFin() { return heureFin; }
    public String getType() { return type; }
    public String getStatut() { return statut; }
    public String getMatiereNom() { return matiereNom; }
    public int getIdEnseignant() { return idEnseignant; }
    public String getEnseignantNom() { return enseignantNom; }
    public String getGroupeNom() { return groupeNom; }
    public String getSalleNom() { return salleNom; }
}