package de.devilapi.html2apk.template;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioManager;
import android.media.MediaRecorder;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.Base64;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.webkit.WebViewAssetLoader;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.FutureTask;

public class MainActivity extends Activity {
    private static final int REQUEST_FILES = 1;
    private static final int REQUEST_PERMISSIONS = 2;
    private static final int REQUEST_WEB_PERMISSIONS = 3;
    private static final int REQUEST_CAMERA = 4;
    private static final int MENU_RELOAD = 1;
    private static final int LEGACY_IMMERSIVE_FLAGS = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            | View.SYSTEM_UI_FLAG_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;

    private WebView webView;
    private WebViewAssetLoader assetLoader;
    private FrameLayout root;
    private ProgressBar progressBar;
    private View errorView;
    private Downloads downloads;

    private int color;
    private int barTextColor;
    private String darkMode;
    private boolean dark;
    private boolean hideSystemBars;
    private boolean immersive;
    private boolean showReload;
    private boolean loadingColor;
    private boolean externalLinks;
    private int orientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;

    /** Host of the configured URL, and of wherever it finally redirected to. */
    private String startHost;
    private String loadedHost;
    private String failedUrl;

    private ValueCallback<Uri[]> filesCallback;
    private PermissionRequest pendingWebPermissionRequest;
    private Uri pendingPhotoUri;
    private MediaRecorder mediaRecorder;
    private String recordingPath;
    private View videoView;
    private WebChromeClient.CustomViewCallback videoCallback;

    private SensorManager sensorManager;
    private final Map<Integer, SensorEventListener> sensorListeners = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        JSONObject config;
        try {
            config = readConfig();
        } catch (Exception e) {
            throw new RuntimeException("Invalid assets/config.json", e);
        }

        // WebView follows the theme's isLightTheme, so the theme must be set
        // before anything is created. Darkening needs Android 13.
        darkMode = config.optString("darkMode", "off");
        dark = Build.VERSION.SDK_INT >= 33
                && ("always".equals(darkMode) || ("system".equals(darkMode) && systemIsDark()));
        if (dark) {
            setTheme(android.R.style.Theme_Material);
        }
        super.onCreate(savedInstanceState);

        String url = config.optString("url");
        // A local site is bundled under assets/site/ and served by
        // WebViewAssetLoader, so relative links and fetch() keep working.
        if ("local".equals(config.optString("mode", "url"))) {
            assetLoader = new WebViewAssetLoader.Builder()
                    .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                    .build();
            url = "https://" + WebViewAssetLoader.DEFAULT_DOMAIN + "/assets/site/"
                    + config.optString("entry", "index.html");
        }
        String title = config.optString("title");
        color = Color.parseColor(config.optString("color", "#2196F3"));
        barTextColor = Color.luminance(color) < 0.5f ? Color.WHITE : Color.BLACK;
        boolean fullscreen = config.optBoolean("fullscreen", false);
        showReload = config.optBoolean("reloadButton", false) && !fullscreen;
        hideSystemBars = config.optBoolean("hideSystemBars", false);
        loadingColor = config.optBoolean("loadingColor", false);
        externalLinks = config.optBoolean("externalLinks", false);
        startHost = Uri.parse(url).getHost();

        String wantedOrientation = config.optString("orientation", "auto");
        if ("portrait".equals(wantedOrientation)) {
            orientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
        } else if ("landscape".equals(wantedOrientation)) {
            orientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE;
        }
        setRequestedOrientation(orientation);

        if (config.optBoolean("keepScreenOn", false)) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }

        int darker = Color.rgb(
                (int) (Color.red(color) * 0.8f),
                (int) (Color.green(color) * 0.8f),
                (int) (Color.blue(color) * 0.8f));
        getWindow().setStatusBarColor(darker);

        if (fullscreen) {
            getActionBar().hide();
        } else {
            getActionBar().setBackgroundDrawable(new ColorDrawable(color));
            SpannableString spannable = new SpannableString(title);
            spannable.setSpan(new ForegroundColorSpan(barTextColor), 0, spannable.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            getActionBar().setTitle(spannable);
        }

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        webView = new WebView(this);
        configureWebView(config);

        root = new FrameLayout(this);
        root.addView(webView);
        if (config.optBoolean("progressBar", false)) {
            progressBar = buildProgressBar();
            root.addView(progressBar);
        }
        if (config.optBoolean("offlinePage", false)) {
            errorView = buildErrorView();
            root.addView(errorView);
        }
        if (loadingColor) {
            getWindow().setBackgroundDrawable(new ColorDrawable(color));
            webView.setBackgroundColor(color);
        }
        // Without decor insets (immersive mode) adjustResize stops working,
        // so make room for the keyboard here.
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int bottom = immersive && Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.ime()).bottom : 0;
            view.setPadding(0, 0, 0, bottom);
            return insets;
        });
        setContentView(root);
        setBarsHidden(hideSystemBars);

        if (savedInstanceState == null) {
            webView.loadUrl(url);
        } else {
            webView.restoreState(savedInstanceState);
        }
    }

    private void configureWebView(JSONObject config) {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        settings.setMediaPlaybackRequiresUserGesture(false);
        if (config.optBoolean("pinchZoom", false)) {
            settings.setSupportZoom(true);
            settings.setBuiltInZoomControls(true);
            settings.setDisplayZoomControls(false);
        }
        if (Build.VERSION.SDK_INT >= 33) {
            settings.setAlgorithmicDarkeningAllowed(dark);
        }
        if (config.optBoolean("desktopMode", false)) {
            settings.setUseWideViewPort(true);
            settings.setLoadWithOverviewMode(true);
            settings.setUserAgentString(settings.getUserAgentString()
                    .replaceAll("\\(Linux; Android[^)]*\\)", "(X11; Linux x86_64)")
                    .replace(" Mobile", "")
                    .replace("Version/4.0 ", ""));
        }
        String userAgent = config.optString("userAgent").trim();
        if (!userAgent.isEmpty()) {
            settings.setUserAgentString(userAgent);
        }

        webView.addJavascriptInterface(new NativeBridge(), "AndroidNative");
        webView.setWebViewClient(new Client(assetLoader));
        webView.setWebChromeClient(new ChromeClient());
        downloads = new Downloads(this, webView);
        downloads.attach();
    }

    private void evalJs(String script) {
        if (webView != null) {
            webView.post(() -> webView.evaluateJavascript(script, null));
        }
    }

    private class NativeBridge {
        @JavascriptInterface
        public void toast(String message) {
            runOnUiThread(() -> Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show());
        }

        @JavascriptInterface
        public void exitApp() {
            runOnUiThread(() -> finish());
        }

        @JavascriptInterface
        public boolean openUrl(String url) {
            return openExternally(Uri.parse(url));
        }

        @JavascriptInterface
        public void openAppSettings() {
            runOnUiThread(() -> {
                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                intent.setData(Uri.fromParts("package", getPackageName(), null));
                startActivity(intent);
            });
        }

        @JavascriptInterface
        public void shareText(String title, String text) {
            runOnUiThread(() -> {
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_TEXT, text);
                startActivity(Intent.createChooser(intent, title != null ? title : "分享"));
            });
        }

        @JavascriptInterface
        public String getDeviceInfo() {
            JSONObject obj = new JSONObject();
            try {
                obj.put("brand", Build.BRAND);
                obj.put("model", Build.MODEL);
                obj.put("manufacturer", Build.MANUFACTURER);
                obj.put("sdkInt", Build.VERSION.SDK_INT);
                obj.put("release", Build.VERSION.RELEASE);
                obj.put("packageName", getPackageName());
                try {
                    PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
                    obj.put("appVersion", pi.versionName);
                } catch (Exception ignored) {}

                Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
                if (battery != null) {
                    int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                    int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                    int status = battery.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                    obj.put("batteryLevel", scale > 0 ? (level * 100 / scale) : -1);
                    obj.put("isCharging", status == BatteryManager.BATTERY_STATUS_CHARGING
                            || status == BatteryManager.BATTERY_STATUS_FULL);
                }

                String netType = "none";
                ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
                if (cm != null) {
                    Network active = cm.getActiveNetwork();
                    NetworkCapabilities nc = active != null ? cm.getNetworkCapabilities(active) : null;
                    if (nc != null) {
                        if (nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                            netType = "wifi";
                        } else if (nc.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                            netType = "cellular";
                        } else {
                            netType = "other";
                        }
                    }
                }
                obj.put("networkType", netType);

                if ("wifi".equals(netType)) {
                    WifiManager wm = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
                    if (wm != null) {
                        WifiInfo info = wm.getConnectionInfo();
                        if (info != null) {
                            if (info.getSSID() != null) {
                                obj.put("wifiSsid", info.getSSID());
                            }
                            int ip = info.getIpAddress();
                            if (ip != 0) {
                                obj.put("wifiIp", String.format(Locale.US, "%d.%d.%d.%d",
                                        (ip & 0xff), (ip >> 8 & 0xff), (ip >> 16 & 0xff), (ip >> 24 & 0xff)));
                            }
                        }
                    }
                }
            } catch (Exception e) {
                try { obj.put("error", e.getMessage()); } catch (Exception ignored) {}
            }
            return obj.toString();
        }

        @JavascriptInterface
        public void copyText(String text) {
            runOnUiThread(() -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("text", text != null ? text : ""));
                }
            });
        }

        @JavascriptInterface
        public String readText() {
            FutureTask<String> task = new FutureTask<>(() -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null && cm.hasPrimaryClip()) {
                    ClipData clip = cm.getPrimaryClip();
                    if (clip != null && clip.getItemCount() > 0) {
                        CharSequence cs = clip.getItemAt(0).coerceToText(MainActivity.this);
                        return cs != null ? cs.toString() : "";
                    }
                }
                return "";
            });
            runOnUiThread(task);
            try {
                return task.get();
            } catch (Exception e) {
                return "";
            }
        }

        @JavascriptInterface
        public void vibrate(long milliseconds) {
            runOnUiThread(() -> {
                Vibrator v = null;
                if (Build.VERSION.SDK_INT >= 31) {
                    VibratorManager vm = (VibratorManager) getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
                    if (vm != null) v = vm.getDefaultVibrator();
                } else {
                    v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
                }
                if (v == null || !v.hasVibrator()) return;
                long ms = Math.max(1, milliseconds);
                if (Build.VERSION.SDK_INT >= 33) {
                    VibrationAttributes attrs = new VibrationAttributes.Builder()
                            .setUsage(VibrationAttributes.USAGE_ALARM)
                            .build();
                    v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE), attrs);
                } else if (Build.VERSION.SDK_INT >= 26) {
                    v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    v.vibrate(ms);
                }
            });
        }

        private int streamType(String type) {
            if ("ring".equals(type)) return AudioManager.STREAM_RING;
            if ("alarm".equals(type)) return AudioManager.STREAM_ALARM;
            if ("notification".equals(type)) return AudioManager.STREAM_NOTIFICATION;
            return AudioManager.STREAM_MUSIC;
        }

        @JavascriptInterface
        public String getVolume(String type) {
            JSONObject obj = new JSONObject();
            try {
                AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
                int stream = streamType(type);
                obj.put("current", am.getStreamVolume(stream));
                obj.put("max", am.getStreamMaxVolume(stream));
            } catch (Exception ignored) {}
            return obj.toString();
        }

        @JavascriptInterface
        public void setVolume(String type, int value) {
            AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
            int stream = streamType(type);
            int max = am.getStreamMaxVolume(stream);
            int clamped = Math.max(0, Math.min(max, value));
            am.setStreamVolume(stream, clamped, 0);
        }

        @JavascriptInterface
        public void setKeepScreenOn(boolean on) {
            runOnUiThread(() -> {
                if (on) {
                    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                } else {
                    getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
            });
        }

        @JavascriptInterface
        public float getBrightness() {
            FutureTask<Float> task = new FutureTask<>(() -> getWindow().getAttributes().screenBrightness);
            runOnUiThread(task);
            try {
                return task.get();
            } catch (Exception e) {
                return -1f;
            }
        }

        @JavascriptInterface
        public void setBrightness(float level) {
            runOnUiThread(() -> {
                WindowManager.LayoutParams lp = getWindow().getAttributes();
                lp.screenBrightness = level < 0 ? -1f : Math.max(0.01f, Math.min(1f, level));
                getWindow().setAttributes(lp);
            });
        }

        @JavascriptInterface
        public boolean hasPermission(String permission) {
            return checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED;
        }

        @JavascriptInterface
        public void requestPermission(String permission) {
            runOnUiThread(() -> MainActivity.this.requestPermissions(new String[]{permission}, REQUEST_PERMISSIONS));
        }

        @JavascriptInterface
        public void requestPermissions(String permissionsJson) {
            try {
                JSONArray arr = new JSONArray(permissionsJson);
                String[] perms = new String[arr.length()];
                for (int i = 0; i < arr.length(); i++) {
                    perms[i] = arr.getString(i);
                }
                runOnUiThread(() -> MainActivity.this.requestPermissions(perms, REQUEST_PERMISSIONS));
            } catch (Exception ignored) {}
        }

        @JavascriptInterface
        public boolean hasAllFilesPermission() {
            if (Build.VERSION.SDK_INT >= 30) {
                return Environment.isExternalStorageManager();
            }
            return hasPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }

        @JavascriptInterface
        public void requestAllFilesPermission() {
            runOnUiThread(() -> {
                if (Build.VERSION.SDK_INT >= 30) {
                    try {
                        Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                        intent.setData(Uri.parse("package:" + getPackageName()));
                        startActivity(intent);
                    } catch (Exception e) {
                        startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
                    }
                } else {
                    MainActivity.this.requestPermissions(new String[]{
                            Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE
                    }, REQUEST_PERMISSIONS);
                }
            });
        }

        @JavascriptInterface
        public String getStorageInfo() {
            JSONObject obj = new JSONObject();
            try {
                obj.put("externalRoot", Environment.getExternalStorageDirectory().getAbsolutePath());
                obj.put("downloadsDir", Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOWNLOADS).getAbsolutePath());
                obj.put("appFilesDir", getFilesDir().getAbsolutePath());
                obj.put("appCacheDir", getCacheDir().getAbsolutePath());
            } catch (Exception ignored) {}
            return obj.toString();
        }

        @JavascriptInterface
        public String listFiles(String path) {
            JSONObject res = new JSONObject();
            try {
                File dir = new File(path);
                if (!dir.exists() || !dir.isDirectory()) {
                    res.put("ok", false);
                    res.put("error", "目录不存在或无权限访问");
                    return res.toString();
                }
                File[] list = dir.listFiles();
                JSONArray arr = new JSONArray();
                if (list != null) {
                    for (File f : list) {
                        JSONObject item = new JSONObject();
                        item.put("name", f.getName());
                        item.put("path", f.getAbsolutePath());
                        item.put("isDir", f.isDirectory());
                        item.put("size", f.length());
                        item.put("lastModified", f.lastModified());
                        arr.put(item);
                    }
                }
                res.put("ok", true);
                res.put("files", arr);
            } catch (Exception e) {
                try {
                    res.put("ok", false);
                    res.put("error", e.getMessage());
                } catch (Exception ignored) {}
            }
            return res.toString();
        }

        @JavascriptInterface
        public boolean exists(String path) {
            return new File(path).exists();
        }

        @JavascriptInterface
        public String mkdir(String path) {
            JSONObject res = new JSONObject();
            try {
                File dir = new File(path);
                boolean ok = dir.exists() ? dir.isDirectory() : dir.mkdirs();
                res.put("ok", ok);
            } catch (Exception e) {
                try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
            }
            return res.toString();
        }

        @JavascriptInterface
        public String readFile(String path) {
            JSONObject res = new JSONObject();
            try (FileInputStream fis = new FileInputStream(new File(path))) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                while ((n = fis.read(buf)) > 0) {
                    out.write(buf, 0, n);
                }
                res.put("ok", true);
                res.put("content", new String(out.toByteArray(), StandardCharsets.UTF_8));
            } catch (Exception e) {
                try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
            }
            return res.toString();
        }

        @JavascriptInterface
        public String readFileBase64(String path) {
            JSONObject res = new JSONObject();
            try (FileInputStream fis = new FileInputStream(new File(path))) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                while ((n = fis.read(buf)) > 0) {
                    out.write(buf, 0, n);
                }
                res.put("ok", true);
                res.put("base64", Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP));
            } catch (Exception e) {
                try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
            }
            return res.toString();
        }

        @JavascriptInterface
        public String writeFile(String path, String content, boolean append) {
            JSONObject res = new JSONObject();
            try {
                File f = new File(path);
                File parent = f.getParentFile();
                if (parent != null && !parent.exists()) {
                    parent.mkdirs();
                }
                try (FileOutputStream fos = new FileOutputStream(f, append)) {
                    fos.write((content != null ? content : "").getBytes(StandardCharsets.UTF_8));
                }
                res.put("ok", true);
            } catch (Exception e) {
                try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
            }
            return res.toString();
        }

        @JavascriptInterface
        public String writeFileBase64(String path, String base64) {
            JSONObject res = new JSONObject();
            try {
                File f = new File(path);
                File parent = f.getParentFile();
                if (parent != null && !parent.exists()) {
                    parent.mkdirs();
                }
                byte[] data = Base64.decode(base64, Base64.DEFAULT);
                try (FileOutputStream fos = new FileOutputStream(f, false)) {
                    fos.write(data);
                }
                res.put("ok", true);
            } catch (Exception e) {
                try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
            }
            return res.toString();
        }

        private boolean deleteRecursive(File file) {
            if (file.isDirectory()) {
                File[] children = file.listFiles();
                if (children != null) {
                    for (File child : children) {
                        deleteRecursive(child);
                    }
                }
            }
            return file.delete();
        }

        @JavascriptInterface
        public String deleteFile(String path) {
            JSONObject res = new JSONObject();
            try {
                res.put("ok", deleteRecursive(new File(path)));
            } catch (Exception e) {
                try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
            }
            return res.toString();
        }

        @JavascriptInterface
        public String renameFile(String oldPath, String newPath) {
            JSONObject res = new JSONObject();
            try {
                res.put("ok", new File(oldPath).renameTo(new File(newPath)));
            } catch (Exception e) {
                try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
            }
            return res.toString();
        }

        @JavascriptInterface
        public boolean startSensor(int sensorType, int delay) {
            if (sensorManager == null) return false;
            Sensor sensor = sensorManager.getDefaultSensor(sensorType);
            if (sensor == null) return false;
            stopSensor(sensorType);
            SensorEventListener listener = new SensorEventListener() {
                @Override
                public void onSensorChanged(SensorEvent event) {
                    JSONArray arr = new JSONArray();
                    try {
                        for (float v : event.values) {
                            arr.put(v);
                        }
                    } catch (Exception ignored) {}
                    evalJs("window.__onAndroidSensor && window.__onAndroidSensor("
                            + sensorType + "," + arr.toString() + ")");
                }

                @Override
                public void onAccuracyChanged(Sensor s, int accuracy) {}
            };
            sensorListeners.put(sensorType, listener);
            int rate = delay >= 0 ? delay : SensorManager.SENSOR_DELAY_NORMAL;
            return sensorManager.registerListener(listener, sensor, rate);
        }

        @JavascriptInterface
        public void stopSensor(int sensorType) {
            if (sensorManager == null) return;
            SensorEventListener listener = sensorListeners.remove(sensorType);
            if (listener != null) {
                sensorManager.unregisterListener(listener);
            }
        }

        @JavascriptInterface
        public void stopAllSensors() {
            if (sensorManager == null) return;
            for (SensorEventListener listener : sensorListeners.values()) {
                sensorManager.unregisterListener(listener);
            }
            sensorListeners.clear();
        }

        @JavascriptInterface
        public void takePhoto() {
            runOnUiThread(() -> {
                if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                    MainActivity.this.requestPermissions(new String[]{Manifest.permission.CAMERA}, REQUEST_PERMISSIONS);
                    evalJs("window.__onAndroidPhoto && window.__onAndroidPhoto({ok:false,error:'请先授予相机权限后再试'})");
                    return;
                }
                try {
                    pendingPhotoUri = null;
                    try {
                        ContentValues values = new ContentValues();
                        values.put(MediaStore.Images.Media.DISPLAY_NAME, "photo_" + System.currentTimeMillis() + ".jpg");
                        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                        pendingPhotoUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                    } catch (Exception ignored) {}
                    Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    if (pendingPhotoUri != null) {
                        intent.putExtra(MediaStore.EXTRA_OUTPUT, pendingPhotoUri);
                    }
                    startActivityForResult(intent, REQUEST_CAMERA);
                } catch (Exception e) {
                    evalJs("window.__onAndroidPhoto && window.__onAndroidPhoto({ok:false,error:'无法启动相机'})");
                }
            });
        }

        @JavascriptInterface
        public String startAudioRecord(String savePath) {
            JSONObject res = new JSONObject();
            try {
                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                    runOnUiThread(() -> MainActivity.this.requestPermissions(
                            new String[]{Manifest.permission.RECORD_AUDIO}, REQUEST_PERMISSIONS));
                    res.put("ok", false);
                    res.put("error", "请先授予录音权限后再试");
                    return res.toString();
                }
                if (mediaRecorder != null) {
                    try { mediaRecorder.stop(); } catch (Exception ignored) {}
                    mediaRecorder.release();
                    mediaRecorder = null;
                }
                recordingPath = (savePath != null && !savePath.trim().isEmpty())
                        ? savePath.trim()
                        : new File(getCacheDir(), "record_" + System.currentTimeMillis() + ".m4a").getAbsolutePath();
                File parent = new File(recordingPath).getParentFile();
                if (parent != null && !parent.exists()) parent.mkdirs();

                mediaRecorder = new MediaRecorder();
                mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
                mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
                mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
                mediaRecorder.setAudioEncodingBitRate(96000);
                mediaRecorder.setAudioSamplingRate(44100);
                mediaRecorder.setOutputFile(recordingPath);
                mediaRecorder.prepare();
                mediaRecorder.start();

                res.put("ok", true);
                res.put("path", recordingPath);
            } catch (Exception e) {
                if (mediaRecorder != null) {
                    mediaRecorder.release();
                    mediaRecorder = null;
                }
                try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
            }
            return res.toString();
        }

        @JavascriptInterface
        public String stopAudioRecord() {
            JSONObject res = new JSONObject();
            try {
                if (mediaRecorder == null) {
                    res.put("ok", false);
                    res.put("error", "当前没有正在进行的录音");
                    return res.toString();
                }
                mediaRecorder.stop();
                mediaRecorder.release();
                mediaRecorder = null;
                File f = new File(recordingPath);
                res.put("ok", true);
                res.put("path", recordingPath);
                res.put("size", f.exists() ? f.length() : 0);
            } catch (Exception e) {
                if (mediaRecorder != null) {
                    mediaRecorder.release();
                    mediaRecorder = null;
                }
                try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
            }
            return res.toString();
        }
    }

    private boolean systemIsDark() {
        return (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private ProgressBar buildProgressBar() {
        ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        bar.setProgressTintList(ColorStateList.valueOf(color));
        bar.setVisibility(View.GONE);
        bar.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(4), Gravity.TOP));
        return bar;
    }

    private View buildErrorView() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(dp(32), dp(32), dp(32), dp(32));
        layout.setClickable(true);
        layout.setVisibility(View.GONE);
        TypedArray attrs = obtainStyledAttributes(new int[] {android.R.attr.colorBackground});
        layout.setBackgroundColor(attrs.getColor(0, Color.WHITE));
        attrs.recycle();

        TextView title = new TextView(this);
        title.setText("Can't reach this page");
        title.setTextSize(20);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView hint = new TextView(this);
        hint.setText("Check your connection and try again.");
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, dp(8), 0, dp(24));
        layout.addView(hint);

        Button retry = new Button(this);
        retry.setText("Retry");
        retry.setTextColor(barTextColor);
        retry.setBackgroundTintList(ColorStateList.valueOf(color));
        retry.setOnClickListener(view -> {
            String target = failedUrl;
            if (target != null) {
                webView.loadUrl(target);
            }
        });
        layout.addView(retry, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return layout;
    }

    private void setBarsHidden(boolean on) {
        immersive = on;
        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(!on);
            WindowInsetsController controller = window.getInsetsController();
            if (controller == null) {
                return;
            }
            if (on) {
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                controller.hide(WindowInsets.Type.systemBars());
            } else {
                controller.show(WindowInsets.Type.systemBars());
            }
        } else {
            window.getDecorView().setSystemUiVisibility(on ? LEGACY_IMMERSIVE_FLAGS : 0);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        // Before Android 11 the flags are cleared when a dialog or the
        // keyboard takes the focus.
        if (hasFocus && immersive && Build.VERSION.SDK_INT < 30) {
            getWindow().getDecorView().setSystemUiVisibility(LEGACY_IMMERSIVE_FLAGS);
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (Build.VERSION.SDK_INT >= 33 && "system".equals(darkMode) && systemIsDark() != dark) {
            recreate();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (!showReload) {
            return false;
        }
        MenuItem item = menu.add(Menu.NONE, MENU_RELOAD, Menu.NONE, "Reload");
        Drawable icon = getDrawable(R.drawable.ic_reload).mutate();
        icon.setTint(barTextColor);
        item.setIcon(icon);
        item.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == MENU_RELOAD) {
            if (failedUrl != null) {
                webView.loadUrl(failedUrl);
            } else {
                webView.reload();
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** Whether [host] belongs to [site], ignoring a leading www. */
    private static boolean sameSite(String host, String site) {
        if (host == null || site == null) {
            return false;
        }
        String a = host.startsWith("www.") ? host.substring(4) : host;
        String b = site.startsWith("www.") ? site.substring(4) : site;
        return a.equals(b) || a.endsWith("." + b) || b.endsWith("." + a);
    }

    private boolean openExternally(Uri uri) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
            return true;
        } catch (ActivityNotFoundException e) {
            return false;
        }
    }

    private class Client extends WebViewClient {
        private final WebViewAssetLoader loader;

        Client(WebViewAssetLoader loader) {
            this.loader = loader;
        }

        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            if (loader != null) {
                WebResourceResponse response = loader.shouldInterceptRequest(request.getUrl());
                if (response != null) {
                    return response;
                }
            }
            return super.shouldInterceptRequest(view, request);
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            Uri uri = request.getUrl();
            String scheme = uri.getScheme();
            if (!"http".equals(scheme) && !"https".equals(scheme)) {
                openExternally(uri);
                return true;
            }
            // Until the first page is up, redirects of the start URL stay in
            // the app, and that page's host counts as the app's own.
            if (externalLinks && loadedHost != null && request.isForMainFrame()
                    && !sameSite(uri.getHost(), startHost)
                    && !sameSite(uri.getHost(), loadedHost)) {
                return openExternally(uri);
            }
            return false;
        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            failedUrl = null;
        }

        @Override
        public void onReceivedError(WebView view, WebResourceRequest request,
                WebResourceError error) {
            if (errorView != null && request.isForMainFrame()) {
                failedUrl = request.getUrl().toString();
                errorView.setVisibility(View.VISIBLE);
            }
        }

        @Override
        public void onPageCommitVisible(WebView view, String url) {
            if (failedUrl != null) {
                return;
            }
            if (loadedHost == null) {
                loadedHost = Uri.parse(url).getHost();
            }
            if (loadingColor) {
                // Pages without a background of their own must not turn the
                // app color.
                webView.setBackgroundColor(dark ? Color.BLACK : Color.WHITE);
            }
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            downloads.trackNames();
            if (errorView != null && failedUrl == null) {
                errorView.setVisibility(View.GONE);
            }
        }
    }

    private class ChromeClient extends WebChromeClient {
        @Override
        public void onProgressChanged(WebView view, int newProgress) {
            if (progressBar != null) {
                progressBar.setProgress(newProgress);
                progressBar.setVisibility(newProgress < 100 ? View.VISIBLE : View.GONE);
            }
        }

        @Override
        public void onPermissionRequest(PermissionRequest request) {
            runOnUiThread(() -> {
                List<String> needed = new ArrayList<>();
                for (String res : request.getResources()) {
                    if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(res)
                            && checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                        needed.add(Manifest.permission.CAMERA);
                    }
                    if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(res)
                            && checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                        needed.add(Manifest.permission.RECORD_AUDIO);
                    }
                }
                if (needed.isEmpty()) {
                    request.grant(request.getResources());
                } else {
                    pendingWebPermissionRequest = request;
                    requestPermissions(needed.toArray(new String[0]), REQUEST_WEB_PERMISSIONS);
                }
            });
        }

        @Override
        public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                FileChooserParams params) {
            if (filesCallback != null) {
                filesCallback.onReceiveValue(null);
            }
            filesCallback = callback;
            Intent intent = params.createIntent();
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,
                    params.getMode() == FileChooserParams.MODE_OPEN_MULTIPLE);
            try {
                startActivityForResult(intent, REQUEST_FILES);
                return true;
            } catch (ActivityNotFoundException e) {
                filesCallback = null;
                return false;
            }
        }

        @Override
        public void onShowCustomView(View view, CustomViewCallback callback) {
            if (videoView != null) {
                callback.onCustomViewHidden();
                return;
            }
            videoView = view;
            videoCallback = callback;
            ((ViewGroup) getWindow().getDecorView()).addView(view, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            setBarsHidden(true);
            // A locked app must still be able to play landscape video.
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_FULL_USER);
        }

        @Override
        public void onHideCustomView() {
            if (videoView == null) {
                return;
            }
            ((ViewGroup) getWindow().getDecorView()).removeView(videoView);
            videoView = null;
            setBarsHidden(hideSystemBars);
            setRequestedOrientation(orientation);
            videoCallback.onCustomViewHidden();
            videoCallback = null;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_WEB_PERMISSIONS && pendingWebPermissionRequest != null) {
            boolean allGranted = grantResults.length > 0;
            for (int r : grantResults) {
                if (r != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (allGranted) {
                pendingWebPermissionRequest.grant(pendingWebPermissionRequest.getResources());
            } else {
                pendingWebPermissionRequest.deny();
            }
            pendingWebPermissionRequest = null;
            return;
        }
        if (requestCode == REQUEST_PERMISSIONS) {
            JSONObject obj = new JSONObject();
            try {
                for (int i = 0; i < permissions.length && i < grantResults.length; i++) {
                    obj.put(permissions[i], grantResults[i] == PackageManager.PERMISSION_GRANTED);
                }
            } catch (Exception ignored) {}
            evalJs("window.__onAndroidPermissionResult && window.__onAndroidPermissionResult("
                    + obj.toString() + ")");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQUEST_CAMERA) {
            handleCameraResult(resultCode, data);
            return;
        }
        if (requestCode != REQUEST_FILES || filesCallback == null) {
            super.onActivityResult(requestCode, resultCode, data);
            return;
        }
        filesCallback.onReceiveValue(pickedFiles(resultCode, data));
        filesCallback = null;
    }

    private void handleCameraResult(int resultCode, Intent data) {
        JSONObject res = new JSONObject();
        try {
            if (resultCode != RESULT_OK) {
                if (pendingPhotoUri != null) {
                    getContentResolver().delete(pendingPhotoUri, null, null);
                    pendingPhotoUri = null;
                }
                res.put("ok", false);
                res.put("error", "已取消拍照");
                evalJs("window.__onAndroidPhoto && window.__onAndroidPhoto(" + res.toString() + ")");
                return;
            }
            Bitmap bmp = null;
            if (pendingPhotoUri != null) {
                try (InputStream is = getContentResolver().openInputStream(pendingPhotoUri)) {
                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    opts.inSampleSize = 2;
                    bmp = BitmapFactory.decodeStream(is, null, opts);
                }
                getContentResolver().delete(pendingPhotoUri, null, null);
                pendingPhotoUri = null;
            } else if (data != null && data.getExtras() != null) {
                bmp = (Bitmap) data.getExtras().get("data");
            }
            if (bmp == null) {
                res.put("ok", false);
                res.put("error", "读取照片失败");
            } else {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bmp.compress(Bitmap.CompressFormat.JPEG, 85, baos);
                byte[] jpeg = baos.toByteArray();
                File outFile = new File(getCacheDir(), "photo_" + System.currentTimeMillis() + ".jpg");
                try (FileOutputStream fos = new FileOutputStream(outFile)) {
                    fos.write(jpeg);
                }
                res.put("ok", true);
                res.put("path", outFile.getAbsolutePath());
                res.put("dataUrl", "data:image/jpeg;base64," + Base64.encodeToString(jpeg, Base64.NO_WRAP));
            }
        } catch (Exception e) {
            try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
        }
        evalJs("window.__onAndroidPhoto && window.__onAndroidPhoto(" + res.toString() + ")");
    }

    private static Uri[] pickedFiles(int resultCode, Intent data) {
        if (resultCode != RESULT_OK || data == null) {
            return null;
        }
        List<Uri> uris = new ArrayList<>();
        ClipData clip = data.getClipData();
        if (clip != null) {
            for (int i = 0; i < clip.getItemCount(); i++) {
                uris.add(clip.getItemAt(i).getUri());
            }
        } else if (data.getData() != null) {
            uris.add(data.getData());
        }
        return uris.isEmpty() ? null : uris.toArray(new Uri[0]);
    }

    private JSONObject readConfig() throws Exception {
        try (InputStream in = getAssets().open("config.json")) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[1024];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            return new JSONObject(out.toString("UTF-8"));
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        webView.saveState(outState);
    }

    @Override
    protected void onDestroy() {
        if (sensorManager != null) {
            for (SensorEventListener listener : sensorListeners.values()) {
                sensorManager.unregisterListener(listener);
            }
            sensorListeners.clear();
        }
        if (mediaRecorder != null) {
            try { mediaRecorder.stop(); } catch (Exception ignored) {}
            mediaRecorder.release();
            mediaRecorder = null;
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (videoView != null) {
            webView.getWebChromeClient().onHideCustomView();
        } else if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
