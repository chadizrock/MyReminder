package com.example.myreminder;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

public class AlarmActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (android.os.Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
            | android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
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
