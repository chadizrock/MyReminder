package com.example.myreminder;
import android.content.Context;
import android.content.SharedPreferences;
import org.json.*;
import java.util.*;

public class Event {
    int id, volume = 80;
    long time;
    String title = "", tone = "";
    boolean pinned, vibrate = true;

    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences("events", 0); }

    static List<Event> all(Context c) {
        List<Event> list = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(prefs(c).getString("list", "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                Event e = new Event();
                e.id = o.getInt("id"); e.time = o.getLong("time"); e.volume = o.getInt("volume");
                e.title = o.getString("title"); e.tone = o.getString("tone");
                e.pinned = o.getBoolean("pinned"); e.vibrate = o.getBoolean("vibrate");
                list.add(e);
            }
        } catch (JSONException ex) { android.util.Log.e("Event", "load", ex); }
        Collections.sort(list, (x, y) -> x.pinned != y.pinned ? (x.pinned ? -1 : 1) : Long.compare(x.time, y.time));
        return list;
    }

    static Event find(Context c, int id) {
        for (Event e : all(c)) if (e.id == id) return e;
        return null;
    }

    static int nextId(Context c) {
        int id = prefs(c).getInt("next", 1);
        prefs(c).edit().putInt("next", id + 1).apply();
        return id;
    }

    /** Replaces the event with this id; removes it when e is null. */
    static void put(Context c, int id, Event e) {
        List<Event> list = all(c);
        for (Iterator<Event> it = list.iterator(); it.hasNext(); ) if (it.next().id == id) it.remove();
        if (e != null) list.add(e);
        JSONArray a = new JSONArray();
        try {
            for (Event x : list)
                a.put(new JSONObject().put("id", x.id).put("time", x.time).put("volume", x.volume)
                    .put("title", x.title).put("tone", x.tone).put("pinned", x.pinned).put("vibrate", x.vibrate));
        } catch (JSONException ex) { throw new RuntimeException(ex); }
        prefs(c).edit().putString("list", a.toString()).apply();
    }
}
