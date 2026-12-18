package it.turnigpg.app;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.app.PendingIntent;
import android.content.Context;
import android.widget.RemoteViews;
import org.json.JSONArray;
import org.json.JSONObject;

public class SummaryWidget extends AppWidgetProvider {
    static final int[] IDS = {
        R.id.s1, R.id.s2, R.id.s3, R.id.s4, R.id.s5, R.id.s6,
        R.id.s7, R.id.s8, R.id.s9, R.id.s10, R.id.s11, R.id.s12
    };

    @Override
    public void onUpdate(Context context, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) mgr.updateAppWidget(id, build(context));
    }

    static RemoteViews build(Context c) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_summary);
        JSONObject d = WidgetData.load(c);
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
        for (int i = 0; i < 12; i++) v.setTextViewText(IDS[i], vals[i]);
        PendingIntent pi = WidgetData.openApp(c);
        if (pi != null) v.setOnClickPendingIntent(R.id.root_sum, pi);
        return v;
    }
}
