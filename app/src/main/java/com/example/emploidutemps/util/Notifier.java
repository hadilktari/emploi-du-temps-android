package com.example.emploidutemps.util;

import android.content.Context;

import com.example.emploidutemps.dao.AlerteDAO;
import com.example.emploidutemps.dao.UtilisateurDAO;
import com.example.emploidutemps.model.Seance;
import com.example.emploidutemps.model.Utilisateur;

import java.util.List;

/** Enregistre une alerte pour l'enseignant et pour chaque étudiant du groupe d'une séance. */
public class Notifier {

    public static void notifierConcernes(Context context, Seance seance, String message) {
        AlerteDAO alerteDAO = new AlerteDAO(context);

        // L'enseignant de la séance
        alerteDAO.ajouter(seance.getIdEnseignant(), message);

        // Tous les étudiants du groupe
        List<Utilisateur> etudiants =
                new UtilisateurDAO(context).getEtudiantsDuGroupe(seance.getIdGroupe());
        for (Utilisateur etudiant : etudiants) {
            alerteDAO.ajouter(etudiant.getId(), message);
        }
    }
}