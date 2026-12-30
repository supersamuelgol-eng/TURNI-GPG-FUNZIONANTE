package it.turnigpg.app;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

public class ReminderReceiver extends BroadcastReceiver {
    static final String CH_REM = "scad_rem";
    static final String CH_ALARM = "scad_alarm";

    static void channels(Context c) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        NotificationChannel r = new NotificationChannel(CH_REM, "Promemoria turni e scadenze", NotificationManager.IMPORTANCE_HIGH);
        r.setDescription("Avvisi dei turni e dello scadenzario titoli");
        nm.createNotificationChannel(r);
        NotificationChannel a = new NotificationChannel(CH_ALARM, "Sveglie scadenze", NotificationManager.IMPORTANCE_HIGH);
        a.setDescription("Sveglie dello scadenzario titoli");
        Uri snd = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        AudioAttributes aa = new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
        a.setSound(snd, aa);
        a.enableVibration(true);
        a.setVibrationPattern(new long[] { 0, 600, 300, 600, 300, 600 });
        nm.createNotificationChannel(a);
    }

    static void schedule(Context c, int id, long ts, String title, String body, boolean alarm) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Intent i = new Intent(c, ReminderReceiver.class);
        i.setAction("it.turnigpg.app.REMINDER");
        i.putExtra("id", id);
        i.putExtra("title", title);
        i.putExtra("body", body);
        i.putExtra("alarm", alarm);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getBroadcast(c, id, i, flags);
        try {
            if (alarm) {
                PendingIntent show = WidgetData.openApp(c);
                am.setAlarmClock(new AlarmManager.AlarmClockInfo(ts, show), pi);
            } else if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ts, pi);
            } else if (Build.VERSION.SDK_INT >= 23) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ts, pi);
            } else {
                am.set(AlarmManager.RTC_WAKEUP, ts, pi);
            }
        } catch (Exception e) {
            try { am.set(AlarmManager.RTC_WAKEUP, ts, pi); } catch (Exception e2) { /* niente */ }
        }
    }

    static void cancel(Context c, int id) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Intent i = new Intent(c, ReminderReceiver.class);
        i.setAction("it.turnigpg.app.REMINDER");
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        am.cancel(PendingIntent.getBroadcast(c, id, i, flags));
    }

    static void show(Context c, int id, String title, String body, boolean alarm) {
        channels(c);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(c, alarm ? CH_ALARM : CH_REM) : new Notification.Builder(c);
        b.setContentTitle(title);
        b.setContentText(body);
        b.setStyle(new Notification.BigTextStyle().bigText(body));
        b.setSmallIcon(alarm ? android.R.drawable.ic_lock_idle_alarm : android.R.drawable.ic_popup_reminder);
        b.setAutoCancel(true);
        PendingIntent pi = WidgetData.openApp(c);
        if (pi != null) b.setContentIntent(pi);
        if (Build.VERSION.SDK_INT < 26) {
            b.setPriority(Notification.PRIORITY_HIGH);
            if (alarm) b.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM));
        }
        if (alarm) b.setCategory(Notification.CATEGORY_ALARM);
        Notification n = b.build();
        if (alarm) n.flags |= Notification.FLAG_INSISTENT;
        nm.notify(id, n);
    }

    @Override
    public void onReceive(Context c, Intent i) {
        show(c, i.getIntExtra("id", 1), i.getStringExtra("title"), i.getStringExtra("body"), i.getBooleanExtra("alarm", false));
    }
}
