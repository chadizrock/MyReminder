package com.example.myreminder;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

public class AlarmActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setShowWhenLocked(true);
        setTurnScreenOn(true);
        LinearLayout root = Ui.column(this);
        root.setGravity(android.view.Gravity.CENTER);
        TextView t = Ui.add(root, new TextView(this));
        t.setText(getIntent().getStringExtra("title"));
        t.setTextSize(32);
        t.setGravity(android.view.Gravity.CENTER);
        Ui.button(root, "STOP ALARM", () -> {
            stopService(new Intent(this, AlarmService.class));
            finish();
        });
        setContentView(root);
    }
}
