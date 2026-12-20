package it.turnigpg.app;

import android.app.PendingIntent;
import android.content.Context;
import android.view.View;
import android.widget.RemoteViews;
import org.json.JSONArray;
import org.json.JSONObject;

public class ShiftsCompact {
    static RemoteViews build(Context c, boolean big) {
        RemoteViews v = new RemoteViews(c.getPackageName(), big ? R.layout.widget_shifts_2x2 : R.layout.widget_shifts_2x1);
        JSONObject d = WidgetData.load(c);
        int bg = WidgetData.col(d, "bg", "#152038");
        int accent = WidgetData.col(d, "accent", "#45c4a8");
        int ink = WidgetData.col(d, "ink", "#e7edf8");
        int muted = WidgetData.col(d, "muted", "#9aa8c2");
        WidgetData.tint(v, R.id.w_bg, bg, 170);
        WidgetData.tint(v, R.id.w_line, accent, 130);
        v.setInt(R.id.w_gloss, "setImageAlpha", 150);
        String today = WidgetData.todayIso();
        String dayLab = "OGGI";
        String main = "Apri l'app";
        String sub = "";
        String next = "";
        String nextDay = "";
        int lines = 1;
        try {
            if (d != null) {
                JSONArray a = d.getJSONArray("shifts");
                main = "Nessun turno";
                for (int i = 0; i < a.length(); i++) {
                    JSONObject s = a.getJSONObject(i);
                    String iso = s.optString("d", "");
                    if (iso.equals(today)) {
                        dayLab = "OGGI  \u00b7  " + s.optString("lab", "").toUpperCase();
                        main = ShiftsWidget.mainText(s);
                        sub = s.optString("pz", "");
                        String[] ln = WidgetData.lines(s);
                        if (ln.length > 1) { main = WidgetData.join(ln); sub = ""; lines = ln.length; }
                        String h = s.optString("h", "");
                        if (h.length() > 0) dayLab = dayLab + "  \u00b7  " + h;
                    } else if (iso.compareTo(today) > 0 && next.length() == 0) {
                        nextDay = s.optString("lab", "");
                        next = ShiftsWidget.mainText(s);
                    }
                }
            }
        } catch (Exception e) {
            // testi predefiniti
        }
        v.setTextViewText(R.id.today_day, dayLab);
        v.setTextColor(R.id.today_day, accent);
        v.setTextViewText(R.id.today_main, main);
        if (lines > 1) v.setInt(R.id.today_main, "setMaxLines", Math.min(lines, 4));
        v.setTextColor(R.id.today_main, ink);
        if (big) {
            v.setTextViewText(R.id.today_sub, sub);
            v.setTextColor(R.id.today_sub, muted);
            v.setViewVisibility(R.id.row1, next.length() > 0 ? View.VISIBLE : View.GONE);
            v.setTextViewText(R.id.r1_d, nextDay);
            v.setTextColor(R.id.r1_d, accent);
            v.setTextViewText(R.id.r1_t, next);
            v.setTextColor(R.id.r1_t, ink);
        }
        PendingIntent pi = WidgetData.openApp(c);
        if (pi != null) v.setOnClickPendingIntent(R.id.root_sh, pi);
        return v;
    }
}
