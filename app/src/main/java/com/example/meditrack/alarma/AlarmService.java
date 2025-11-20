package com.example.meditrack.alarma;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.IBinder;
import android.os.PowerManager;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.example.meditrack.AlarmaActivity;
import com.example.meditrack.R;

public class AlarmService extends Service {

    private MediaPlayer mediaPlayer;
    private static final String CHANNEL_ID = "alarm_channel";

    private void crearCanalNotificacion() {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Canal de Alarmas",
                NotificationManager.IMPORTANCE_HIGH
        );
        channel.setDescription("Notificaciones de alarmas de medicamentos");
        channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(channel);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String medicamento = intent.getStringExtra("medicamento");

        crearCanalNotificacion();

        Intent fullScreenIntent = new Intent(this, AlarmaActivity.class);
        fullScreenIntent.putExtra("medicamento", medicamento);
        fullScreenIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(
                this,
                0,
                fullScreenIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("⏰ Hora de tu medicamento")
                .setContentText("Toma tu medicina: " + medicamento)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(Notification.CATEGORY_ALARM)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setFullScreenIntent(fullScreenPendingIntent, true)
                .setAutoCancel(true)
                .setOngoing(true)
                .build();

        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        PowerManager.WakeLock wakeLock = pm.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP,
                "AlarmasMedicamentos:WakeLock"
        );

        wakeLock.acquire(10 * 1000); // despierta hasta 10 segundos

        try {
            startForeground(1, notification);

            mediaPlayer = MediaPlayer.create(this, R.raw.alarm_sound);
            mediaPlayer.setLooping(true);
            mediaPlayer.start();
        } finally {
            wakeLock.release();
        }

        return START_STICKY;
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}