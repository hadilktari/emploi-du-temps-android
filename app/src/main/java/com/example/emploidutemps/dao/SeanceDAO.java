package com.example.emploidutemps.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.example.emploidutemps.model.Seance;

import java.util.ArrayList;
import java.util.List;

/** DAO : accès à la table "seance" (avec les jointures matière, enseignant, groupe, salle). */
public class SeanceDAO extends BaseDAO {

    private static final String SELECT =
            "SELECT s.id, s.id_matiere, s.id_groupe, s.id_salle, s.jour, "
                    + "s.heure_debut, s.heure_fin, s.type, s.statut, "
                    + "m.nom, m.id_enseignant, u.nom, g.nom, sa.nom "
                    + "FROM seance s "
                    + "JOIN matiere m ON s.id_matiere = m.id "
                    + "JOIN utilisateur u ON m.id_enseignant = u.id "
                    + "JOIN groupe g ON s.id_groupe = g.id "
                    + "JOIN salle sa ON s.id_salle = sa.id ";

    private static final String ORDRE = " ORDER BY s.jour, s.heure_debut";

    public SeanceDAO(Context context) {
        super(context);
    }

    private Seance depuisCurseur(Cursor c) {
        Seance s = new Seance(c.getInt(0), c.getInt(1), c.getInt(2), c.getInt(3), c.getInt(4),
                c.getString(5), c.getString(6), c.getString(7), c.getString(8));
        s.setDetails(c.getString(9), c.getInt(10), c.getString(11),
                c.getString(12), c.getString(13));
        return s;
    }

    private List<Seance> liste(String sql, String[] args) {
        List<Seance> resultat = new ArrayList<>();
        Cursor c = db.rawQuery(sql, args);
        while (c.moveToNext()) {
            resultat.add(depuisCurseur(c));
        }
        c.close();
        return resultat;
    }

    public List<Seance> getToutes() {
        return liste(SELECT + ORDRE, null);
    }

    public List<Seance> getParGroupeEtJour(int idGroupe, int jour) {
        return liste(SELECT + "WHERE s.id_groupe = ? AND s.jour = ?" + ORDRE,
                new String[]{String.valueOf(idGroupe), String.valueOf(jour)});
    }

    public List<Seance> getParEnseignant(int idEnseignant) {
        return liste(SELECT + "WHERE m.id_enseignant = ?" + ORDRE,
                new String[]{String.valueOf(idEnseignant)});
    }

    public Seance getParId(int id) {
        List<Seance> resultat = liste(SELECT + "WHERE s.id = ?",
                new String[]{String.valueOf(id)});
        return resultat.isEmpty() ? null : resultat.get(0);
    }

    private ContentValues valeurs(Seance s) {
        ContentValues v = new ContentValues();
        v.put("id_matiere", s.getIdMatiere());
        v.put("id_groupe", s.getIdGroupe());
        v.put("id_salle", s.getIdSalle());
        v.put("jour", s.getJour());
        v.put("heure_debut", s.getHeureDebut());
        v.put("heure_fin", s.getHeureFin());
        v.put("type", s.getType());
        v.put("statut", s.getStatut());
        return v;
    }

    public long inserer(Seance s) {
        return db.insert("seance", null, valeurs(s));
    }

    public int modifier(Seance s) {
        return db.update("seance", valeurs(s), "id = ?",
                new String[]{String.valueOf(s.getId())});
    }

    public int supprimer(int id) {
        return db.delete("seance", "id = ?", new String[]{String.valueOf(id)});
    }
}