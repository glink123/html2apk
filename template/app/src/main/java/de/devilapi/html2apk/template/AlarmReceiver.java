package de.devilapi.html2apk.template;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String taskId = intent.getStringExtra("taskId");
        String title = intent.getStringExtra("title");
        String text = intent.getStringExtra("text");

        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            String chId = "html2apk_alarm";
            if (Build.VERSION.SDK_INT >= 26) {
                nm.createNotificationChannel(new NotificationChannel(chId, "定时任务", NotificationManager.IMPORTANCE_HIGH));
            }
            Intent openIntent = new Intent(context, MainActivity.class);
            openIntent.putExtra("alarmTaskId", taskId);
            openIntent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent pi = PendingIntent.getActivity(context, taskId != null ? taskId.hashCode() : 1,
                    openIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(context, chId)
                    : new Notification.Builder(context);
            Notification n = builder
                    .setContentTitle(title != null ? title : "定时任务触发")
                    .setContentText(text != null ? text : "点击打开应用")
                    .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                    .setContentIntent(pi)
                    .setAutoCancel(true)
                    .build();
            nm.notify(taskId != null ? taskId.hashCode() : 2001, n);
        }

        if (MainActivity.activeInstance != null) {
            MainActivity.activeInstance.notifyAlarmTriggered(taskId);
        }
    }
}
