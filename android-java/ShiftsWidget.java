package it.turnigpg.app;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;
import org.json.JSONObject;

public class ShiftsWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) mgr.updateAppWidget(id, build(context, id));
        mgr.notifyAppWidgetViewDataChanged(ids, R.id.sh_list);
    }

    static String mainText(JSONObject s) {
        String r = s.optString("r", "");
        return r.length() > 0 ? r : s.optString("t", "");
    }

    static RemoteViews build(Context c, int id) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_shifts);
        JSONObject d = WidgetData.load(c);
        int bg = WidgetData.col(d, "bg", "#152038");
        int accent = WidgetData.col(d, "accent", "#45c4a8");
        WidgetData.tint(v, R.id.w_bg, bg, 170);
        WidgetData.tint(v, R.id.w_line, accent, 130);
        v.setInt(R.id.w_gloss, "setImageAlpha", 150);
        v.setTextColor(R.id.sh_head, accent);
        Intent svc = new Intent(c, ShiftsService.class);
        svc.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
        svc.setData(Uri.parse(svc.toUri(Intent.URI_INTENT_SCHEME)));
        v.setRemoteAdapter(R.id.sh_list, svc);
        PendingIntent tpl = WidgetData.openAppTemplate(c);
        if (tpl != null) v.setPendingIntentTemplate(R.id.sh_list, tpl);
        PendingIntent pi = WidgetData.openApp(c);
        if (pi != null) v.setOnClickPendingIntent(R.id.sh_head, pi);
        return v;
    }
}
