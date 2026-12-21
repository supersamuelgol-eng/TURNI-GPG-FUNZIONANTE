package it.turnigpg.app;

import android.appwidget.AppWidgetManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.graphics.Color;
import org.json.JSONArray;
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

    // ricostruisce il contenitore (bordo, titolo) se i colori del tema sono cambiati
    static void syncOuter(Context c, int wid, boolean shifts) {
        try {
            JSONObject d = load(c);
            if (d == null) return;
            JSONObject th = d.optJSONObject("th");
            String sig = th == null ? "" : th.optString("accent") + th.optString("bg");
            android.content.SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            String k = "sig_" + wid;
            if (sig.equals(sp.getString(k, ""))) return;
            sp.edit().putString(k, sig).apply();
            AppWidgetManager m = AppWidgetManager.getInstance(c);
            android.os.Bundle o = m.getAppWidgetOptions(wid);
            m.updateAppWidget(wid, shifts ? ShiftsWidget.build(c, wid, o) : SummaryWidget.build(c, wid, o));
        } catch (Throwable e) { /* ok */ }
    }

    static void refreshNow(Context c) { refresh(c); }

    static void refresh(Context c) {
        refreshOnce(c);
        try {
            final Context cc = c.getApplicationContext();
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() { public void run() { refreshOnce(cc); } }, 900);
        } catch (Throwable e) { /* ok */ }
    }

    static void refreshOnce(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        try {
            int[] a = m.getAppWidgetIds(new ComponentName(c, SummaryWidget.class));
            for (int id : a) m.updateAppWidget(id, SummaryWidget.build(c, id, m.getAppWidgetOptions(id)));
            if (a.length > 0) m.notifyAppWidgetViewDataChanged(a, R.id.sum_list);
        } catch (Throwable e) { /* continua */ }
        try {
            int[] s1 = m.getAppWidgetIds(new ComponentName(c, Shifts2x1Widget.class));
            for (int id : s1) m.updateAppWidget(id, ShiftsCompact.build(c, false));
        } catch (Throwable e) { /* continua */ }
        try {
            int[] s2 = m.getAppWidgetIds(new ComponentName(c, Shifts2x2Widget.class));
            for (int id : s2) m.updateAppWidget(id, ShiftsCompact.build(c, true));
        } catch (Throwable e) { /* continua */ }
        try {
            int[] b = m.getAppWidgetIds(new ComponentName(c, ShiftsWidget.class));
            for (int id : b) m.updateAppWidget(id, ShiftsWidget.build(c, id, m.getAppWidgetOptions(id)));
            if (b.length > 0) m.notifyAppWidgetViewDataChanged(b, R.id.sh_list);
        } catch (Throwable e) { /* continua */ }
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


    // fondo, lucido e bordo: forme vettoriali colorate con i colori del tema
    static void frame(Context c, android.widget.RemoteViews v, int wdp, int hdp, int bg, int line, float radDp) {
        tint(v, R.id.w_bg, bg, 170);
        tint(v, R.id.w_line, line, 150);
        v.setInt(R.id.w_gloss, "setImageAlpha", 120);
    }

    static void sizeOf(android.os.Bundle o, int[] wh) {
        if (o == null) return;
        int w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, wh[0]);
        int h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, wh[1]);
        if (w > 0) wh[0] = w;
        if (h > 0) wh[1] = h;
    }

    // "15,00-17,00" -> "15-17"
    static String shortRange(String r) {
        return r == null ? "" : r.trim();
    }

    // Righe "orario  postazione", una per ogni postazione del giorno
    static String[] lines(JSONObject s) {
        try {
            JSONArray sg = s.optJSONArray("sg");
            if (sg != null && sg.length() > 0) {
                String[] out = new String[sg.length()];
                for (int i = 0; i < sg.length(); i++) {
                    JSONObject q = sg.getJSONObject(i);
                    String r = shortRange(q.optString("r", ""));
                    String pz = q.optString("pz", "");
                    out[i] = (r + (r.length() > 0 && pz.length() > 0 ? "  " : "") + pz).trim();
                }
                return out;
            }
        } catch (Exception e) {
            // ricade sul testo semplice
        }
        String r = shortRange(s.optString("r", ""));
        String pz = s.optString("pz", "");
        if (r.length() == 0) return new String[] { s.optString("t", "") };
        return new String[] { (r + (pz.length() > 0 ? "  " + pz : "")).trim() };
    }

    static String join(String[] a) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < a.length; i++) { if (i > 0) b.append('\n'); b.append(a[i]); }
        return b.toString();
    }

    static PendingIntent openAppTemplate(Context c) {
        Intent i = c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());
        if (i == null) return null;
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 31) flags |= PendingIntent.FLAG_MUTABLE;
        return PendingIntent.getActivity(c, 1, i, flags);
    }
}
