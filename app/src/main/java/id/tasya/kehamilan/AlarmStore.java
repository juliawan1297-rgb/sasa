package id.tasya.kehamilan;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;

/** Menyimpan daftar alarm dari halaman web dan menjadwalkannya di AlarmManager Android. */
public final class AlarmStore {
    static final String PREFS = "alarms";
    static final String ACTION_ALARM = "id.tasya.kehamilan.ALARM";
    static final String ACTION_SNOOZE = "id.tasya.kehamilan.SNOOZE";
    static final String ACTION_DONE = "id.tasya.kehamilan.DONE";
    static final String EXTRA_TITLE = "title";
    static final String EXTRA_SPEECH = "speech";
    static final String EXTRA_MIN = "minute";
    static final String EXTRA_RC = "rc";
    static final String EXTRA_UNTIL = "until";
    static final String EXTRA_REPEATING = "repeating";
    static final int RC_BASE = 1000;
    static final int RC_SNOOZE = 9000;

    private AlarmStore() {
    }

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static void save(Context c, String alarmsJson, String configJson) {
        prefs(c).edit().putString("list", alarmsJson).putString("config", configJson).apply();
    }

    static JSONObject config(Context c) {
        try {
            return new JSONObject(prefs(c).getString("config", "{}"));
        } catch (JSONException e) {
            return new JSONObject();
        }
    }

    private static AlarmManager am(Context c) {
        return (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
    }

    private static Intent alarmIntent(Context c) {
        return new Intent(c, AlarmReceiver.class).setAction(ACTION_ALARM);
    }

    static void cancelAll(Context c) {
        int n = prefs(c).getInt("count", 0);
        for (int i = 0; i < n; i++) {
            PendingIntent pi = PendingIntent.getBroadcast(c, RC_BASE + i, alarmIntent(c),
                    PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
            if (pi != null) {
                am(c).cancel(pi);
                pi.cancel();
            }
        }
        prefs(c).edit().putInt("count", 0).apply();
    }

    static void scheduleAll(Context c) {
        cancelAll(c);
        JSONArray arr;
        try {
            arr = new JSONArray(prefs(c).getString("list", "[]"));
        } catch (JSONException e) {
            arr = new JSONArray();
        }
        for (int i = 0; i < arr.length(); i++) {
            JSONObject a = arr.optJSONObject(i);
            if (a == null) continue;
            schedule(c, RC_BASE + i, a.optInt("m"), a.optString("title"), a.optString("speech"), a.optLong("until", 0L));
        }
        prefs(c).edit().putInt("count", arr.length()).apply();
    }

    /** Waktu berikutnya untuk menit-ke-sekian dalam sehari, mengikuti jam dan zona waktu HP. */
    static long nextTrigger(int minuteOfDay) {
        Calendar cal = Calendar.getInstance();
        long now = cal.getTimeInMillis();
        cal.set(Calendar.HOUR_OF_DAY, minuteOfDay / 60);
        cal.set(Calendar.MINUTE, minuteOfDay % 60);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= now + 1000L) cal.add(Calendar.DAY_OF_YEAR, 1);
        return cal.getTimeInMillis();
    }

    static void schedule(Context c, int rc, int minuteOfDay, String title, String speech, long until) {
        long at = nextTrigger(minuteOfDay);
        if (until > 0 && at > until) return; // obat dengan lama minum tertentu sudah selesai
        Intent i = alarmIntent(c)
                .putExtra(EXTRA_RC, rc)
                .putExtra(EXTRA_MIN, minuteOfDay)
                .putExtra(EXTRA_TITLE, title)
                .putExtra(EXTRA_SPEECH, speech)
                .putExtra(EXTRA_UNTIL, until)
                .putExtra(EXTRA_REPEATING, true);
        setExact(c, rc, at, i);
    }

    static void snooze(Context c, String title, String speech, int minutes) {
        Intent i = alarmIntent(c)
                .putExtra(EXTRA_RC, RC_SNOOZE)
                .putExtra(EXTRA_TITLE, title)
                .putExtra(EXTRA_SPEECH, speech)
                .putExtra(EXTRA_REPEATING, false);
        setExact(c, RC_SNOOZE, System.currentTimeMillis() + minutes * 60_000L, i);
    }

    private static void setExact(Context c, int rc, long at, Intent i) {
        PendingIntent pi = PendingIntent.getBroadcast(c, rc, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        if (canExact(c)) {
            PendingIntent show = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class),
                    PendingIntent.FLAG_IMMUTABLE);
            am(c).setAlarmClock(new AlarmManager.AlarmClockInfo(at, show), pi);
        } else {
            am(c).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        }
    }

    static boolean canExact(Context c) {
        if (Build.VERSION.SDK_INT < 31) return true;
        return am(c).canScheduleExactAlarms();
    }
}
