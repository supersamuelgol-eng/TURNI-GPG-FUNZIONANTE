package it.turnigpg.app;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.app.PendingIntent;
import android.content.Context;
import android.view.View;
import android.widget.RemoteViews;
import org.json.JSONArray;
import org.json.JSONObject;

public class ShiftsWidget extends AppWidgetProvider {
    static final int[] ROW = { R.id.row1, R.id.row2, R.id.row3, R.id.row4 };
    static final int[] RD = { R.id.r1_d, R.id.r2_d, R.id.r3_d, R.id.r4_d };
    static final int[] RT = { R.id.r1_t, R.id.r2_t, R.id.r3_t, R.id.r4_t };
    static final int[] RH = { R.id.r1_h, R.id.r2_h, R.id.r3_h, R.id.r4_h };

    @Override
    public void onUpdate(Context context, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) mgr.updateAppWidget(id, build(context));
    }

    static String mainText(JSONObject s) {
        String r = s.optString("r", "");
        return r.length() > 0 ? r : s.optString("t", "");
    }

    static RemoteViews build(Context c) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_shifts);
        JSONObject d = WidgetData.load(c);
        int bg = WidgetData.col(d, "bg", "#152038");
        int accent = WidgetData.col(d, "accent", "#45c4a8");
        int tile = WidgetData.col(d, "tile", "#1b2846");
        int ink = WidgetData.col(d, "ink", "#e7edf8");
        int muted = WidgetData.col(d, "muted", "#9aa8c2");
        int ot = WidgetData.col(d, "ot", "#f0a35f");
        WidgetData.tint(v, R.id.w_bg, bg, 170);
        WidgetData.tint(v, R.id.w_line, accent, 130);
        v.setInt(R.id.w_gloss, "setImageAlpha", 150);
        WidgetData.tint(v, R.id.c_bg, tile, 130);
        WidgetData.tint(v, R.id.c_ln, accent, 170);
        v.setTextColor(R.id.sh_head, accent);
        v.setTextColor(R.id.today_day, accent);
        v.setTextColor(R.id.today_main, ink);
        v.setTextColor(R.id.today_sub, muted);
        v.setTextColor(R.id.today_hrs, ot);
        v.setTextColor(R.id.next_title, muted);
        for (int i = 0; i < 4; i++) {
            v.setTextColor(RD[i], accent);
            v.setTextColor(RT[i], ink);
            v.setTextColor(RH[i], ot);
        }
        String today = WidgetData.todayIso();
        String dayLab = "OGGI";
        String main = "Apri l'app per caricare i turni";
        String sub = "";
        String hrs = "";
        int used = 0;
        for (int i = 0; i < 4; i++) v.setViewVisibility(ROW[i], View.GONE);
        try {
            if (d != null) {
                JSONArray a = d.getJSONArray("shifts");
                main = "Nessun turno oggi";
                for (int i = 0; i < a.length(); i++) {
                    JSONObject s = a.getJSONObject(i);
                    String iso = s.optString("d", "");
                    if (iso.equals(today)) {
                        dayLab = "OGGI  \u00b7  " + s.optString("lab", "").toUpperCase();
                        main = mainText(s);
                        String pz = s.optString("pz", "");
                        sub = pz;
                        if (s.optBoolean("sv", false)) sub = (pz.length() > 0 ? pz + "  \u00b7  " : "") + "Supervisore";
                        String h = s.optString("h", "");
                        hrs = h.length() > 0 ? h + " ore" : "";
                    } else if (iso.compareTo(today) > 0 && used < 4) {
                        v.setViewVisibility(ROW[used], View.VISIBLE);
                        v.setTextViewText(RD[used], s.optString("lab", ""));
                        String t = mainText(s);
                        String pz = s.optString("pz", "");
                        if (s.optString("r", "").length() > 0 && pz.length() > 0) t = t + "  " + pz;
                        v.setTextViewText(RT[used], t);
                        v.setTextViewText(RH[used], s.optString("h", ""));
                        used++;
                    }
                }
            }
        } catch (Exception e) {
            // lascia i testi predefiniti
        }
        v.setTextViewText(R.id.today_day, dayLab);
        v.setTextViewText(R.id.today_main, main);
        v.setTextViewText(R.id.today_sub, sub);
        v.setViewVisibility(R.id.today_sub, sub.length() > 0 ? View.VISIBLE : View.GONE);
        v.setTextViewText(R.id.today_hrs, hrs);
        v.setViewVisibility(R.id.next_title, used > 0 ? View.VISIBLE : View.GONE);
        PendingIntent pi = WidgetData.openApp(c);
        if (pi != null) v.setOnClickPendingIntent(R.id.root_sh, pi);
        return v;
    }
}
