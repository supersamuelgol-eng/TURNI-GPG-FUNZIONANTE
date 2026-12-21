package it.turnigpg.app;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;
import org.json.JSONArray;
import org.json.JSONObject;

public class SummaryService extends RemoteViewsService {
    @Override
    public RemoteViewsFactory onGetViewFactory(Intent intent) {
        return new Factory(getApplicationContext(), intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0));
    }

    static final String[] NAMES = {
        "GIORNI LAVORATI", "ORE TOTALI", "ORE ORDINARIE", "STRAORDINARI TOTALI",
        "STRAORD. FERIALE", "STRAORD. FESTIVO", "TURNI NOTTURNI", "LAVORO NEI FESTIVI",
        "RIPOSI NON GODUTI", "PERMESSI LAVORATI", "MALATTIA / PERMESSI", "FERIE",
        "SUPERVISORE", "TEAM LEADER"
    };
    static final int[] VAL = { R.id.s1, R.id.s2 };
    static final int[] LAB = { R.id.l1, R.id.l2 };
    static final int[] TBG = { R.id.t_bg1, R.id.t_bg2 };
    static final int[] TLN = { R.id.t_ln1, R.id.t_ln2 };
    static final int[] TILE = { R.id.tile1, R.id.tile2 };

    static class Factory implements RemoteViewsFactory {
        final Context c;
        final int wid;
        JSONObject d;
        String[] vals = new String[NAMES.length];
        int cols = 2;

        Factory(Context c, int wid) { this.c = c; this.wid = wid; }

        @Override public void onCreate() { }
        @Override public void onDestroy() { }

        @Override
        public void onDataSetChanged() {
            d = WidgetData.load(c);
            WidgetData.syncOuter(c, wid, false);
            for (int i = 0; i < vals.length; i++) vals[i] = "-";
            try {
                if (d != null) {
                    String ymk = d.optString("ymk", "");
                    if (ymk.equals(WidgetData.todayIso().substring(0, 7))) {
                        JSONArray a = d.getJSONArray("stats");
                        for (int i = 0; i < vals.length && i < a.length(); i++) vals[i] = a.getString(i);
                    }
                }
            } catch (Exception e) {
                // trattini
            }
            cols = 2;
            try {
                int w = AppWidgetManager.getInstance(c).getAppWidgetOptions(wid).getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250);
                if (w < 170) cols = 1;
            } catch (Throwable e) {
                // due colonne
            }
        }

        @Override public int getCount() { return (NAMES.length + cols - 1) / cols; }

        @Override
        public RemoteViews getViewAt(int pos) {
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.item_stats);
            int tile = WidgetData.col(d, "tile", "#1b2846");
            int ink = WidgetData.col(d, "ink", "#e7edf8");
            int muted = WidgetData.col(d, "muted", "#9aa8c2");
            int ot = WidgetData.col(d, "ot", "#f0a35f");
            int edge = WidgetData.col(d, "edge", "#2a3857");
            int par = WidgetData.col(d, "par", "#7c3aed");
            int tlc = WidgetData.col(d, "tl", "#3b82f6");
            for (int k = 0; k < 2; k++) {
                int item = pos * cols + k;
                boolean show = k < cols && item < NAMES.length;
                v.setViewVisibility(TILE[k], show ? View.VISIBLE : View.GONE);
                if (!show) continue;
                int line = edge, val = ink, lab = muted, alpha = 140;
                if (item >= 3 && item <= 5) val = ot;
                if (item == 12) { line = par; val = par; lab = par; alpha = 230; }
                if (item == 13) { line = tlc; val = tlc; lab = tlc; alpha = 230; }
                v.setTextViewText(LAB[k], NAMES[item]);
                v.setTextViewText(VAL[k], vals[item]);
                v.setTextColor(VAL[k], val);
                v.setTextColor(LAB[k], lab);
                WidgetData.tint(v, TBG[k], tile, 105);
                WidgetData.tint(v, TLN[k], line, alpha);
            }
            v.setOnClickFillInIntent(R.id.st_root, new Intent());
            return v;
        }

        @Override public RemoteViews getLoadingView() { return null; }
        @Override public int getViewTypeCount() { return 1; }
        @Override public long getItemId(int pos) { return pos; }
        @Override public boolean hasStableIds() { return false; }
    }
}
