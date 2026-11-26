package com.example.emploidutemps.dao;

import android.content.Context;
import android.database.Cursor;

import com.example.emploidutemps.model.Salle;

import java.util.ArrayList;
import java.util.List;

/** DAO : accès à la table "salle". */
public class SalleDAO extends BaseDAO {

    public SalleDAO(Context context) {
        super(context);
    }

    public List<Salle> getToutes() {
        List<Salle> resultat = new ArrayList<>();
        Cursor c = db.rawQuery("SELECT id, nom FROM salle ORDER BY nom", null);
        while (c.moveToNext()) {
            resultat.add(new Salle(c.getInt(0), c.getString(1)));
        }
        c.close();
        return resultat;
    }
}