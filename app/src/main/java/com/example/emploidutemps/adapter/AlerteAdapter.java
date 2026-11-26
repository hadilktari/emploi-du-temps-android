package com.example.emploidutemps.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.emploidutemps.R;
import com.example.emploidutemps.model.Alerte;

import java.util.List;

/** Affiche les notifications avec le layout item_alerte.xml. */
public class AlerteAdapter extends ArrayAdapter<Alerte> {

    public AlerteAdapter(Context context, List<Alerte> alertes) {
        super(context, 0, alertes);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_alerte, parent, false);
        }
        Alerte a = getItem(position);

        TextView message = convertView.findViewById(R.id.tv_message);
        TextView date = convertView.findViewById(R.id.tv_date);
        message.setText(a.getMessage());
        date.setText(a.getDate());

        // Les notifications non lues ont un contour bleu
        if (a.isLue()) {
            convertView.setBackgroundResource(R.drawable.card_bg);
        } else {
            convertView.setBackgroundResource(R.drawable.card_nonlue_bg);
        }
        return convertView;
    }
}