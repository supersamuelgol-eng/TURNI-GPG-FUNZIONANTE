package it.turnigpg.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.widget.RemoteViews;
import org.json.JSONArray;
import org.json.JSONObject;

public class Netto4x2Widget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) mgr.updateAppWidget(id, build(context));
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager mgr, int id, android.os.Bundle opts) {
        mgr.updateAppWidget(id, build(context));
    }

    static RemoteViews build(Context c) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_netto_4x2);
        JSONObject d = WidgetData.load(c);
        int bg = WidgetData.col(d, "bg", "#152038");
        int tile = WidgetData.col(d, "tile", "#1c2a47");
        int line = WidgetData.col(d, "line", "#2a3b5e");
        int accent = WidgetData.col(d, "accent", "#45c4a8");
        int ink = WidgetData.col(d, "ink", "#e7edf8");
        int muted = WidgetData.col(d, "muted", "#9aa8c2");
        WidgetData.frame(c, v, 300, 120, bg, accent, 26f);
        String netto = "\u2014", mese = "", giorni = "-", ore = "-", str = "-";
        try {
            if (d != null) {
                String n = d.optString("netto", "");
                if (n.length() > 0) netto = n;
                mese = d.optString("ym", "").toUpperCase();
                JSONArray st = d.optJSONArray("stats");
                if (st != null && st.length() > 3) { giorni = st.getString(0); ore = st.getString(1); str = st.getString(3); }
            }
        } catch (Exception e) { /* valori predefiniti */ }
        v.setTextViewText(R.id.nt_label, "NETTO STIMATO DEL MESE");
        v.setTextColor(R.id.nt_label, muted);
        v.setTextViewText(R.id.nt_mese, mese);
        v.setTextColor(R.id.nt_mese, accent);
        v.setTextViewText(R.id.nt_val, netto);
        v.setTextColor(R.id.nt_val, accent);
        int[] bgs = { R.id.nt_b1, R.id.nt_b2, R.id.nt_b3 };
        int[] lns = { R.id.nt_l1, R.id.nt_l2, R.id.nt_l3 };
        for (int i = 0; i < 3; i++) { WidgetData.tint(v, bgs[i], tile, 190); WidgetData.tint(v, lns[i], line, 150); }
        v.setTextViewText(R.id.nt_k1, "GIORNI LAVORATI"); v.setTextViewText(R.id.nt_v1, giorni);
        v.setTextViewText(R.id.nt_k2, "ORE TOTALI"); v.setTextViewText(R.id.nt_v2, ore);
        v.setTextViewText(R.id.nt_k3, "STRAORDINARI"); v.setTextViewText(R.id.nt_v3, str);
        int[] ks = { R.id.nt_k1, R.id.nt_k2, R.id.nt_k3 };
        for (int k : ks) v.setTextColor(k, muted);
        v.setTextColor(R.id.nt_v1, ink); v.setTextColor(R.id.nt_v2, ink);
        v.setTextColor(R.id.nt_v3, WidgetData.col(d, "ot", "#f0a55a"));
        PendingIntent pi = WidgetData.openApp(c);
        if (pi != null) v.setOnClickPendingIntent(R.id.root_nt, pi);
        return v;
    }
}
