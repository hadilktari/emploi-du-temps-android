package com.example.emploidutemps.controller;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.emploidutemps.R;
import com.example.emploidutemps.dao.GroupeDAO;
import com.example.emploidutemps.dao.MatiereDAO;
import com.example.emploidutemps.dao.SeanceDAO;
import com.example.emploidutemps.dao.UtilisateurDAO;
import com.example.emploidutemps.model.Groupe;
import com.example.emploidutemps.model.Utilisateur;

import java.util.List;

/** Écran de l'administrateur : ajouter et supprimer des enseignants et des étudiants. */
public class GestionUtilisateursActivity extends AppCompatActivity {

    private Spinner spRole;
    private Spinner spGroupe;
    private EditText etNom;
    private EditText etEmail;
    private EditText etMdp;
    private EditText etTel;
    private EditText etMatiere;
    private ListView lvUtilisateurs;
    private UtilisateurDAO utilisateurDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_utilisateurs);

        utilisateurDAO = new UtilisateurDAO(this);

        spRole = findViewById(R.id.sp_role);
        spGroupe = findViewById(R.id.sp_groupe);
        etNom = findViewById(R.id.et_nom);
        etEmail = findViewById(R.id.et_email);
        etMdp = findViewById(R.id.et_mdp);
        etTel = findViewById(R.id.et_tel);
        etMatiere = findViewById(R.id.et_matiere);
        lvUtilisateurs = findViewById(R.id.lv_utilisateurs);

        // Choix du rôle : Étudiant (position 0) ou Enseignant (position 1)
        ArrayAdapter<CharSequence> adapterRole = ArrayAdapter.createFromResource(this,
                R.array.roles, android.R.layout.simple_spinner_item);
        adapterRole.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spRole.setAdapter(adapterRole);

        // Choix du groupe (pour un étudiant)
        List<Groupe> groupes = new GroupeDAO(this).getTous();
        ArrayAdapter<Groupe> adapterGroupe = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, groupes);
        adapterGroupe.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spGroupe.setAdapter(adapterGroupe);

        // Écouteur explicite (classe anonyme) : un étudiant choisit un groupe,
        // un enseignant saisit sa matière
        spRole.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    spGroupe.setVisibility(View.VISIBLE);
                    etMatiere.setVisibility(View.GONE);
                } else {
                    spGroupe.setVisibility(View.GONE);
                    etMatiere.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Écouteur explicite (classe anonyme) : un appui long supprime l'utilisateur
        lvUtilisateurs.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view,
                                           int position, long id) {
                Utilisateur u = (Utilisateur) parent.getItemAtPosition(position);
                supprimerUtilisateur(u);
                return true;
            }
        });

        rechargerListe();
    }

    /** Affiche tous les enseignants et étudiants : nom en gras, rôle et e-mail dessous. */
    private void rechargerListe() {
        List<Utilisateur> liste = utilisateurDAO.getNonAdmins();
        lvUtilisateurs.setAdapter(new ArrayAdapter<Utilisateur>(this,
                android.R.layout.simple_list_item_2, android.R.id.text1, liste) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View vue = super.getView(position, convertView, parent);
                Utilisateur u = getItem(position);
                ((TextView) vue.findViewById(android.R.id.text1)).setText(u.getNom());
                ((TextView) vue.findViewById(android.R.id.text2))
                        .setText(u.getRole() + " · " + u.getEmail());
                return vue;
            }
        });
    }

    // ---- Écouteur « implicite » : android:onClick="ajouterUtilisateur" ----

    public void ajouterUtilisateur(View v) {
        String nom = etNom.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String mdp = etMdp.getText().toString().trim();
        String tel = etTel.getText().toString().trim();
        String matiere = etMatiere.getText().toString().trim();
        boolean enseignant = spRole.getSelectedItemPosition() == 1;

        if (nom.isEmpty() || email.isEmpty() || mdp.isEmpty()
                || (enseignant && matiere.isEmpty())) {
            Toast.makeText(this, R.string.erreur_utilisateur, Toast.LENGTH_SHORT).show();
            return;
        }
        if (utilisateurDAO.emailExiste(email)) {
            Toast.makeText(this, R.string.erreur_email_existe, Toast.LENGTH_SHORT).show();
            return;
        }

        if (enseignant) {
            long idEnseignant = utilisateurDAO.inserer(new Utilisateur(0, nom, email, mdp,
                    Utilisateur.ENSEIGNANT, tel, 0));
            // L'enseignant reçoit sa matière
            new MatiereDAO(this).inserer(matiere, (int) idEnseignant);
        } else {
            Groupe groupe = (Groupe) spGroupe.getSelectedItem();
            utilisateurDAO.inserer(new Utilisateur(0, nom, email, mdp,
                    Utilisateur.ETUDIANT, tel, groupe.getId()));
        }

        Toast.makeText(this, R.string.ajoute, Toast.LENGTH_SHORT).show();
        etNom.setText("");
        etEmail.setText("");
        etMdp.setText("");
        etTel.setText("");
        etMatiere.setText("");
        rechargerListe();
    }

    private void supprimerUtilisateur(Utilisateur u) {
        if (Utilisateur.ENSEIGNANT.equals(u.getRole())) {
            // On ne supprime pas un enseignant qui a encore des séances
            if (!new SeanceDAO(this).getParEnseignant(u.getId()).isEmpty()) {
                Toast.makeText(this, R.string.erreur_ens_seances, Toast.LENGTH_LONG).show();
                return;
            }
            new MatiereDAO(this).supprimerParEnseignant(u.getId());
        }
        utilisateurDAO.supprimer(u.getId());
        Toast.makeText(this, R.string.supprime, Toast.LENGTH_SHORT).show();
        rechargerListe();
    }
}