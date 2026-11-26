package com.example.emploidutemps.adapter;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.emploidutemps.R;
import com.example.emploidutemps.model.Seance;

import java.util.List;

/** Affiche une liste de séances avec le layout item_seance.xml. */
public class SeanceAdapter extends ArrayAdapter<Seance> {

    private final String[] jours;

    public SeanceAdapter(Context context, List<Seance> seances) {
        super(context, 0, seances);
        jours = context.getResources().getStringArray(R.array.jours);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_seance, parent, false);
        }
        Seance s = getItem(position);

        TextView titre = convertView.findViewById(R.id.tv_titre);
        TextView horaire = convertView.findViewById(R.id.tv_horaire);
        TextView details = convertView.findViewById(R.id.tv_details);
        TextView badge = convertView.findViewById(R.id.tv_badge);

        titre.setText(s.getMatiereNom());
        horaire.setText(jours[s.getJour() - 1] + " " + s.getHeureDebut() + " - " + s.getHeureFin());
        details.setText(getContext().getString(R.string.details_seance,
                s.getSalleNom(), s.getEnseignantNom(), s.getGroupeNom()));

        // Le badge dépend du statut de la séance
        GradientDrawable fond = (GradientDrawable) badge.getBackground().mutate();
        if (Seance.STATUT_ABSENT.equals(s.getStatut())) {
            badge.setText(R.string.badge_absent);
            fond.setColor(0xFFFADBD8); // rouge clair
            badge.setVisibility(View.VISIBLE);
        } else if (Seance.TYPE_RATTRAPAGE.equals(s.getType())) {
            badge.setText(R.string.badge_rattrapage);
            fond.setColor(0xFFDCEBFA); // bleu clair
            badge.setVisibility(View.VISIBLE);
        } else if (Seance.STATUT_MODIFIEE.equals(s.getStatut())) {
            badge.setText(R.string.badge_modifiee);
            fond.setColor(0xFFFFE9C7); // orange clair
            badge.setVisibility(View.VISIBLE);
        } else {
            badge.setVisibility(View.GONE);
        }
        return convertView;
    }
}