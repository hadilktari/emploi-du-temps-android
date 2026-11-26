package com.example.emploidutemps.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.example.emploidutemps.model.Matiere;

import java.util.ArrayList;
import java.util.List;

/** DAO : accès à la table "matiere" (chaque matière a un enseignant). */
public class MatiereDAO extends BaseDAO {

    public MatiereDAO(Context context) {
        super(context);
    }

    public List<Matiere> getToutes() {
        List<Matiere> resultat = new ArrayList<>();
        Cursor c = db.rawQuery("SELECT m.id, m.nom, m.id_enseignant, u.nom "
                + "FROM matiere m JOIN utilisateur u ON m.id_enseignant = u.id "
                + "ORDER BY m.nom", null);
        while (c.moveToNext()) {
            resultat.add(new Matiere(c.getInt(0), c.getString(1), c.getInt(2), c.getString(3)));
        }
        c.close();
        return resultat;
    }

    public long inserer(String nom, int idEnseignant) {
        ContentValues valeurs = new ContentValues();
        valeurs.put("nom", nom);
        valeurs.put("id_enseignant", idEnseignant);
        return db.insert("matiere", null, valeurs);
    }

    public int supprimerParEnseignant(int idEnseignant) {
        return db.delete("matiere", "id_enseignant = ?",
                new String[]{String.valueOf(idEnseignant)});
    }
}