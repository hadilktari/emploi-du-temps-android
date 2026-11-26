package com.example.emploidutemps.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.example.emploidutemps.model.Alerte;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** DAO : accès à la table "notification" (modèle Alerte). */
public class AlerteDAO extends BaseDAO {

    private static final String COLONNES = "id, id_utilisateur, message, date, lu";

    public AlerteDAO(Context context) {
        super(context);
    }

    public void ajouter(int idUtilisateur, String message) {
        String date = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(new Date());
        ContentValues valeurs = new ContentValues();
        valeurs.put("id_utilisateur", idUtilisateur);
        valeurs.put("message", message);
        valeurs.put("date", date);
        valeurs.put("lu", 0);
        db.insert("notification", null, valeurs);
    }

    private List<Alerte> liste(String sql, String[] args) {
        List<Alerte> resultat = new ArrayList<>();
        Cursor c = db.rawQuery(sql, args);
        while (c.moveToNext()) {
            resultat.add(new Alerte(c.getInt(0), c.getInt(1), c.getString(2),
                    c.getString(3), c.getInt(4) == 1));
        }
        c.close();
        return resultat;
    }

    public List<Alerte> getParUtilisateur(int idUtilisateur) {
        return liste("SELECT " + COLONNES + " FROM notification "
                        + "WHERE id_utilisateur = ? ORDER BY id DESC",
                new String[]{String.valueOf(idUtilisateur)});
    }

    public List<Alerte> getNonLues(int idUtilisateur) {
        return liste("SELECT " + COLONNES + " FROM notification "
                        + "WHERE id_utilisateur = ? AND lu = 0 ORDER BY id",
                new String[]{String.valueOf(idUtilisateur)});
    }

    public int compterNonLues(int idUtilisateur) {
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM notification "
                        + "WHERE id_utilisateur = ? AND lu = 0",
                new String[]{String.valueOf(idUtilisateur)});
        int n = 0;
        if (c.moveToFirst()) {
            n = c.getInt(0);
        }
        c.close();
        return n;
    }

    public void marquerToutesLues(int idUtilisateur) {
        ContentValues valeurs = new ContentValues();
        valeurs.put("lu", 1);
        db.update("notification", valeurs, "id_utilisateur = ?",
                new String[]{String.valueOf(idUtilisateur)});
    }
}