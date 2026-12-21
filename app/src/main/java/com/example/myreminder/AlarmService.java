package com.example.myreminder;
import android.app.*;
import android.content.*;
import android.media.*;
import android.net.Uri;
import android.os.*;

public class AlarmService extends Service {
    private MediaPlayer player;
    private int oldVolume = -1;

    @Override public int onStartCommand(Intent i, int flags, int startId) {
        if (i == null || "STOP".equals(i.getAction())) { stopSelf(); return START_NOT_STICKY; }
        Event e = Event.find(this, i.getIntExtra("id", 0));
        String title = e == null ? "Reminder" : e.title;

        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel("alarm", "Alarms", NotificationManager.IMPORTANCE_HIGH);
            ch.setSound(null, null);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
            builder = new Notification.Builder(this, "alarm");
        } else builder = new Notification.Builder(this).setPriority(Notification.PRIORITY_MAX);
        PendingIntent full = PendingIntent.getActivity(this, 1,
            new Intent(this, AlarmActivity.class).putExtra("title", title), Alarms.FLAGS);
        PendingIntent stop = PendingIntent.getService(this, 2,
            new Intent(this, AlarmService.class).setAction("STOP"), Alarms.FLAGS);
        startForeground(1, builder
            .setSmallIcon(R.drawable.icon).setContentTitle(title).setContentText("Tap to open")
            .setCategory(Notification.CATEGORY_ALARM).setFullScreenIntent(full, true).setContentIntent(full)
            .addAction(new Notification.Action.Builder(null, "STOP", stop).build()).build());
        if (e != null) ring(e);
        return START_NOT_STICKY;
    }

    private void ring(Event e) {
        release();
        AudioManager am = getSystemService(AudioManager.class);
        if (oldVolume < 0) oldVolume = am.getStreamVolume(AudioManager.STREAM_ALARM);
        am.setStreamVolume(AudioManager.STREAM_ALARM,
            Math.round(am.getStreamMaxVolume(AudioManager.STREAM_ALARM) * e.volume / 100f), 0);
        Uri def = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        if (!play(e.tone.isEmpty() ? def : Uri.parse(e.tone))) play(def);
        if (e.vibrate) {
            Vibrator v = getSystemService(Vibrator.class);
            long[] pattern = {0, 800, 600};
            AudioAttributes alarm = new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build();
            if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createWaveform(pattern, 0), alarm);
            else v.vibrate(pattern, 0, alarm);
        }
    }

    private boolean play(Uri uri) {
        try {
            player = new MediaPlayer();
            player.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
            player.setDataSource(this, uri);
            player.setLooping(true);
            player.setWakeMode(this, PowerManager.PARTIAL_WAKE_LOCK);
            player.prepare();
            player.start();
            return true;
        } catch (Exception ex) { release(); return false; }
    }

    private void release() {
        if (player != null) { player.release(); player = null; }
        getSystemService(Vibrator.class).cancel();
    }

    @Override public void onDestroy() {
        release();
        if (oldVolume >= 0) getSystemService(AudioManager.class)
            .setStreamVolume(AudioManager.STREAM_ALARM, oldVolume, 0);
    }
    @Override public IBinder onBind(Intent i) { return null; }
}
