package com.example.emploidutemps.controller;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.emploidutemps.R;
import com.example.emploidutemps.dao.GroupeDAO;
import com.example.emploidutemps.dao.MatiereDAO;
import com.example.emploidutemps.dao.SalleDAO;
import com.example.emploidutemps.dao.SeanceDAO;
import com.example.emploidutemps.model.Groupe;
import com.example.emploidutemps.model.Matiere;
import com.example.emploidutemps.model.Salle;
import com.example.emploidutemps.model.Seance;
import com.example.emploidutemps.util.Notifier;

import java.util.List;

/**
 * Ajouter, modifier ou supprimer une séance.
 * À chaque changement important, l'enseignant et les étudiants du groupe sont notifiés.
 */
public class FormSeanceActivity extends AppCompatActivity {

    public static final String EXTRA_SEANCE_ID = "seance_id";

    // Même ordre que les tableaux types et statuts de strings.xml
    private static final String[] TYPES = {Seance.TYPE_COURS, Seance.TYPE_RATTRAPAGE};
    private static final String[] STATUTS = {Seance.STATUT_NORMAL, Seance.STATUT_MODIFIEE,
            Seance.STATUT_ABSENT};

    private Spinner spMatiere, spGroupe, spSalle, spJour, spType, spStatut;
    private EditText etDebut, etFin;
    private Button btnSupprimer;

    private SeanceDAO seanceDao;
    private List<Matiere> matieres;
    private List<Groupe> groupes;
    private List<Salle> salles;
    private String[] jours;
    private Seance ancienne; // null quand on ajoute une nouvelle séance

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form_seance);

        seanceDao = new SeanceDAO(this);
        matieres = new MatiereDAO(this).getToutes();
        groupes = new GroupeDAO(this).getTous();
        salles = new SalleDAO(this).getToutes();
        jours = getResources().getStringArray(R.array.jours);

        if (matieres.isEmpty() || groupes.isEmpty() || salles.isEmpty()) {
            Toast.makeText(this, R.string.erreur_donnees_manquantes, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        spMatiere = findViewById(R.id.sp_matiere);
        spGroupe = findViewById(R.id.sp_groupe);
        spSalle = findViewById(R.id.sp_salle);
        spJour = findViewById(R.id.sp_jour);
        spType = findViewById(R.id.sp_type);
        spStatut = findViewById(R.id.sp_statut);
        etDebut = findViewById(R.id.et_debut);
        etFin = findViewById(R.id.et_fin);
        btnSupprimer = findViewById(R.id.btn_supprimer);

        remplir(spMatiere, matieres);
        remplir(spGroupe, groupes);
        remplir(spSalle, salles);
        remplirTableau(spJour, R.array.jours);
        remplirTableau(spType, R.array.types);
        remplirTableau(spStatut, R.array.statuts);

        int idSeance = getIntent().getIntExtra(EXTRA_SEANCE_ID, 0);
        if (idSeance > 0) {
            ancienne = seanceDao.getParId(idSeance);
        }
        if (ancienne != null) {
            remplirFormulaire();
            btnSupprimer.setVisibility(View.VISIBLE);
        }
    }

    private <T> void remplir(Spinner spinner, List<T> donnees) {
        ArrayAdapter<T> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, donnees);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void remplirTableau(Spinner spinner, int tableauRes) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                tableauRes, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    /** Pré-remplit le formulaire avec la séance à modifier. */
    private void remplirFormulaire() {
        for (int i = 0; i < matieres.size(); i++) {
            if (matieres.get(i).getId() == ancienne.getIdMatiere()) {
                spMatiere.setSelection(i);
            }
        }
        for (int i = 0; i < groupes.size(); i++) {
            if (groupes.get(i).getId() == ancienne.getIdGroupe()) {
                spGroupe.setSelection(i);
            }
        }
        for (int i = 0; i < salles.size(); i++) {
            if (salles.get(i).getId() == ancienne.getIdSalle()) {
                spSalle.setSelection(i);
            }
        }
        spJour.setSelection(ancienne.getJour() - 1);
        for (int i = 0; i < TYPES.length; i++) {
            if (TYPES[i].equals(ancienne.getType())) {
                spType.setSelection(i);
            }
        }
        for (int i = 0; i < STATUTS.length; i++) {
            if (STATUTS[i].equals(ancienne.getStatut())) {
                spStatut.setSelection(i);
            }
        }
        etDebut.setText(ancienne.getHeureDebut());
        etFin.setText(ancienne.getHeureFin());
    }

    private boolean heureValide(String heure) {
        return heure.matches("([01]\\d|2[0-3]):[0-5]\\d");
    }

    /** Appelé depuis le XML (android:onClick="enregistrer"). */
    public void enregistrer(View vue) {
        String debut = etDebut.getText().toString().trim();
        String fin = etFin.getText().toString().trim();
        if (!heureValide(debut) || !heureValide(fin) || debut.compareTo(fin) >= 0) {
            Toast.makeText(this, R.string.erreur_horaire, Toast.LENGTH_LONG).show();
            return;
        }

        Matiere matiere = matieres.get(spMatiere.getSelectedItemPosition());
        Groupe groupe = groupes.get(spGroupe.getSelectedItemPosition());
        Salle salle = salles.get(spSalle.getSelectedItemPosition());
        int jour = spJour.getSelectedItemPosition() + 1;
        String type = TYPES[spType.getSelectedItemPosition()];
        String statut = STATUTS[spStatut.getSelectedItemPosition()];

        Seance nouvelle = new Seance(ancienne == null ? 0 : ancienne.getId(),
                matiere.getId(), groupe.getId(), salle.getId(), jour, debut, fin, type, statut);

        String message;
        int idFinal;
        if (ancienne == null) {
            idFinal = (int) seanceDao.inserer(nouvelle);
            int modele = Seance.TYPE_RATTRAPAGE.equals(type)
                    ? R.string.msg_rattrapage : R.string.msg_nouvelle;
            message = getString(modele, matiere.getNom(), jours[jour - 1], debut, salle.getNom());
        } else {
            seanceDao.modifier(nouvelle);
            idFinal = ancienne.getId();
            message = messageModification(ancienne, nouvelle, matiere, salle);
        }

        if (message != null) {
            Seance complete = seanceDao.getParId(idFinal);
            if (complete != null) {
                Notifier.notifierConcernes(this, complete, message);
            }
        }
        finish();
    }

    /** Choisit le message de notification selon ce qui a changé (null si rien d'important). */
    private String messageModification(Seance ancienne, Seance nouvelle, Matiere matiere, Salle salle) {
        String jourNom = jours[nouvelle.getJour() - 1];
        String debut = nouvelle.getHeureDebut();

        if (Seance.STATUT_ABSENT.equals(nouvelle.getStatut())
                && !Seance.STATUT_ABSENT.equals(ancienne.getStatut())) {
            return getString(R.string.msg_absent, matiere.getNom(), jourNom, debut);
        }
        if (ancienne.getIdSalle() != nouvelle.getIdSalle()) {
            return getString(R.string.msg_salle, matiere.getNom(), jourNom, debut, salle.getNom());
        }
        if (ancienne.getJour() != nouvelle.getJour()
                || !ancienne.getHeureDebut().equals(nouvelle.getHeureDebut())
                || !ancienne.getHeureFin().equals(nouvelle.getHeureFin())) {
            return getString(R.string.msg_horaire, matiere.getNom(), jourNom, debut, salle.getNom());
        }
        if (Seance.TYPE_RATTRAPAGE.equals(nouvelle.getType())
                && !Seance.TYPE_RATTRAPAGE.equals(ancienne.getType())) {
            return getString(R.string.msg_rattrapage, matiere.getNom(), jourNom, debut, salle.getNom());
        }
        return null;
    }

    /** Appelé depuis le XML (android:onClick="supprimer"). */
    public void supprimer(View vue) {
        if (ancienne == null) {
            return;
        }
        seanceDao.supprimer(ancienne.getId());
        String message = getString(R.string.msg_supprimee, ancienne.getMatiereNom(),
                jours[ancienne.getJour() - 1], ancienne.getHeureDebut());
        Notifier.notifierConcernes(this, ancienne, message);
        finish();
    }
}