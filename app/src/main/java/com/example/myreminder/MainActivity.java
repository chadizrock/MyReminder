package com.example.myreminder;
import android.app.*;
import android.content.Intent;
import android.os.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private ListView list;
    private List<Event> events;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = Ui.column(this);
        Ui.button(root, "Add Event", () -> edit(0))
            .setCompoundDrawablesWithIntrinsicBounds(R.drawable.icon, 0, 0, 0);
        FrameLayout body = new FrameLayout(this);
        root.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
        TextView empty = new TextView(this);
        body.addView(empty);
        empty.setText("No events yet. Tap Add Event.");
        list = new ListView(this);
        body.addView(list);
        list.setEmptyView(empty);
        list.setOnItemClickListener((p, v, i, id) -> edit(events.get(i).id));
        list.setOnItemLongClickListener((p, v, i, id) -> { menu(events.get(i)); return true; });
        footer(root);
        setContentView(root);
        if (Build.VERSION.SDK_INT >= 33)
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
    }

    private void footer(LinearLayout root) {
        LinearLayout f = new LinearLayout(this);
        f.setGravity(android.view.Gravity.CENTER);
        TextView t = new TextView(this);
        t.setText("Powered by: ");
        f.addView(t);
        int logo = getResources().getIdentifier("erichard_logo", "drawable", getPackageName());
        float d = getResources().getDisplayMetrics().density;
        if (logo != 0) {
            ImageView img = new ImageView(this);
            img.setImageResource(logo);
            img.setAdjustViewBounds(true);
            img.setContentDescription("eRichard");
            f.addView(img, -2, (int) (32 * d));
        } else {
            TextView name = new TextView(this);
            name.setText("eRichard");
            name.setTextColor(0xFF3949AB);
            f.addView(name);
        }
        f.setMinimumHeight((int) (48 * d));
        f.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://erichard.online")));
            } catch (android.content.ActivityNotFoundException ex) {
                Toast.makeText(this, "No browser found", Toast.LENGTH_SHORT).show();
            }
        });
        Ui.add(root, f);
    }

    @Override protected void onResume() { super.onResume(); refresh(); }

    private void refresh() {
        events = Event.all(this);
        List<String> rows = new ArrayList<>();
        for (Event e : events) rows.add((e.pinned ? "📌 " : "") + e.title + "\n"
            + android.text.format.DateFormat.format("EEE, MMM d yyyy  h:mm a", e.time)
            + (e.time <= System.currentTimeMillis() ? "  (done)" : ""));
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows));
    }

    private void edit(int id) { startActivity(new Intent(this, EditActivity.class).putExtra("id", id)); }

    private void menu(Event e) {
        new AlertDialog.Builder(this).setTitle(e.title)
            .setItems(new String[]{e.pinned ? "Unpin" : "Pin", "Edit", "Delete"}, (d, w) -> {
                if (w == 0) { e.pinned = !e.pinned; Event.put(this, e.id, e); refresh(); }
                else if (w == 1) edit(e.id);
                else new AlertDialog.Builder(this).setMessage("Delete this event?")
                    .setPositiveButton("Delete", (x, y) -> {
                        Alarms.cancel(this, e.id); Event.put(this, e.id, null); refresh();
                    }).setNegativeButton("Cancel", null).show();
            }).show();
    }
}
