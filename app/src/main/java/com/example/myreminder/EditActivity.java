package com.example.myreminder;
import android.app.*;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.widget.*;
import java.util.Calendar;

public class EditActivity extends Activity {
    private Event e;
    private final Calendar cal = Calendar.getInstance();
    private Button date, time;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        e = Event.find(this, getIntent().getIntExtra("id", 0));
        boolean isNew = e == null;
        if (isNew) { e = new Event(); e.time = System.currentTimeMillis() + 3600000; }
        setTitle(isNew ? "Add Event" : "Edit Event");
        cal.setTimeInMillis(b == null ? e.time : b.getLong("time"));
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (b != null) e.tone = b.getString("tone");

        LinearLayout root = Ui.column(this);
        EditText title = Ui.add(root, new EditText(this));
        title.setId(1);
        title.setHint("Event title");
        title.setText(e.title);
        date = Ui.button(root, "", () -> new DatePickerDialog(this, (v, y, m, d) -> {
            cal.set(y, m, d); labels();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show());
        time = Ui.button(root, "", () -> new TimePickerDialog(this, (v, h, m) -> {
            cal.set(Calendar.HOUR_OF_DAY, h); cal.set(Calendar.MINUTE, m); labels();
        }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), DateFormat.is24HourFormat(this)).show());
        date.setCompoundDrawablesWithIntrinsicBounds(R.drawable.icon, 0, 0, 0);
        labels();
        Ui.button(root, "Choose alarm tone", this::pickTone);
        Ui.add(root, new TextView(this)).setText("Alarm volume");
        SeekBar volume = Ui.add(root, new SeekBar(this));
        volume.setId(2);
        volume.setMax(100);
        volume.setProgress(e.volume);
        Switch vibrate = Ui.add(root, new Switch(this));
        vibrate.setId(3);
        vibrate.setText("Vibrate");
        vibrate.setChecked(e.vibrate);
        CheckBox pin = Ui.add(root, new CheckBox(this));
        pin.setId(4);
        pin.setText("Pin event");
        pin.setChecked(e.pinned);
        Ui.button(root, "Save", () -> {
            String t = title.getText().toString().trim();
            if (t.isEmpty()) { title.setError("Required"); return; }
            if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
                Toast.makeText(this, "Pick a future date and time", 0).show(); return;
            }
            if (e.id == 0) e.id = Event.nextId(this);
            e.title = t; e.time = cal.getTimeInMillis(); e.volume = volume.getProgress();
            e.vibrate = vibrate.isChecked(); e.pinned = pin.isChecked();
            Event.put(this, e.id, e);
            Alarms.schedule(this, e);
            finish();
        });
        if (!isNew) Ui.button(root, "Delete", () -> new AlertDialog.Builder(this).setMessage("Delete this event?")
            .setPositiveButton("Delete", (d, w) -> {
                Alarms.cancel(this, e.id); Event.put(this, e.id, null); finish();
            }).setNegativeButton("Cancel", null).show());
        ScrollView s = new ScrollView(this);
        s.addView(root);
        setContentView(s);
    }

    private void labels() {
        date.setText("Date: " + DateFormat.format("EEE, MMM d yyyy", cal));
        time.setText("Alarm time: " + DateFormat.getTimeFormat(this).format(cal.getTime()));
    }

    private void pickTone() {
        Intent i = new Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
            .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
            .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false);
        if (!e.tone.isEmpty()) i.putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(e.tone));
        startActivityForResult(i, 1);
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        if (res != RESULT_OK || data == null) return;
        Uri u = data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI);
        if (u != null) e.tone = u.toString();
    }

    @Override protected void onSaveInstanceState(Bundle b) {
        super.onSaveInstanceState(b);
        b.putLong("time", cal.getTimeInMillis());
        b.putString("tone", e.tone);
    }
}
