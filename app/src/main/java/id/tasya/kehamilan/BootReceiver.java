package id.tasya.kehamilan;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Menjadwalkan ulang semua alarm setelah HP dinyalakan ulang, aplikasi diperbarui, atau jam/zona waktu diubah. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        AlarmStore.scheduleAll(c);
    }
}
