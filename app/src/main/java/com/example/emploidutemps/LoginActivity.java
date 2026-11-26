package com.example.emploidutemps;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.emploidutemps.controller.AdminActivity;
import com.example.emploidutemps.controller.EmploiActivity;
import com.example.emploidutemps.dao.UtilisateurDAO;
import com.example.emploidutemps.model.Utilisateur;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etMdp;
    private UtilisateurDAO utilisateurDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        utilisateurDAO = new UtilisateurDAO(this); // ouvre (et crée) la base

        etEmail = findViewById(R.id.et_email);
        etMdp = findViewById(R.id.et_mdp);
        Button btnConnexion = findViewById(R.id.btn_connexion);

        // Écouteur explicite : une classe nommée ConnexionListener
        btnConnexion.setOnClickListener(new ConnexionListener());
    }

    /** Écouteur explicite : une classe qui implémente View.OnClickListener. */
    private class ConnexionListener implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            String email = etEmail.getText().toString().trim();
            String mdp = etMdp.getText().toString();

            Utilisateur u = utilisateurDAO.authentifier(email, mdp);
            if (u == null) {
                Toast.makeText(LoginActivity.this, R.string.erreur_login,
                        Toast.LENGTH_SHORT).show();
            } else if (Utilisateur.ADMIN.equals(u.getRole())) {

                // Intent explicite : navigation vers l'espace administrateur
                Intent intent = new Intent(LoginActivity.this, AdminActivity.class);
                startActivity(intent);

            } else {

                // Intent explicite : navigation vers l'écran Emploi du temps
                Intent intent = new Intent(LoginActivity.this, EmploiActivity.class);
                intent.putExtra(EmploiActivity.EXTRA_USER_ID, u.getId());
                startActivity(intent);
            }
        }
    }
}