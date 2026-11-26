package com.example.emploidutemps.dao;

import android.content.Context;
import android.database.Cursor;

import com.example.emploidutemps.model.Groupe;

import java.util.ArrayList;
import java.util.List;

/** DAO : accès à la table "groupe". */
public class GroupeDAO extends BaseDAO {

    public GroupeDAO(Context context) {
        super(context);
    }

    public List<Groupe> getTous() {
        List<Groupe> resultat = new ArrayList<>();
        Cursor c = db.rawQuery("SELECT id, nom FROM groupe ORDER BY nom", null);
        while (c.moveToNext()) {
            resultat.add(new Groupe(c.getInt(0), c.getString(1)));
        }
        c.close();
        return resultat;
    }

    public Groupe getParId(int id) {
        Cursor c = db.rawQuery("SELECT id, nom FROM groupe WHERE id = ?",
                new String[]{String.valueOf(id)});
        Groupe g = null;
        if (c.moveToFirst()) {
            g = new Groupe(c.getInt(0), c.getString(1));
        }
        c.close();
        return g;
    }
}