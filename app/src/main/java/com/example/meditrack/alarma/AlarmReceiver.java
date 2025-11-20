package com.example.meditrack.alarma;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String medicamento = intent.getStringExtra("medicamento");

        Intent serviceIntent = new Intent(context, AlarmService.class);
        serviceIntent.putExtra("medicamento", medicamento);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent);
        } else {
            context.startService(serviceIntent);
        }
    }



}
