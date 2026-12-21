package com.example.myreminder;
import android.app.Activity;
import android.view.View;
import android.widget.*;

class Ui {
    static LinearLayout column(Activity a) {
        LinearLayout l = new LinearLayout(a);
        l.setOrientation(LinearLayout.VERTICAL);
        int p = (int) (16 * a.getResources().getDisplayMetrics().density);
        l.setPadding(p, p, p, p);
        return l;
    }
    static <T extends View> T add(LinearLayout l, T v) { l.addView(v, -1, -2); return v; }
    static Button button(LinearLayout l, String text, Runnable r) {
        Button b = add(l, new Button(l.getContext()));
        b.setText(text);
        b.setOnClickListener(v -> r.run());
        return b;
    }
}
