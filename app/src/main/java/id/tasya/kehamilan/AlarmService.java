package id.tasya.kehamilan;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.drawable.Icon;
import android.media.AudioAttributes;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;

import org.json.JSONObject;

import java.util.Locale;
import java.util.Set;

/**
 * Membunyikan alarm: nada, getar, lalu suara wanita berbahasa Indonesia membacakan pengingat.
 * Berjalan sebagai layanan latar depan sehingga tetap bersuara walau HP terkunci.
 */
public class AlarmService extends Service implements TextToSpeech.OnInitListener {
    static final String ACTION_RING = "id.tasya.kehamilan.RING";
    static final String CHANNEL = "alarm_suara";
    static final int NOTIF_ID = 77;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private boolean pendingSpeak = false;
    private Ringtone ringtone;
    private PowerManager.WakeLock wakeLock;
    private JSONObject cfg = new JSONObject();
    private String speech = "";
    private int repeats = 0;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null || !ACTION_RING.equals(intent.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }
        String title = nz(intent.getStringExtra(AlarmStore.EXTRA_TITLE));
        speech = nz(intent.getStringExtra(AlarmStore.EXTRA_SPEECH));
        cfg = AlarmStore.config(this);

        Notification n = buildNotification(this, title, speech);
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        } else {
            startForeground(NOTIF_ID, n);
        }
        acquireWakeLock();
        handler.removeCallbacksAndMessages(null);
        repeats = 0;
        ring();
        handler.postDelayed(this::finishRinging, 4 * 60_000L);
        return START_NOT_STICKY;
    }

    private void ring() {
        boolean chime = cfg.optBoolean("chime", true);
        if (cfg.optBoolean("vib", true)) vibrate();
        if (chime) playChime();
        if (cfg.optBoolean("speak", true)) handler.postDelayed(this::speakNow, chime ? 2500L : 300L);
        if (cfg.optBoolean("repeat", true) && repeats < 2) {
            handler.postDelayed(() -> {
                repeats++;
                ring();
            }, 60_000L);
        }
    }

    private void playChime() {
        try {
            Uri uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            if (ringtone != null && ringtone.isPlaying()) ringtone.stop();
            ringtone = RingtoneManager.getRingtone(this, uri);
            if (ringtone == null) return;
            ringtone.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build());
            ringtone.play();
            handler.postDelayed(() -> {
                if (ringtone != null && ringtone.isPlaying()) ringtone.stop();
            }, 2400L);
        } catch (RuntimeException ignored) {
        }
    }

    @SuppressWarnings("deprecation")
    private void vibrate() {
        try {
            Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (v != null && v.hasVibrator()) {
                v.vibrate(VibrationEffect.createWaveform(new long[]{0, 500, 250, 500, 250, 500}, -1));
            }
        } catch (RuntimeException ignored) {
        }
    }

    private void speakNow() {
        if (speech.isEmpty()) return;
        if (tts == null) {
            pendingSpeak = true;
            tts = new TextToSpeech(this, this);
            return;
        }
        if (ttsReady) doSpeak();
        else pendingSpeak = true;
    }

    @Override
    public void onInit(int status) {
        if (status != TextToSpeech.SUCCESS || tts == null) return;
        ttsReady = true;
        applyVoice(tts, cfg.optString("voice", ""), (float) cfg.optDouble("rate", 0.95));
        tts.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build());
        if (pendingSpeak) {
            pendingSpeak = false;
            doSpeak();
        }
    }

    private void doSpeak() {
        tts.speak(speech, TextToSpeech.QUEUE_FLUSH, null, "alarm" + repeats);
    }

    /** Memilih suara Bahasa Indonesia; bila tidak dipilih, pakai suara bawaan Indonesia (umumnya wanita). */
    static void applyVoice(TextToSpeech t, String wanted, float rate) {
        t.setLanguage(new Locale("id", "ID"));
        try {
            Set<Voice> voices = t.getVoices();
            if (voices != null && wanted != null && !wanted.isEmpty()) {
                for (Voice v : voices) {
                    if (wanted.equals(v.getName())) {
                        t.setVoice(v);
                        break;
                    }
                }
            }
        } catch (RuntimeException ignored) {
        }
        t.setSpeechRate(rate > 0 ? rate : 0.95f);
        t.setPitch(1.1f);
    }

    private void acquireWakeLock() {
        try {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (pm == null) return;
            if (wakeLock != null && wakeLock.isHeld()) wakeLock.release();
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "kehamilan:alarm");
            wakeLock.acquire(5 * 60_000L);
        } catch (RuntimeException ignored) {
        }
    }

    private void finishRinging() {
        handler.removeCallbacksAndMessages(null);
        if (ringtone != null && ringtone.isPlaying()) ringtone.stop();
        stopForeground(Service.STOP_FOREGROUND_DETACH); // notifikasi tetap terlihat
        stopSelf();
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (ringtone != null && ringtone.isPlaying()) ringtone.stop();
        if (tts != null) {
            tts.stop();
            tts.shutdown();
            tts = null;
        }
        if (wakeLock != null && wakeLock.isHeld()) wakeLock.release();
        super.onDestroy();
    }

    // ---------- notifikasi ----------

    static void ensureChannel(Context c) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (nm == null || nm.getNotificationChannel(CHANNEL) != null) return;
        NotificationChannel ch = new NotificationChannel(CHANNEL,
                c.getString(R.string.channel_name), NotificationManager.IMPORTANCE_HIGH);
        ch.setSound(null, null);       // suara dibunyikan sendiri oleh layanan
        ch.enableVibration(false);
        ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        nm.createNotificationChannel(ch);
    }

    static Notification buildNotification(Context c, String title, String speech) {
        ensureChannel(c);
        Intent full = new Intent(c, AlarmActivity.class)
                .putExtra(AlarmStore.EXTRA_TITLE, title)
                .putExtra(AlarmStore.EXTRA_SPEECH, speech)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_USER_ACTION);
        PendingIntent fullPi = PendingIntent.getActivity(c, 1, full,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        PendingIntent donePi = PendingIntent.getBroadcast(c, 2,
                new Intent(c, AlarmReceiver.class).setAction(AlarmStore.ACTION_DONE),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        PendingIntent snoozePi = PendingIntent.getBroadcast(c, 3,
                new Intent(c, AlarmReceiver.class).setAction(AlarmStore.ACTION_SNOOZE)
                        .putExtra(AlarmStore.EXTRA_TITLE, title)
                        .putExtra(AlarmStore.EXTRA_SPEECH, speech),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Icon icon = Icon.createWithResource(c, R.drawable.ic_stat_alarm);
        return new Notification.Builder(c, CHANNEL)
                .setSmallIcon(R.drawable.ic_stat_alarm)
                .setColor(0xFFC2255C)
                .setContentTitle(title)
                .setContentText(speech)
                .setStyle(new Notification.BigTextStyle().bigText(speech))
                .setCategory(Notification.CATEGORY_ALARM)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setContentIntent(fullPi)
                .setFullScreenIntent(fullPi, true)
                .setAutoCancel(true)
                .addAction(new Notification.Action.Builder(icon, "Sudah", donePi).build())
                .addAction(new Notification.Action.Builder(icon, "Tunda 10 menit", snoozePi).build())
                .build();
    }

    static void notifyOnly(Context c, String title, String speech) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (nm != null) nm.notify(NOTIF_ID, buildNotification(c, title, speech));
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}
