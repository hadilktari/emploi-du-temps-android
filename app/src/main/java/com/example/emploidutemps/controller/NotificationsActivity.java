package com.example.emploidutemps.controller;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.emploidutemps.R;
import com.example.emploidutemps.adapter.AlerteAdapter;
import com.example.emploidutemps.dao.AlerteDAO;
import com.example.emploidutemps.model.Alerte;

import java.util.List;

/** Écran des notifications de l'utilisateur connecté. */
public class NotificationsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        int idUtilisateur = getIntent().getIntExtra(EmploiActivity.EXTRA_USER_ID, -1);
        AlerteDAO dao = new AlerteDAO(this);

        int nonLues = dao.compterNonLues(idUtilisateur);
        TextView tvNb = findViewById(R.id.tv_nb);
        tvNb.setText(getString(R.string.non_lues_nb, nonLues));

        List<Alerte> alertes = dao.getParUtilisateur(idUtilisateur);
        ListView lv = findViewById(R.id.lv_alertes);
        lv.setEmptyView(findViewById(R.id.tv_vide));
        lv.setAdapter(new AlerteAdapter(this, alertes));

        // Une fois affichées, les notifications sont marquées comme lues
        dao.marquerToutesLues(idUtilisateur);
    }

    public void retour(View v) {
        finish();
    }
}