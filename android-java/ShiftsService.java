package it.turnigpg.app;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class ShiftsService extends RemoteViewsService {
    @Override
    public RemoteViewsFactory onGetViewFactory(Intent intent) {
        return new Factory(getApplicationContext(), intent.getIntExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID, 0));
    }

    static class Item {
        int type; // 0 oggi, 1 titolo, 2 giorno
        String day = "";
        String main = "";
        String lines = "";
        String sub = "";
        String hrs = "";
        boolean multi;
    }

    static class Factory implements RemoteViewsFactory {
        final Context c;
        final List<Item> items = new ArrayList<Item>();
        JSONObject d;
        final int wid;

        Factory(Context c, int wid) { this.c = c; this.wid = wid; }

        @Override public void onCreate() { }
        @Override public void onDestroy() { items.clear(); }

        @Override
        public void onDataSetChanged() {
            items.clear();
            d = WidgetData.load(c);
            WidgetData.syncOuter(c, wid, true);
            String today = WidgetData.todayIso();
            Item t = new Item();
            t.type = 0; t.day = "OGGI"; t.main = "Apri l'app per caricare i turni";
            items.add(t);
            List<Item> next = new ArrayList<Item>();
            try {
                if (d != null) {
                    JSONArray a = d.getJSONArray("shifts");
                    t.main = "Nessun turno oggi";
                    for (int i = 0; i < a.length(); i++) {
                        JSONObject s = a.getJSONObject(i);
                        String iso = s.optString("d", "");
                        String[] ln = WidgetData.lines(s);
                        String h = s.optString("h", "");
                        if (iso.equals(today)) {
                            t.day = "OGGI  \u00b7  " + s.optString("lab", "").toUpperCase();
                            String pz = s.optString("pz", "");
                            if (ln.length > 1) {
                                t.multi = true;
                                t.lines = WidgetData.join(ln);
                                t.sub = s.optBoolean("sv", false) ? "Supervisore" : "";
                            } else {
                                t.main = ShiftsWidget.mainText(s);
                                t.sub = pz;
                                if (s.optBoolean("sv", false)) t.sub = (pz.length() > 0 ? pz + "  \u00b7  " : "") + "Supervisore";
                            }
                            t.hrs = h.length() > 0 ? h + " ore" : "";
                        } else if (iso.compareTo(today) > 0) {
                            Item n = new Item();
                            n.type = 2; n.day = s.optString("lab", "");
                            n.lines = WidgetData.join(ln); n.hrs = h;
                            next.add(n);
                        }
                    }
                }
            } catch (Exception e) {
                // testi predefiniti
            }
            if (next.size() > 0) {
                Item h = new Item(); h.type = 1; items.add(h);
                items.addAll(next);
            }
        }

        @Override public int getCount() { return items.size(); }

        @Override
        public RemoteViews getViewAt(int pos) {
            if (pos < 0 || pos >= items.size()) return null;
            Item it = items.get(pos);
            int bg = WidgetData.col(d, "bg", "#152038");
            int accent = WidgetData.col(d, "accent", "#45c4a8");
            int tile = WidgetData.col(d, "tile", "#1b2846");
            int ink = WidgetData.col(d, "ink", "#e7edf8");
            int muted = WidgetData.col(d, "muted", "#9aa8c2");
            int ot = WidgetData.col(d, "ot", "#f0a35f");
            RemoteViews v;
            if (it.type == 0) {
                v = new RemoteViews(c.getPackageName(), R.layout.item_today);
                WidgetData.tint(v, R.id.c_bg, tile, 130);
                WidgetData.tint(v, R.id.c_ln, accent, 170);
                v.setTextViewText(R.id.today_day, it.day); v.setTextColor(R.id.today_day, accent);
                v.setTextViewText(R.id.today_main, it.main); v.setTextColor(R.id.today_main, ink);
                v.setViewVisibility(R.id.today_main, it.multi ? View.GONE : View.VISIBLE);
                v.setTextViewText(R.id.today_lines, it.lines); v.setTextColor(R.id.today_lines, ink);
                v.setViewVisibility(R.id.today_lines, it.multi ? View.VISIBLE : View.GONE);
                v.setTextViewText(R.id.today_sub, it.sub); v.setTextColor(R.id.today_sub, muted);
                v.setViewVisibility(R.id.today_sub, it.sub.length() > 0 ? View.VISIBLE : View.GONE);
                v.setTextViewText(R.id.today_hrs, it.hrs); v.setTextColor(R.id.today_hrs, ot);
                v.setViewVisibility(R.id.today_hrs, it.hrs.length() > 0 ? View.VISIBLE : View.GONE);
                v.setOnClickFillInIntent(R.id.it_root, new Intent());
            } else if (it.type == 1) {
                v = new RemoteViews(c.getPackageName(), R.layout.item_title);
                v.setTextColor(R.id.it_title, muted);
            } else {
                v = new RemoteViews(c.getPackageName(), R.layout.item_day);
                v.setTextViewText(R.id.it_d, it.day); v.setTextColor(R.id.it_d, accent);
                v.setTextViewText(R.id.it_t, it.lines); v.setTextColor(R.id.it_t, ink);
                v.setTextViewText(R.id.it_h, it.hrs); v.setTextColor(R.id.it_h, ot);
                v.setOnClickFillInIntent(R.id.it_root, new Intent());
            }
            return v;
        }

        @Override public RemoteViews getLoadingView() { return null; }
        @Override public int getViewTypeCount() { return 3; }
        @Override public long getItemId(int pos) { return pos; }
        @Override public boolean hasStableIds() { return false; }
    }
}
