package it.turnigpg.app;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.app.PendingIntent;
import android.content.Context;
import android.widget.RemoteViews;
import org.json.JSONArray;
import org.json.JSONObject;

public class SummaryWidget extends AppWidgetProvider {
    static final int[] VAL = {
        R.id.s1, R.id.s2, R.id.s3, R.id.s4, R.id.s5, R.id.s6,
        R.id.s7, R.id.s8, R.id.s9, R.id.s10, R.id.s11, R.id.s12
    };
    static final int[] LAB = {
        R.id.l1, R.id.l2, R.id.l3, R.id.l4, R.id.l5, R.id.l6,
        R.id.l7, R.id.l8, R.id.l9, R.id.l10, R.id.l11, R.id.l12
    };
    static final int[] TBG = {
        R.id.t_bg1, R.id.t_bg2, R.id.t_bg3, R.id.t_bg4, R.id.t_bg5, R.id.t_bg6,
        R.id.t_bg7, R.id.t_bg8, R.id.t_bg9, R.id.t_bg10, R.id.t_bg11, R.id.t_bg12
    };
    static final int[] TLN = {
        R.id.t_ln1, R.id.t_ln2, R.id.t_ln3, R.id.t_ln4, R.id.t_ln5, R.id.t_ln6,
        R.id.t_ln7, R.id.t_ln8, R.id.t_ln9, R.id.t_ln10, R.id.t_ln11, R.id.t_ln12
    };

    @Override
    public void onUpdate(Context context, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) mgr.updateAppWidget(id, build(context));
    }

    static RemoteViews build(Context c) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_summary);
        JSONObject d = WidgetData.load(c);
        int bg = WidgetData.col(d, "bg", "#152038");
        int tile = WidgetData.col(d, "tile", "#1b2846");
        int accent = WidgetData.col(d, "accent", "#45c4a8");
        int ink = WidgetData.col(d, "ink", "#e7edf8");
        int muted = WidgetData.col(d, "muted", "#9aa8c2");
        int ot = WidgetData.col(d, "ot", "#f0a35f");
        int edge = WidgetData.col(d, "edge", "#2a3857");
        WidgetData.tint(v, R.id.w_bg, bg, 170);
        WidgetData.tint(v, R.id.w_line, accent, 130);
        v.setInt(R.id.w_gloss, "setImageAlpha", 150);
        String head = "Turni GpG";
        String[] vals = new String[12];
        for (int i = 0; i < 12; i++) vals[i] = "-";
        try {
            if (d != null) {
                head = "Turni GpG  \u00b7  " + d.optString("ym", "").toUpperCase();
                String ymk = d.optString("ymk", "");
                String now = WidgetData.todayIso().substring(0, 7);
                if (ymk.equals(now)) {
                    JSONArray a = d.getJSONArray("stats");
                    for (int i = 0; i < 12 && i < a.length(); i++) vals[i] = a.getString(i);
                }
            }
        } catch (Exception e) {
            // mostra i trattini
        }
        v.setTextViewText(R.id.sum_head, head);
        v.setTextColor(R.id.sum_head, accent);
        for (int i = 0; i < 12; i++) {
            v.setTextViewText(VAL[i], vals[i]);
            v.setTextColor(VAL[i], (i >= 3 && i <= 5) ? ot : ink);
            v.setTextColor(LAB[i], muted);
            WidgetData.tint(v, TBG[i], tile, 105);
            WidgetData.tint(v, TLN[i], edge, 140);
        }
        PendingIntent pi = WidgetData.openApp(c);
        if (pi != null) v.setOnClickPendingIntent(R.id.root_sum, pi);
        return v;
    }
}
