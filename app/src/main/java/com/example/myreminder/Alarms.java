package com.example.myreminder;
import android.app.*;
import android.content.*;

class Alarms {
    static final int FLAGS = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;

    static PendingIntent intent(Context c, int id) {
        return PendingIntent.getBroadcast(c, id, new Intent(c, AlarmReceiver.class).putExtra("id", id), FLAGS);
    }
    static void cancel(Context c, int id) { c.getSystemService(AlarmManager.class).cancel(intent(c, id)); }

    static void schedule(Context c, Event e) {
        cancel(c, e.id);
        if (e.time <= System.currentTimeMillis()) return;
        PendingIntent show = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), FLAGS);
        try {
            c.getSystemService(AlarmManager.class)
                .setAlarmClock(new AlarmManager.AlarmClockInfo(e.time, show), intent(c, e.id));
        } catch (SecurityException ex) {
            android.widget.Toast.makeText(c, "Allow \"Alarms & reminders\" in app settings", 1).show();
        }
    }
}
