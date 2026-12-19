package it.turnigpg.app;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.app.PendingIntent;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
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

    static final String[] NAMES = {
        "GIORNI LAVORATI", "ORE TOTALI", "ORE ORDINARIE", "STRAORDINARI TOTALI",
        "STRAORD. FERIALE", "STRAORD. FESTIVO", "TURNI NOTTURNI", "LAVORO NEI FESTIVI",
        "RIPOSI NON GODUTI", "PERMESSI LAVORATI", "SUPERVISORE", "MALATTIA / PERMESSI"
    };
    static final int[] ROWS = { R.id.sr1, R.id.sr2, R.id.sr3, R.id.sr4, R.id.sr5, R.id.sr6 };
    static final int[] TILE = {
        R.id.tile1, R.id.tile2, R.id.tile3, R.id.tile4, R.id.tile5, R.id.tile6,
        R.id.tile7, R.id.tile8, R.id.tile9, R.id.tile10, R.id.tile11, R.id.tile12
    };

    @Override
    public void onUpdate(Context context, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) mgr.updateAppWidget(id, build(context, mgr.getAppWidgetOptions(id)));
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager mgr, int id, Bundle opts) {
        mgr.updateAppWidget(id, build(context, opts));
    }

    static RemoteViews build(Context c, Bundle opts) {
        int wdp = 250, hdp = 250;
        if (opts != null) {
            wdp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250);
            hdp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 250);
        }
        int cols = wdp >= 170 ? 2 : 1;
        int rows = (hdp - 36) / 48;
        if (rows < 1) rows = 1;
        if (rows > 6) rows = 6;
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
        v.setViewVisibility(R.id.sum_head, hdp >= 70 ? View.VISIBLE : View.GONE);
        for (int r = 0; r < 6; r++) v.setViewVisibility(ROWS[r], r < rows ? View.VISIBLE : View.GONE);
        int item = 0;
        for (int r = 0; r < 6; r++) {
            for (int k = 0; k < 2; k++) {
                int slot = r * 2 + k;
                boolean show = r < rows && k < cols && item < 12;
                v.setViewVisibility(TILE[slot], show ? View.VISIBLE : View.GONE);
                if (!show) continue;
                v.setTextViewText(LAB[slot], NAMES[item]);
                v.setTextViewText(VAL[slot], vals[item]);
                v.setTextColor(VAL[slot], (item >= 3 && item <= 5) ? ot : ink);
                v.setTextColor(LAB[slot], muted);
                WidgetData.tint(v, TBG[slot], tile, 105);
                WidgetData.tint(v, TLN[slot], edge, 140);
                item++;
            }
        }
        PendingIntent pi = WidgetData.openApp(c);
        if (pi != null) v.setOnClickPendingIntent(R.id.root_sum, pi);
        return v;
    }
}
