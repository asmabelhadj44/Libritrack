package com.libitrack.service;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.libitrack.R;
import com.libitrack.repository.UserRepository;
import com.libitrack.ui.HomeActivity;

/**
 * FCMService
 * Reçoit les notifications push envoyées par Firebase Cloud Functions (TimerService).
 * À déclarer dans AndroidManifest.xml :
 *
 * <service android:name=".service.FCMService"
 *     android:exported="false">
 *     <intent-filter>
 *         <action android:name="com.google.firebase.MESSAGING_EVENT"/>
 *     </intent-filter>
 * </service>
 */
public class FCMService extends FirebaseMessagingService {

    private static final String TAG             = "FCMService";
    private static final String CHANNEL_ID      = "libitrack_channel";
    private static final String CHANNEL_NAME    = "LibiTrack Notifications";

    // ─────────────────────────────────────────────────────────────
    // Nouveau token FCM généré → on le sauvegarde dans Firestore
    // pour que Cloud Functions puisse envoyer des notifs à cet appareil
    // ─────────────────────────────────────────────────────────────
    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d(TAG, "Nouveau token FCM : " + token);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            new UserRepository().updateFcmToken(user.getUid(), token)
                    .addOnSuccessListener(unused ->
                            Log.d(TAG, "Token FCM mis à jour dans Firestore."))
                    .addOnFailureListener(e ->
                            Log.e(TAG, "Erreur mise à jour token : " + e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Réception d'un message FCM depuis Cloud Functions
    // ─────────────────────────────────────────────────────────────
    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        Log.d(TAG, "Message FCM reçu de : " + remoteMessage.getFrom());

        String title   = "LibiTrack";
        String message = "Notification";

        // Notification payload (titre + corps)
        if (remoteMessage.getNotification() != null) {
            title   = remoteMessage.getNotification().getTitle();
            message = remoteMessage.getNotification().getBody();
        }

        // Data payload (données supplémentaires)
        if (remoteMessage.getData().size() > 0) {
            String type = remoteMessage.getData().get("type");
            if (type != null) {
                switch (type) {
                    case "ABSENCE":
                        title   = "⚠️ Absence détectée";
                        message = remoteMessage.getData().get("message");
                        break;
                    case "ANNULATION":
                        title   = "❌ Réservation annulée";
                        message = remoteMessage.getData().get("message");
                        break;
                    case "CONFIRMATION":
                        title   = "✅ Réservation confirmée";
                        message = remoteMessage.getData().get("message");
                        break;
                }
            }
        }

        showNotification(title, message);
    }

    // ─────────────────────────────────────────────────────────────
    // Affiche la notification dans la barre système Android
    // ─────────────────────────────────────────────────────────────
    private void showNotification(String title, String message) {
        NotificationManager manager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        // Créer le canal (Android 8+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Notifications LibiTrack");
            manager.createNotificationChannel(channel);
        }

        // Intent → ouvre HomeActivity au clic
        Intent intent = new Intent(this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_notification)
                        .setContentTitle(title)
                        .setContentText(message)
                        .setAutoCancel(true)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setContentIntent(pendingIntent);

        manager.notify((int) System.currentTimeMillis(), builder.build());
    }
}
