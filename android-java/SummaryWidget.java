package it.turnigpg.app;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;
import org.json.JSONObject;

public class SummaryWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) mgr.updateAppWidget(id, build(context, id, mgr.getAppWidgetOptions(id)));
        mgr.notifyAppWidgetViewDataChanged(ids, R.id.sum_list);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager mgr, int id, Bundle opts) {
        mgr.updateAppWidget(id, build(context, id, opts));
        mgr.notifyAppWidgetViewDataChanged(id, R.id.sum_list);
    }

    static RemoteViews build(Context c, int id, Bundle opts) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_summary);
        JSONObject d = WidgetData.load(c);
        int bg = WidgetData.col(d, "bg", "#152038");
        int accent = WidgetData.col(d, "accent", "#45c4a8");
        int[] wh = { 250, 300 };
        WidgetData.sizeOf(opts, wh);
        WidgetData.frame(c, v, wh[0], wh[1], bg, accent, 26f);
        String head = "Turni Vigilanza";
        if (d != null) head = "Turni Vigilanza  \u00b7  " + d.optString("ym", "").toUpperCase();
        v.setTextViewText(R.id.sum_head, head);
        v.setTextColor(R.id.sum_head, accent);
        Intent svc = new Intent(c, SummaryService.class);
        svc.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
        svc.setData(Uri.parse(svc.toUri(Intent.URI_INTENT_SCHEME)));
        v.setRemoteAdapter(R.id.sum_list, svc);
        PendingIntent tpl = WidgetData.openAppTemplate(c);
        if (tpl != null) v.setPendingIntentTemplate(R.id.sum_list, tpl);
        PendingIntent pi = WidgetData.openApp(c);
        if (pi != null) v.setOnClickPendingIntent(R.id.sum_head, pi);
        return v;
    }
}
