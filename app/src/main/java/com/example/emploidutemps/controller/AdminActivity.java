package com.example.emploidutemps.controller;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.emploidutemps.R;
import com.example.emploidutemps.adapter.SeanceAdapter;
import com.example.emploidutemps.dao.SeanceDAO;
import com.example.emploidutemps.model.Seance;

import java.util.List;

/** Écran de l'administrateur : liste de toutes les séances. */
public class AdminActivity extends AppCompatActivity {

    private ListView lvSeances;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        lvSeances = findViewById(R.id.lv_seances);
        lvSeances.setEmptyView(findViewById(R.id.tv_vide));

        // Un clic sur une séance ouvre le formulaire pour la modifier (Intent explicite)
        lvSeances.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override

            //classe anonyme sur la liste des seances
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Seance s = (Seance) parent.getItemAtPosition(position);
                Intent intent = new Intent(AdminActivity.this, FormSeanceActivity.class);
                intent.putExtra(FormSeanceActivity.EXTRA_SEANCE_ID, s.getId());
                startActivity(intent);
            }
        });

        // Écouteur explicite (classe anonyme) pour le bouton Contacts
        findViewById(R.id.btn_contacts).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AdminActivity.this, ContactsActivity.class));
            }
        });
    }

    /** La liste est rechargée à chaque retour sur cet écran (après un ajout). */
    @Override
    protected void onResume() {
        super.onResume();
        List<Seance> seances = new SeanceDAO(this).getToutes();
        lvSeances.setAdapter(new SeanceAdapter(this, seances));
    }

    // ---- Écouteurs « implicites » : android:onClick dans le layout ----

    public void ajouterSeance(View v) {
        startActivity(new Intent(this, FormSeanceActivity.class));
    }

    public void ouvrirUtilisateurs(View v) {
        startActivity(new Intent(this, GestionUtilisateursActivity.class));
    }
    public void deconnexion(View v) {
        finish();
    }
}