package it.turnigpg.app;

import android.appwidget.AppWidgetManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.graphics.Color;
import org.json.JSONObject;
import java.util.Calendar;

public class WidgetData {
    static final String PREFS = "turni_widget";
    static final String KEY = "data";

    static void save(Context c, String json) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, json).apply();
    }

    static JSONObject load(Context c) {
        try {
            String s = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null);
            return s == null ? null : new JSONObject(s);
        } catch (Exception e) {
            return null;
        }
    }

    static String p2(int n) {
        return n < 10 ? "0" + n : String.valueOf(n);
    }

    static String todayIso() {
        Calendar k = Calendar.getInstance();
        return k.get(Calendar.YEAR) + "-" + p2(k.get(Calendar.MONTH) + 1) + "-" + p2(k.get(Calendar.DAY_OF_MONTH));
    }

    static PendingIntent openApp(Context c) {
        Intent i = c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());
        if (i == null) return null;
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getActivity(c, 0, i, flags);
    }

    static void refresh(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] a = m.getAppWidgetIds(new ComponentName(c, SummaryWidget.class));
        for (int id : a) m.updateAppWidget(id, SummaryWidget.build(c, m.getAppWidgetOptions(id)));
        int[] s1 = m.getAppWidgetIds(new ComponentName(c, Shifts2x1Widget.class));
        for (int id : s1) m.updateAppWidget(id, ShiftsCompact.build(c, false));
        int[] s2 = m.getAppWidgetIds(new ComponentName(c, Shifts2x2Widget.class));
        for (int id : s2) m.updateAppWidget(id, ShiftsCompact.build(c, true));
        int[] b = m.getAppWidgetIds(new ComponentName(c, ShiftsWidget.class));
        for (int id : b) m.updateAppWidget(id, ShiftsWidget.build(c));
    }

    // ---- tema: stessi colori dell'app ----
    static int col(JSONObject d, String k, String def) {
        try {
            JSONObject th = d == null ? null : d.optJSONObject("th");
            String v = th == null ? def : th.optString(k, def);
            return Color.parseColor(v);
        } catch (Exception e) {
            return Color.parseColor(def);
        }
    }

    static void tint(android.widget.RemoteViews v, int id, int color, int alpha) {
        v.setInt(id, "setColorFilter", color | 0xFF000000);
        v.setInt(id, "setImageAlpha", alpha);
    }
}
