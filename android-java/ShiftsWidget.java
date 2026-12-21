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
        for (int id : ids) mgr.updateAppWidget(id, build(context, id, mgr.getAppWidgetOptions(id)));
        mgr.notifyAppWidgetViewDataChanged(ids, R.id.sh_list);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager mgr, int id, android.os.Bundle opts) {
        mgr.updateAppWidget(id, build(context, id, opts));
        mgr.notifyAppWidgetViewDataChanged(id, R.id.sh_list);
    }

    static String mainText(JSONObject s) {
        String r = s.optString("r", "");
        return r.length() > 0 ? r : s.optString("t", "");
    }

    static RemoteViews build(Context c, int id, android.os.Bundle opts) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_shifts);
        JSONObject d = WidgetData.load(c);
        int bg = WidgetData.col(d, "bg", "#152038");
        int accent = WidgetData.col(d, "accent", "#45c4a8");
        int[] wh = { 250, 300 };
        WidgetData.sizeOf(opts, wh);
        WidgetData.frame(c, v, wh[0], wh[1], bg, accent, 26f);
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
