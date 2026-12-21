package com.example.myreminder;
import android.content.*;

public class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        for (Event e : Event.all(c)) Alarms.schedule(c, e);
    }
}
