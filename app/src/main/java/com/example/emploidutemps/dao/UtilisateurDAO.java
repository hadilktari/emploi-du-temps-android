package com.example.emploidutemps.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.example.emploidutemps.model.Utilisateur;

import java.util.ArrayList;
import java.util.List;

/** DAO : accès à la table "utilisateur". */
public class UtilisateurDAO extends BaseDAO {

    private static final String COLONNES =
            "id, nom, email, mot_de_passe, role, telephone, id_groupe";

    public UtilisateurDAO(Context context) {
        super(context);
    }

    private Utilisateur depuisCurseur(Cursor c) {
        return new Utilisateur(c.getInt(0), c.getString(1), c.getString(2),
                c.getString(3), c.getString(4), c.getString(5), c.getInt(6));
    }

    private List<Utilisateur> liste(String sql, String[] args) {
        List<Utilisateur> resultat = new ArrayList<>();
        Cursor c = db.rawQuery(sql, args);
        while (c.moveToNext()) {
            resultat.add(depuisCurseur(c));
        }
        c.close();
        return resultat;
    }

    /** Retourne l'utilisateur si l'e-mail et le mot de passe sont corrects, sinon null. */
    public Utilisateur authentifier(String email, String motDePasse) {
        Cursor c = db.rawQuery("SELECT " + COLONNES
                        //Les ? sont remplacés par les valeurs du tableau :
                        // c'est plus sûr que de coller
                        // le texte dans la requête (ça évite les injections SQL).
                        + " FROM utilisateur WHERE email = ? AND mot_de_passe = ?",
                new String[]{email, motDePasse});
        Utilisateur u = null;
        if (c.moveToFirst()) {
            u = depuisCurseur(c);
        }
        c.close();
        return u;
    }

    public Utilisateur getParId(int id) {
        //rawQuerry parcours ligne par ligne
        Cursor c = db.rawQuery("SELECT " + COLONNES + " FROM utilisateur WHERE id = ?",
                new String[]{String.valueOf(id)});
        Utilisateur u = null;
        if (c.moveToFirst()) {
            u = depuisCurseur(c);
        }
        c.close();
        return u;
    }

    public List<Utilisateur> getParRole(String role) {
        return liste("SELECT " + COLONNES + " FROM utilisateur WHERE role = ? ORDER BY nom",
                new String[]{role});
    }

    public List<Utilisateur> getEtudiantsDuGroupe(int idGroupe) {
        return liste("SELECT " + COLONNES + " FROM utilisateur "
                        + "WHERE role = 'ETUDIANT' AND id_groupe = ? ORDER BY nom",
                new String[]{String.valueOf(idGroupe)});
    }

    /** Enseignants et étudiants (tout sauf l'administrateur). */
    public List<Utilisateur> getNonAdmins() {
        return liste("SELECT " + COLONNES + " FROM utilisateur "
                + "WHERE role <> 'ADMIN' ORDER BY role, nom", null);
    }

    public boolean emailExiste(String email) {
        Cursor c = db.rawQuery("SELECT id FROM utilisateur WHERE email = ?",
                new String[]{email});
        boolean existe = c.moveToFirst();
        c.close();
        return existe;
    }

    public long inserer(Utilisateur u) {
        ContentValues valeurs = new ContentValues();
        valeurs.put("nom", u.getNom());
        valeurs.put("email", u.getEmail());
        valeurs.put("mot_de_passe", u.getMotDePasse());
        valeurs.put("role", u.getRole());
        valeurs.put("telephone", u.getTelephone());
        valeurs.put("id_groupe", u.getIdGroupe());
        return db.insert("utilisateur", null, valeurs);
    }

    /** Supprime l'utilisateur et ses notifications. */
    public int supprimer(int id) {
        db.delete("notification", "id_utilisateur = ?", new String[]{String.valueOf(id)});
        return db.delete("utilisateur", "id = ?", new String[]{String.valueOf(id)});
    }
}