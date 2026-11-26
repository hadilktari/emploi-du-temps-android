package com.example.emploidutemps.dao;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Crée la base SQLite locale (un simple fichier dans le téléphone) et ses tables.
 * Au premier lancement, elle insère aussi des données de démonstration.
 */
public class MyDBHandler extends SQLiteOpenHelper {

    public static final String BASE_NOM = "emploi.db";
    public static final int BASE_VERSION = 2;

    private static MyDBHandler instance;

    /** Une seule instance partagée par tous les DAO. */
    public static synchronized MyDBHandler getInstance(Context context) {
        if (instance == null) {
            instance = new MyDBHandler(context.getApplicationContext());
        }
        return instance;
    }

    private MyDBHandler(Context context) {
        super(context, BASE_NOM, null, BASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE groupe ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nom TEXT NOT NULL)");

        db.execSQL("CREATE TABLE salle ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nom TEXT NOT NULL)");

        db.execSQL("CREATE TABLE utilisateur ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nom TEXT NOT NULL, "
                + "email TEXT NOT NULL UNIQUE, "
                + "mot_de_passe TEXT NOT NULL, "
                + "role TEXT NOT NULL, "
                + "telephone TEXT, "
                + "id_groupe INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE matiere ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nom TEXT NOT NULL, "
                + "id_enseignant INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE seance ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_matiere INTEGER NOT NULL, "
                + "id_groupe INTEGER NOT NULL, "
                + "id_salle INTEGER NOT NULL, "
                + "jour INTEGER NOT NULL, "
                + "heure_debut TEXT NOT NULL, "
                + "heure_fin TEXT NOT NULL, "
                + "type TEXT NOT NULL, "
                + "statut TEXT NOT NULL)");

        db.execSQL("CREATE TABLE notification ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_utilisateur INTEGER NOT NULL, "
                + "message TEXT NOT NULL, "
                + "date TEXT NOT NULL, "
                + "lu INTEGER NOT NULL DEFAULT 0)");

        donneesDemo(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int ancienne, int nouvelle) {
        db.execSQL("DROP TABLE IF EXISTS notification");
        db.execSQL("DROP TABLE IF EXISTS seance");
        db.execSQL("DROP TABLE IF EXISTS matiere");
        db.execSQL("DROP TABLE IF EXISTS utilisateur");
        db.execSQL("DROP TABLE IF EXISTS salle");
        db.execSQL("DROP TABLE IF EXISTS groupe");
        onCreate(db);
    }

    /** Données de démonstration : comptes de test, 18 étudiants par groupe, séances, notifications. */
    private void donneesDemo(SQLiteDatabase db) {
        db.execSQL("INSERT INTO groupe (nom) VALUES ('LI3-G1'), ('LI3-G2')");

        db.execSQL("INSERT INTO salle (nom) VALUES "
                + "('A3'), ('B4'), ('B7'), ('B12'), ('Amphi 2'), ('B14')");

        // Mots de passe en clair : acceptable pour un mini-projet.
        db.execSQL("INSERT INTO utilisateur (nom, email, mot_de_passe, role, telephone, id_groupe) VALUES "
                + "('Administration', 'admin@univ.tn', 'admin123', 'ADMIN', '20000000', 0), "
                + "('Mme Gharbi', 'gharbi@univ.tn', 'ens123', 'ENSEIGNANT', '20000001', 0), "
                + "('M. Trabelsi', 'trabelsi@univ.tn', 'ens123', 'ENSEIGNANT', '20000002', 0), "
                + "('Mme Jlassi', 'jlassi@univ.tn', 'ens123', 'ENSEIGNANT', '20000003', 0), "
                + "('M. Hamdi', 'hamdi@univ.tn', 'ens123', 'ENSEIGNANT', '20000004', 0), "
                + "('Amine Ben Ali', 'amine@univ.tn', 'etu123', 'ETUDIANT', '20000005', 2), "
                + "('Salma Mejri', 'salma@univ.tn', 'etu123', 'ETUDIANT', '20000006', 1)");

        // 17 étudiants de plus dans chaque groupe : avec Amine et Salma, cela fait 18 par groupe.
        String[] g2 = {"Yassine Trabelsi", "Rania Mejri", "Oussama Chebbi", "Ines Hammami",
                "Aziz Jebali", "Sarra Bouzid", "Khalil Mansouri", "Nour Ayari", "Firas Dridi",
                "Mariem Sassi", "Hedi Karoui", "Lina Ferchichi", "Wael Zouari",
                "Yasmine Gharsallah", "Bilel Nasri", "Cyrine Abidi", "Seif Tlili"};
        String[] g1 = {"Omar Bouazizi", "Hiba Khelifi", "Mehdi Saidi", "Asma Jaziri",
                "Anis Belhadj", "Emna Louati", "Tarek Ouerghi", "Rim Chaabane", "Zied Maaloul",
                "Ons Kacem", "Marwen Hajji", "Dorra Bensalem", "Ghassen Riahi",
                "Fatma Amri", "Slim Cherif", "Molka Baccouche", "Achraf Neji"};
        for (int i = 0; i < g2.length; i++) {
            db.execSQL("INSERT INTO utilisateur (nom, email, mot_de_passe, role, telephone, id_groupe) VALUES ('"
                    + g2[i] + "', 'g2etu" + (i + 1) + "@univ.tn', 'etu123', 'ETUDIANT', '2100" + (100 + i) + "', 2)");
        }
        for (int i = 0; i < g1.length; i++) {
            db.execSQL("INSERT INTO utilisateur (nom, email, mot_de_passe, role, telephone, id_groupe) VALUES ('"
                    + g1[i] + "', 'g1etu" + (i + 1) + "@univ.tn', 'etu123', 'ETUDIANT', '2200" + (100 + i) + "', 1)");
        }

        db.execSQL("INSERT INTO matiere (nom, id_enseignant) VALUES "
                + "('Programmation mobile', 2), ('Bases de données', 3), "
                + "('Réseaux', 4), ('Probabilités', 5)");

        // jour : 1 = lundi, 2 = mardi, 3 = mercredi, 4 = jeudi, 5 = vendredi
        // Les colonnes : matière, groupe, salle, jour, début, fin, type, statut
        db.execSQL("INSERT INTO seance (id_matiere, id_groupe, id_salle, jour, heure_debut, heure_fin, type, statut) VALUES "
                // Lundi
                + "(1, 1, 1, 1, '08:30', '10:00', 'COURS', 'NORMAL'), "
                + "(2, 1, 2, 1, '10:15', '11:45', 'COURS', 'NORMAL'), "
                + "(3, 2, 3, 1, '08:30', '10:00', 'COURS', 'NORMAL'), "
                + "(4, 2, 4, 1, '10:15', '11:45', 'COURS', 'NORMAL'), "
                // Mardi
                + "(3, 1, 1, 2, '08:30', '10:00', 'COURS', 'NORMAL'), "
                + "(4, 1, 2, 2, '13:30', '15:00', 'COURS', 'MODIFIEE'), "
                + "(1, 2, 3, 2, '08:30', '10:00', 'COURS', 'NORMAL'), "
                + "(2, 2, 4, 2, '13:30', '15:00', 'COURS', 'NORMAL'), "
                // Mercredi
                + "(1, 1, 5, 3, '10:15', '11:45', 'COURS', 'NORMAL'), "
                + "(2, 1, 1, 3, '13:30', '15:00', 'RATTRAPAGE', 'NORMAL'), "
                + "(2, 2, 6, 3, '10:15', '11:45', 'COURS', 'NORMAL'), "
                + "(1, 2, 3, 3, '13:30', '15:00', 'COURS', 'NORMAL'), "
                // Jeudi : groupe 1
                + "(4, 1, 1, 4, '08:30', '10:00', 'COURS', 'NORMAL'), "
                + "(3, 1, 2, 4, '10:15', '11:45', 'COURS', 'NORMAL'), "
                // Jeudi : groupe 2 (séances de démonstration avec badges)
                + "(1, 2, 4, 4, '08:30', '10:00', 'COURS', 'NORMAL'), "
                + "(2, 2, 1, 4, '10:15', '11:45', 'COURS', 'MODIFIEE'), "
                + "(3, 2, 5, 4, '13:30', '15:00', 'RATTRAPAGE', 'NORMAL'), "
                + "(4, 2, 3, 4, '15:15', '16:45', 'COURS', 'ABSENT'), "
                // Vendredi
                + "(1, 1, 6, 5, '09:00', '10:30', 'COURS', 'NORMAL'), "
                + "(2, 1, 2, 5, '13:30', '15:00', 'COURS', 'NORMAL'), "
                + "(3, 2, 3, 5, '08:30', '10:00', 'COURS', 'NORMAL'), "
                + "(4, 2, 4, 5, '13:30', '15:00', 'COURS', 'NORMAL')");

        db.execSQL("INSERT INTO notification (id_utilisateur, message, date, lu) VALUES "
                + "(6, 'Réseaux : séance de rattrapage jeudi à 13:30, Amphi 2.', '12/11 09:00', 0), "
                + "(6, 'Probabilités : la séance de jeudi 15:15 est annulée (enseignant absent).', '12/11 08:00', 0), "
                + "(6, 'Bases de données : la séance de jeudi 10:15 aura lieu en salle A3.', '12/11 07:30', 0), "
                + "(6, 'Programmation mobile : séance de vendredi à 09:00.', '11/11 18:00', 1), "
                + "(2, 'Programmation mobile : votre séance de jeudi 08:30 a lieu en salle B12.', '12/11 07:00', 0)");
    }
}