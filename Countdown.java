package com.salah.reminder;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import org.json.JSONArray;
import org.json.JSONObject;

public class Countdown {
    private static final String CH = "countdown";
    private static final int NOTIF_ID = 7001;

    static void save(Context c, String items) {
        c.getSharedPreferences("cd", Context.MODE_PRIVATE).edit().putString("items", items).apply();
    }

    private static PendingIntent alarmIntent(Context c) {
        Intent i = new Intent(c, CountdownReceiver.class);
        return PendingIntent.getBroadcast(c, 7002, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void stop(Context c) {
        c.getSharedPreferences("cd", Context.MODE_PRIVATE).edit().remove("items").apply();
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        nm.cancel(NOTIF_ID);
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        am.cancel(alarmIntent(c));
    }

    static void refresh(Context c) {
        try {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            String s = c.getSharedPreferences("cd", Context.MODE_PRIVATE).getString("items", null);
            if (s == null) {
                nm.cancel(NOTIF_ID);
                return;
            }
            JSONArray arr = new JSONArray(s);
            long now = System.currentTimeMillis();
            JSONObject next = null;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                if (o.getLong("t") > now) {
                    next = o;
                    break;
                }
            }
            if (next == null) {
                nm.cancel(NOTIF_ID);
                return;
            }
            long when = next.getLong("t");

            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel ch = new NotificationChannel(CH, "العد التنازلي للصلاة القادمة", NotificationManager.IMPORTANCE_LOW);
                ch.setShowBadge(false);
                nm.createNotificationChannel(ch);
            }

            int icon = c.getResources().getIdentifier("ic_stat_dome", "drawable", c.getPackageName());
            if (icon == 0) icon = android.R.drawable.ic_dialog_info;

            NotificationCompat.Builder b = new NotificationCompat.Builder(c, CH)
                    .setSmallIcon(icon)
                    .setColor(0xFF38D9C0)
                    .setContentTitle("الصلاة القادمة: " + next.getString("n"))
                    .setContentText("موعدها " + next.getString("l"))
                    .setWhen(when)
                    .setShowWhen(true)
                    .setUsesChronometer(true)
                    .setChronometerCountDown(true)
                    .setOngoing(true)
                    .setOnlyAlertOnce(true)
                    .setCategory(NotificationCompat.CATEGORY_STATUS)
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC);

            Intent launch = c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());
            if (launch != null) {
                b.setContentIntent(PendingIntent.getActivity(c, 7003, launch, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
            }
            Notification n = b.build();
            nm.notify(NOTIF_ID, n);

            // Wake up at the prayer time to switch to the following prayer
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            long at = when + 1000;
            try {
                if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, alarmIntent(c));
                } else {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, alarmIntent(c));
                }
            } catch (SecurityException e) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, alarmIntent(c));
            }
        } catch (Exception e) {
            // never crash the app because of the countdown notification
        }
    }
}
