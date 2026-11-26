package com.example.emploidutemps.controller;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.emploidutemps.R;
import com.example.emploidutemps.dao.AlerteDAO;
import com.example.emploidutemps.dao.UtilisateurDAO;
import com.example.emploidutemps.model.Utilisateur;

import java.util.List;

/**
 * Contacts de l'administrateur : appeler, envoyer un SMS ou un e-mail (Intents implicites)
 * ou envoyer une notification dans l'application.
 * Cet écran est entièrement construit en Java : il n'a pas de fichier XML.
 */
public class ContactsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView defilement = new ScrollView(this);
        LinearLayout racine = new LinearLayout(this);
        racine.setOrientation(LinearLayout.VERTICAL);
        racine.setPadding(dp(16), dp(16), dp(16), dp(16));
        defilement.addView(racine);

        TextView titre = new TextView(this);
        titre.setText(R.string.titre_contacts);
        titre.setTextSize(24);
        titre.setTypeface(null, Typeface.BOLD);
        racine.addView(titre);

        UtilisateurDAO dao = new UtilisateurDAO(this);
        ajouterSection(racine, getString(R.string.section_enseignants),
                dao.getParRole(Utilisateur.ENSEIGNANT));
        ajouterSection(racine, getString(R.string.section_etudiants),
                dao.getParRole(Utilisateur.ETUDIANT));

        setContentView(defilement);
    }

    private int dp(int valeur) {
        return (int) (valeur * getResources().getDisplayMetrics().density);
    }

    private void ajouterSection(LinearLayout parent, String titre, List<Utilisateur> liste) {
        TextView tvTitre = new TextView(this);
        tvTitre.setText(titre);
        tvTitre.setTextSize(18);
        tvTitre.setTypeface(null, Typeface.BOLD);
        tvTitre.setPadding(0, dp(16), 0, dp(8));
        parent.addView(tvTitre);

        for (Utilisateur utilisateur : liste) {
            parent.addView(creerLigne(utilisateur));
        }
    }

    /** Une ligne : le nom, puis les quatre boutons d'action. */
    private View creerLigne(final Utilisateur utilisateur) {
        LinearLayout ligne = new LinearLayout(this);
        ligne.setOrientation(LinearLayout.VERTICAL);
        ligne.setPadding(0, dp(4), 0, dp(8));

        TextView tvNom = new TextView(this);
        tvNom.setText(utilisateur.getNom());
        tvNom.setTextSize(16);
        tvNom.setTypeface(null, Typeface.BOLD);
        ligne.addView(tvNom);

        LinearLayout boutons = new LinearLayout(this);
        boutons.setOrientation(LinearLayout.HORIZONTAL);

        boutons.addView(creerBouton(R.string.btn_appeler, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                appeler(utilisateur);
            }
        }));
        boutons.addView(creerBouton(R.string.btn_sms, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                envoyerSms(utilisateur);
            }
        }));
        boutons.addView(creerBouton(R.string.btn_email, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                envoyerEmail(utilisateur);
            }
        }));
        boutons.addView(creerBouton(R.string.btn_notifier, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                notifier(utilisateur);
            }
        }));

        ligne.addView(boutons);
        return ligne;
    }

    private Button creerBouton(int texteRes, View.OnClickListener ecouteur) {
        Button bouton = new Button(this);
        bouton.setText(texteRes);
        bouton.setTextSize(11);
        bouton.setAllCaps(false);
        bouton.setOnClickListener(ecouteur);
        bouton.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return bouton;
    }

    private boolean aUnTelephone(Utilisateur utilisateur) {
        String tel = utilisateur.getTelephone();
        if (tel == null || tel.trim().isEmpty()) {
            Toast.makeText(this, R.string.erreur_tel, Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    /** Intent implicite ACTION_DIAL : ouvre le composeur avec le numéro déjà saisi. */
    private void appeler(Utilisateur utilisateur) {
        if (!aUnTelephone(utilisateur)) {
            return;
        }
        try {
            startActivity(new Intent(Intent.ACTION_DIAL,
                    Uri.parse("tel:" + utilisateur.getTelephone())));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.erreur_appel, Toast.LENGTH_SHORT).show();
        }
    }

    /** Intent implicite ACTION_SENDTO : ouvre la messagerie SMS avec le destinataire. */
    private void envoyerSms(Utilisateur utilisateur) {
        if (!aUnTelephone(utilisateur)) {
            return;
        }
        Intent intent = new Intent(Intent.ACTION_SENDTO,
                Uri.parse("smsto:" + utilisateur.getTelephone()));
        intent.putExtra("sms_body", getString(R.string.sms_defaut));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.erreur_appel, Toast.LENGTH_SHORT).show();
        }
    }

    /** Intent implicite : ouvre l'application e-mail avec l'adresse de la personne. */
    private void envoyerEmail(Utilisateur utilisateur) {
        Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"));
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{utilisateur.getEmail()});
        intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.objet_contact));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.erreur_mail, Toast.LENGTH_SHORT).show();
        }
    }

    /** Enregistre une notification dans la base : la personne la verra dans l'application. */
    private void notifier(Utilisateur utilisateur) {
        new AlerteDAO(this).ajouter(utilisateur.getId(), getString(R.string.notif_defaut));
        Toast.makeText(this, R.string.notif_envoyee, Toast.LENGTH_SHORT).show();
    }
}