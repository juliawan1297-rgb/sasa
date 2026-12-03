package id.tasya.kehamilan;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Menerima alarm dari AlarmManager dan tombol "Sudah" / "Tunda" di notifikasi. */
public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context c, Intent intent) {
        String action = intent.getAction();
        String title = nz(intent.getStringExtra(AlarmStore.EXTRA_TITLE));
        String speech = nz(intent.getStringExtra(AlarmStore.EXTRA_SPEECH));

        if (AlarmStore.ACTION_ALARM.equals(action)) {
            long until = intent.getLongExtra(AlarmStore.EXTRA_UNTIL, 0L);
            if (intent.getBooleanExtra(AlarmStore.EXTRA_REPEATING, false)) {
                // Jadwalkan ulang untuk besok di jam yang sama.
                AlarmStore.schedule(c, intent.getIntExtra(AlarmStore.EXTRA_RC, AlarmStore.RC_BASE),
                        intent.getIntExtra(AlarmStore.EXTRA_MIN, 0), title, speech, until);
            }
            if (until > 0 && System.currentTimeMillis() > until) return;
            Intent s = new Intent(c, AlarmService.class)
                    .setAction(AlarmService.ACTION_RING)
                    .putExtra(AlarmStore.EXTRA_TITLE, title)
                    .putExtra(AlarmStore.EXTRA_SPEECH, speech);
            try {
                c.startForegroundService(s);
            } catch (RuntimeException e) {
                // Bila sistem menolak layanan latar depan, tetap tampilkan notifikasi.
                AlarmService.notifyOnly(c, title, speech);
            }
        } else if (AlarmStore.ACTION_SNOOZE.equals(action)) {
            AlarmStore.snooze(c, title, speech, 10);
            stopRinging(c);
        } else if (AlarmStore.ACTION_DONE.equals(action)) {
            stopRinging(c);
        }
    }

    static void stopRinging(Context c) {
        c.stopService(new Intent(c, AlarmService.class));
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (nm != null) nm.cancel(AlarmService.NOTIF_ID);
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}
