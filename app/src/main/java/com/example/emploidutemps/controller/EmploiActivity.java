package com.example.emploidutemps.controller;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.emploidutemps.R;
import com.example.emploidutemps.adapter.SeanceAdapter;
import com.example.emploidutemps.dao.AlerteDAO;
import com.example.emploidutemps.dao.GroupeDAO;
import com.example.emploidutemps.dao.SeanceDAO;
import com.example.emploidutemps.dao.UtilisateurDAO;
import com.example.emploidutemps.model.Groupe;
import com.example.emploidutemps.model.Seance;
import com.example.emploidutemps.model.Utilisateur;
import com.example.emploidutemps.util.NotificationHelper;

import java.util.List;

/** Écran Emploi du temps, commun à l'étudiant (son groupe) et à l'enseignant (ses séances). */
public class EmploiActivity extends AppCompatActivity {

    public static final String EXTRA_USER_ID = "user_id";

    private Utilisateur utilisateur;
    private ListView lvSeances;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emploi);

        int id = getIntent().getIntExtra(EXTRA_USER_ID, -1);
        utilisateur = new UtilisateurDAO(this).getParId(id);
        if (utilisateur == null) {
            finish();
            return;
        }

        TextView tvBienvenue = findViewById(R.id.tv_bienvenue);
        TextView tvTitre = findViewById(R.id.tv_titre);
        TextView tvSousTitre = findViewById(R.id.tv_sous_titre);
        Spinner spJour = findViewById(R.id.sp_jour);
        lvSeances = findViewById(R.id.lv_seances);
        lvSeances.setEmptyView(findViewById(R.id.tv_vide));

        tvBienvenue.setText(getString(R.string.bonjour, utilisateur.getNom()));

        if (Utilisateur.ETUDIANT.equals(utilisateur.getRole())) {
            preparerEtudiant(tvTitre, tvSousTitre, spJour);
        } else {
            preparerEnseignant(tvTitre, tvSousTitre, spJour);
        }

        // Demande l'autorisation de notifier (Android 13 et plus), puis affiche la notification
        if (Build.VERSION.SDK_INT >= 33) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
        NotificationHelper.afficherNonLues(this, utilisateur.getId());
    }

    private void preparerEtudiant(TextView tvTitre, TextView tvSousTitre, Spinner spJour) {
        tvTitre.setText(R.string.titre_emploi_etudiant);
        Groupe groupe = new GroupeDAO(this).getParId(utilisateur.getIdGroupe());
        if (groupe != null) {
            tvSousTitre.setText(groupe.getNom());
        }

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.jours, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spJour.setAdapter(adapter);
        spJour.setSelection(3); // jeudi : jour des séances de démonstration

        // Écouteur explicite (classe anonyme) : affiche les séances du jour choisi
        spJour.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                List<Seance> seances = new SeanceDAO(EmploiActivity.this)
                        .getParGroupeEtJour(utilisateur.getIdGroupe(), position + 1);
                lvSeances.setAdapter(new SeanceAdapter(EmploiActivity.this, seances));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void preparerEnseignant(TextView tvTitre, TextView tvSousTitre, Spinner spJour) {
        tvTitre.setText(R.string.titre_emploi_enseignant);
        spJour.setVisibility(View.GONE);

        List<Seance> seances = new SeanceDAO(this).getParEnseignant(utilisateur.getId());
        lvSeances.setAdapter(new SeanceAdapter(this, seances));

        // Un clic sur une séance affiche la liste des étudiants du groupe
        lvSeances.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Seance s = (Seance) parent.getItemAtPosition(position);
                afficherEtudiants(s);
            }
        });
    }

    private void afficherEtudiants(Seance s) {
        List<Utilisateur> etudiants = new UtilisateurDAO(this).getEtudiantsDuGroupe(s.getIdGroupe());
        ArrayAdapter<Utilisateur> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, etudiants);
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.titre_etudiants_dialog,
                        s.getGroupeNom(), etudiants.size()))
                .setAdapter(adapter, null)
                .setPositiveButton(R.string.fermer, null)
                .show();
    }

    // ---- Écouteurs « implicites » : android:onClick dans le layout ----

    public void deconnexion(View v) {
        finish(); // retour à l'écran de connexion
    }

    public void ouvrirNotifications(View v) {
        // Intent explicite : navigation vers l'écran Notifications
        Intent intent = new Intent(this, NotificationsActivity.class);
        intent.putExtra(EXTRA_USER_ID, utilisateur.getId());
        startActivity(intent);
    }

    /** Met à jour le nombre de notifications non lues sur le bouton. */
    @Override
    protected void onResume() {
        super.onResume();
        if (utilisateur != null) {
            Button b = findViewById(R.id.btn_notifications);
            int n = new AlerteDAO(this).compterNonLues(utilisateur.getId());
            if (n > 0) {
                b.setText(getString(R.string.notifications_nb, n));
            } else {
                b.setText(R.string.btn_notifications);
            }
        }
    }

    /** Intent implicite : ouvre l'application e-mail avec le destinataire déjà rempli. */
    public void ecrireScolarite(View v) {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:"));
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{getString(R.string.email_scolarite)});
        intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.objet_mail));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.erreur_mail, Toast.LENGTH_LONG).show();
        }
    }
}