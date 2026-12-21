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

    static void refresh(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] a = m.getAppWidgetIds(new ComponentName(c, SummaryWidget.class));
        for (int id : a) m.updateAppWidget(id, SummaryWidget.build(c, id, m.getAppWidgetOptions(id)));
        if (a.length > 0) m.notifyAppWidgetViewDataChanged(a, R.id.sum_list);
        int[] s1 = m.getAppWidgetIds(new ComponentName(c, Shifts2x1Widget.class));
        for (int id : s1) m.updateAppWidget(id, ShiftsCompact.build(c, false));
        int[] s2 = m.getAppWidgetIds(new ComponentName(c, Shifts2x2Widget.class));
        for (int id : s2) m.updateAppWidget(id, ShiftsCompact.build(c, true));
        int[] b = m.getAppWidgetIds(new ComponentName(c, ShiftsWidget.class));
        for (int id : b) m.updateAppWidget(id, ShiftsWidget.build(c, id, m.getAppWidgetOptions(id)));
        if (b.length > 0) m.notifyAppWidgetViewDataChanged(b, R.id.sh_list);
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


    // bordo, fondo e lucido disegnati con i colori esatti del tema (niente filtri di colore)
    static void frame(Context c, android.widget.RemoteViews v, int wdp, int hdp, int bg, int line, float radDp) {
        try {
            float dn = c.getResources().getDisplayMetrics().density;
            int w = Math.max(60, Math.min(900, Math.round(wdp * dn)));
            int h = Math.max(60, Math.min(1100, Math.round(hdp * dn)));
            android.graphics.Bitmap bm = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888);
            android.graphics.Canvas cv = new android.graphics.Canvas(bm);
            android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            float r = radDp * dn, sw = 1.6f * dn;
            android.graphics.RectF rc = new android.graphics.RectF(sw / 2, sw / 2, w - sw / 2, h - sw / 2);
            p.setStyle(android.graphics.Paint.Style.FILL);
            p.setColor((bg & 0xFFFFFF) | (0xDD << 24));
            cv.drawRoundRect(rc, r, r, p);
            p.setStyle(android.graphics.Paint.Style.STROKE);
            p.setStrokeWidth(sw);
            p.setColor((line & 0xFFFFFF) | (0xC0 << 24));
            cv.drawRoundRect(rc, r, r, p);
            v.setImageViewBitmap(R.id.w_bg, bm);
            v.setViewVisibility(R.id.w_line, android.view.View.GONE);
            v.setViewVisibility(R.id.w_gloss, android.view.View.GONE);
        } catch (Throwable e) {
            tint(v, R.id.w_bg, bg, 200);
            tint(v, R.id.w_line, line, 170);
        }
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
