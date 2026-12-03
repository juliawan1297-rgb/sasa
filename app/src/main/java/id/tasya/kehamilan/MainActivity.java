package id.tasya.kehamilan;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Set;

/** Menampilkan aplikasi panduan (HTML di folder assets) dan menyediakan jembatan ke alarm Android. */
public class MainActivity extends Activity implements TextToSpeech.OnInitListener {
    private WebView web;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private volatile String voicesJson = "[]";

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(true);
        s.setTextZoom(100);

        web.addJavascriptInterface(new Bridge(), "AndroidApp");
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri u = request.getUrl();
                String scheme = u.getScheme();
                if ("http".equals(scheme) || "https".equals(scheme)) {
                    // Tautan sumber dibuka di browser HP.
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, u));
                    } catch (RuntimeException ignored) {
                    }
                    return true;
                }
                return false;
            }
        });
        if (savedInstanceState != null) web.restoreState(savedInstanceState);
        else web.loadUrl("file:///android_asset/index.html");

        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
        tts = new TextToSpeech(this, this);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        web.saveState(outState);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) web.evaluateJavascript("window.onNativeResume && window.onNativeResume()", null);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (web != null) web.evaluateJavascript("window.onNativeResume && window.onNativeResume()", null);
    }

    @Override
    public void onInit(int status) {
        if (status != TextToSpeech.SUCCESS) return;
        ttsReady = true;
        JSONArray arr = new JSONArray();
        try {
            Set<Voice> voices = tts.getVoices();
            if (voices != null) {
                for (Voice v : voices) {
                    String lang = v.getLocale().getLanguage();
                    if ("id".equals(lang) || "in".equals(lang)) arr.put(v.getName());
                }
            }
        } catch (RuntimeException ignored) {
        }
        voicesJson = arr.toString();
        web.post(() -> web.evaluateJavascript(
                "window.onNativeVoices && window.onNativeVoices(" + JSONObject.quote(voicesJson) + ")", null));
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        if (tts != null) tts.shutdown();
        if (web != null) web.destroy();
        super.onDestroy();
    }

    private void open(Intent i) {
        try {
            startActivity(i);
        } catch (RuntimeException e) {
            try {
                startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + getPackageName())));
            } catch (RuntimeException ignored) {
            }
        }
    }

    /** Fungsi yang bisa dipanggil dari halaman web lewat window.AndroidApp. */
    private class Bridge {
        @JavascriptInterface
        public boolean isNative() {
            return true;
        }

        @JavascriptInterface
        public void setAlarms(String alarmsJson, String configJson) {
            AlarmStore.save(MainActivity.this, alarmsJson, configJson);
            AlarmStore.scheduleAll(MainActivity.this);
        }

        @JavascriptInterface
        public void cancelAlarms() {
            AlarmStore.cancelAll(MainActivity.this);
            AlarmStore.save(MainActivity.this, "[]",
                    AlarmStore.prefs(MainActivity.this).getString("config", "{}"));
        }

        @JavascriptInterface
        public void testAlarm(String title, String speech) {
            Intent s = new Intent(MainActivity.this, AlarmService.class)
                    .setAction(AlarmService.ACTION_RING)
                    .putExtra(AlarmStore.EXTRA_TITLE, title)
                    .putExtra(AlarmStore.EXTRA_SPEECH, speech);
            startForegroundService(s);
        }

        @JavascriptInterface
        public void speak(String text, String voice, float rate) {
            runOnUiThread(() -> {
                if (!ttsReady || tts == null) return;
                AlarmService.applyVoice(tts, voice, rate);
                tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "preview");
            });
        }

        @JavascriptInterface
        public String voices() {
            return voicesJson;
        }

        @JavascriptInterface
        public boolean notificationsAllowed() {
            NotificationManager nm = getSystemService(NotificationManager.class);
            return nm != null && nm.areNotificationsEnabled();
        }

        @JavascriptInterface
        public void openNotificationSettings() {
            open(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName()));
        }

        @JavascriptInterface
        public boolean canExact() {
            return AlarmStore.canExact(MainActivity.this);
        }

        @JavascriptInterface
        public void openExactSettings() {
            if (Build.VERSION.SDK_INT >= 31) {
                open(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:" + getPackageName())));
            }
        }

        @JavascriptInterface
        public boolean canFullScreen() {
            if (Build.VERSION.SDK_INT < 34) return true;
            NotificationManager nm = getSystemService(NotificationManager.class);
            return nm != null && nm.canUseFullScreenIntent();
        }

        @JavascriptInterface
        public void openFullScreenSettings() {
            if (Build.VERSION.SDK_INT >= 34) {
                open(new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                        Uri.parse("package:" + getPackageName())));
            }
        }

        @JavascriptInterface
        public boolean ignoringBattery() {
            PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
            return pm != null && pm.isIgnoringBatteryOptimizations(getPackageName());
        }

        @SuppressLint("BatteryLife")
        @JavascriptInterface
        public void openBatterySettings() {
            open(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:" + getPackageName())));
        }
    }
}
