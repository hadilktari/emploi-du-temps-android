package com.example.emploidutemps.util;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.emploidutemps.R;
import com.example.emploidutemps.controller.EmploiActivity;
import com.example.emploidutemps.dao.AlerteDAO;

/** Affiche une notification système s'il y a des alertes non lues. */
public class NotificationHelper {

    private static final String CANAL_ID = "emploi_canal";

    public static void afficherNonLues(Context context, int idUtilisateur) {
        int nb = new AlerteDAO(context).compterNonLues(idUtilisateur);
        if (nb == 0) {
            return;
        }

        // Sans l'autorisation (Android 13 et plus), on n'affiche rien
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        // Le canal est obligatoire depuis Android 8
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel canal = new NotificationChannel(CANAL_ID,
                    context.getString(R.string.canal_nom),
                    NotificationManager.IMPORTANCE_DEFAULT);
            context.getSystemService(NotificationManager.class).createNotificationChannel(canal);
        }

        // Un clic sur la notification ouvre l'emploi du temps (Intent explicite)
        Intent intent = new Intent(context, EmploiActivity.class);
        intent.putExtra(EmploiActivity.EXTRA_USER_ID, idUtilisateur);
        PendingIntent pending = PendingIntent.getActivity(context, 0, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CANAL_ID)
                .setSmallIcon(R.drawable.ic_logo)
                .setContentTitle(context.getString(R.string.notif_titre))
                .setContentText(context.getString(R.string.notif_texte, nb))
                .setContentIntent(pending)
                .setAutoCancel(true);

        NotificationManagerCompat.from(context).notify(1, builder.build());
    }
}