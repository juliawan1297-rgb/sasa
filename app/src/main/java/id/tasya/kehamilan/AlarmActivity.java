package id.tasya.kehamilan;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Layar alarm penuh yang muncul di atas layar kunci. */
public class AlarmActivity extends Activity {
    private TextView clock, titleView, speechView;
    private String title = "", speech = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(24), dp(24), dp(24), dp(24));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFFD6336C, 0xFF5C1236}));

        clock = text(56, true);
        titleView = text(26, true);
        speechView = text(18, false);
        speechView.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable box = new GradientDrawable();
        box.setColor(0x26FFFFFF);
        box.setCornerRadius(dp(14));
        speechView.setBackground(box);

        root.addView(clock);
        root.addView(space(8));
        root.addView(titleView);
        root.addView(space(16));
        root.addView(speechView);
        root.addView(space(24));
        root.addView(button("Sudah saya lakukan", true, v -> send(AlarmStore.ACTION_DONE)));
        root.addView(space(10));
        root.addView(button("Ingatkan lagi 10 menit", false, v -> send(AlarmStore.ACTION_SNOOZE)));
        root.addView(space(10));
        root.addView(button("Tutup", false, v -> send(AlarmStore.ACTION_DONE)));
        setContentView(root);
        show(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        show(intent);
    }

    private void show(Intent i) {
        title = i.getStringExtra(AlarmStore.EXTRA_TITLE);
        speech = i.getStringExtra(AlarmStore.EXTRA_SPEECH);
        if (title == null) title = "";
        if (speech == null) speech = "";
        clock.setText(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()));
        titleView.setText(title);
        speechView.setText("“" + speech + "”");
    }

    private void send(String action) {
        Intent b = new Intent(this, AlarmReceiver.class).setAction(action)
                .putExtra(AlarmStore.EXTRA_TITLE, title)
                .putExtra(AlarmStore.EXTRA_SPEECH, speech);
        sendBroadcast(b);
        finish();
    }

    private TextView text(int sp, boolean bold) {
        TextView t = new TextView(this);
        t.setTextColor(Color.WHITE);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private Button button(String label, boolean primary, android.view.View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        b.setTextColor(primary ? 0xFFA61E54 : Color.WHITE);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(14));
        if (primary) bg.setColor(Color.WHITE);
        else {
            bg.setColor(Color.TRANSPARENT);
            bg.setStroke(dp(2), Color.WHITE);
        }
        b.setBackground(bg);
        b.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(56));
        b.setLayoutParams(lp);
        return b;
    }

    private android.view.View space(int h) {
        android.view.View v = new android.view.View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(h)));
        return v;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
