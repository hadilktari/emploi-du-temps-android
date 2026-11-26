package com.example.emploidutemps.dao;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

/**
 * Classe de base des DAO. open() correspond à la « connexion » à la base :
 * getWritableDatabase() ouvre le fichier SQLite (le crée au premier appel).
 */
public abstract class BaseDAO {

    //Abstract veut dire une classe qu'on ne peut pas utiliser
    // toute seule,elle sert seulement de base pour d'autres classes.
    protected final MyDBHandler helper;
    protected SQLiteDatabase db;

    public BaseDAO(Context context) {
        helper = MyDBHandler.getInstance(context);
        open();
    }

    public void open() {
        db = helper.getWritableDatabase();
    }
}