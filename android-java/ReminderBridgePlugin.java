package it.turnigpg.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import org.json.JSONArray;
import org.json.JSONObject;

@CapacitorPlugin(name = "ReminderBridge")
public class ReminderBridgePlugin extends Plugin {
    static final String PREFS = "turni_rem";

    static void apply(Context c, String json, boolean replace) {
        SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        try {
            if (replace) {
                String old = sp.getString("items", "[]");
                JSONArray o = new JSONArray(old);
                for (int k = 0; k < o.length(); k++) ReminderReceiver.cancel(c, o.getJSONObject(k).getInt("id"));
            }
            JSONArray a = new JSONArray(json);
            long now = System.currentTimeMillis();
            for (int k = 0; k < a.length(); k++) {
                JSONObject it = a.getJSONObject(k);
                long ts = it.getLong("ts");
                if (ts <= now) continue;
                ReminderReceiver.schedule(c, it.getInt("id"), ts, it.optString("title", "Scadenziario"), it.optString("body", ""), it.optBoolean("alarm", false));
            }
            sp.edit().putString("items", json).apply();
        } catch (Exception e) {
            // dati non validi: non programmo nulla
        }
    }

    static void rescheduleSaved(Context c) {
        String s = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("items", "[]");
        apply(c, s, false);
    }

    static boolean notifOk(Context c) {
        if (Build.VERSION.SDK_INT < 33) return true;
        return c.checkSelfPermission("android.permission.POST_NOTIFICATIONS") == PackageManager.PERMISSION_GRANTED;
    }

    @PluginMethod
    public void schedule(PluginCall call) {
        String items = call.getString("items", "[]");
        apply(getContext(), items, true);
        call.resolve();
    }

    @PluginMethod
    public void permissions(PluginCall call) {
        JSObject r = new JSObject();
        r.put("notifications", notifOk(getContext()));
        call.resolve(r);
    }

    @PluginMethod
    public void requestPermissions(PluginCall call) {
        try {
            if (Build.VERSION.SDK_INT >= 33 && !notifOk(getContext()) && getActivity() != null) {
                getActivity().requestPermissions(new String[] { "android.permission.POST_NOTIFICATIONS" }, 4711);
            }
        } catch (Exception e) {
            // niente
        }
        JSObject r = new JSObject();
        r.put("notifications", notifOk(getContext()));
        call.resolve(r);
    }

    @PluginMethod
    public void test(PluginCall call) {
        ReminderReceiver.schedule(getContext(), 424242, System.currentTimeMillis() + 8000, "Prova promemoria", "Le notifiche dello scadenziario funzionano.", false);
        call.resolve();
    }
}
