package de.devilapi.html2apk.template;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.bluetooth.BluetoothSocket;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanResult;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.hardware.biometrics.BiometricPrompt;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.MediaRecorder;
import android.media.MediaScannerConnection;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.nfc.NdefMessage;
import android.nfc.NdefRecord;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.nfc.tech.Ndef;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.os.StrictMode;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.provider.MediaStore;
import android.provider.Settings;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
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

import androidx.media3.common.MediaItem;
import androidx.media3.common.MimeTypes;
import androidx.media3.effect.Presentation;
import androidx.media3.transformer.Composition;
import androidx.media3.transformer.EditedMediaItem;
import androidx.media3.transformer.Effects;
import androidx.media3.transformer.ExportException;
import androidx.media3.transformer.ExportResult;
import androidx.media3.transformer.ProgressHolder;
import androidx.media3.transformer.Transformer;
import androidx.webkit.WebViewAssetLoader;
import androidx.work.Data;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.emc.ecs.nfsclient.nfs.io.Nfs3File;
import com.emc.ecs.nfsclient.nfs.io.NfsFileInputStream;
import com.emc.ecs.nfsclient.nfs.io.NfsFileOutputStream;
import com.emc.ecs.nfsclient.nfs.nfs3.Nfs3;
import com.emc.ecs.nfsclient.rpc.CredentialUnix;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.hierynomus.msdtyp.AccessMask;
import com.hierynomus.msfscc.FileAttributes;
import com.hierynomus.msfscc.fileinformation.FileIdBothDirectoryInformation;
import com.hierynomus.mssmb2.SMB2CreateDisposition;
import com.hierynomus.mssmb2.SMB2ShareAccess;
import com.hierynomus.protocol.commons.EnumWithValue;
import com.hierynomus.smbj.SMBClient;
import com.hierynomus.smbj.auth.AuthenticationContext;
import com.hierynomus.smbj.connection.Connection;
import com.hierynomus.smbj.share.DiskShare;
import com.jcraft.jsch.ChannelExec;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;

import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.commons.net.ftp.FTPReply;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.UUID;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class MainActivity extends Activity {
    public static volatile MainActivity activeInstance;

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

    // Network, Protocol & Storage Engines
    private final ExecutorService netExecutor = Executors.newCachedThreadPool();
    private final ExecutorService ftpExecutor = Executors.newSingleThreadExecutor();
    private final ExecutorService sftpExecutor = Executors.newSingleThreadExecutor();
    private final ExecutorService smbExecutor = Executors.newSingleThreadExecutor();
    private final ExecutorService nfsExecutor = Executors.newSingleThreadExecutor();
    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .followRedirects(true)
            .build();

    private FTPClient ftpClient;
    private com.jcraft.jsch.Session sshSession;
    private ChannelSftp sftpChannel;
    private SMBClient smbClient;
    private Connection smbConn;
    private com.hierynomus.smbj.session.Session smbSession;
    private DiskShare smbShare;
    private Nfs3 nfsClient;

    private LocalWebDavServer webDavServer;
    private LocalFtpServer ftpServer;

    private final ConcurrentHashMap<String, Socket> tcpSockets = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, DatagramSocket> udpSockets = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, SQLiteDatabase> sqliteDbs = new ConcurrentHashMap<>();

    // Hardware: Bluetooth, NFC, USB, MediaSession, Video, TTS/STT
    private BluetoothAdapter btAdapter;
    private BluetoothLeScanner bleScanner;
    private ScanCallback bleScanCallback;
    private BluetoothGatt activeGatt;
    private BluetoothSocket btClassicSocket;
    private NfcAdapter nfcAdapter;
    private String pendingNfcWriteText;
    private UsbManager usbManager;
    private UsbDeviceConnection usbConn;
    private UsbEndpoint usbInEp;
    private UsbEndpoint usbOutEp;
    private volatile boolean usbReading;
    private MediaSession mediaSession;

    private Transformer activeTransformer;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Runnable videoProgressTask;

    private TextToSpeech tts;
    private boolean ttsReady = false;
    private SpeechRecognizer speechRecognizer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder().build());
        activeInstance = this;

        JSONObject config;
        try {
            config = readConfig();
        } catch (Exception e) {
            throw new RuntimeException("Invalid assets/config.json", e);
        }

        darkMode = config.optString("darkMode", "off");
        dark = Build.VERSION.SDK_INT >= 33
                && ("always".equals(darkMode) || ("system".equals(darkMode) && systemIsDark()));
        if (dark) {
            setTheme(android.R.style.Theme_Material);
        }
        super.onCreate(savedInstanceState);

        String url = config.optString("url");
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
        BluetoothManager bm = (BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE);
        if (bm != null) btAdapter = bm.getAdapter();
        nfcAdapter = NfcAdapter.getDefaultAdapter(this);
        usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);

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

    private void postNetResult(String taskId, JSONObject res) {
        evalJs("window.__onAndroidNetResult && window.__onAndroidNetResult("
                + JSONObject.quote(taskId != null ? taskId : "") + "," + res.toString() + ")");
    }

    public void notifyAlarmTriggered(String taskId) {
        evalJs("window.__onAndroidAlarm && window.__onAndroidAlarm(" + JSONObject.quote(taskId != null ? taskId : "") + ")");
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) sb.append(String.format(Locale.US, "%02x", b & 0xff));
        return sb.toString();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (nfcAdapter != null && nfcAdapter.isEnabled()) {
            try {
                Intent intent = new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                int flags = Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0;
                PendingIntent pi = PendingIntent.getActivity(this, 0, intent, flags);
                nfcAdapter.enableForegroundDispatch(this, pi, null, null);
            } catch (Exception ignored) {}
        }
    }

    @Override
    protected void onPause() {
        if (nfcAdapter != null) {
            try { nfcAdapter.disableForegroundDispatch(this); } catch (Exception ignored) {}
        }
        super.onPause();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent == null) return;
        String alarmTask = intent.getStringExtra("alarmTaskId");
        if (alarmTask != null) notifyAlarmTriggered(alarmTask);

        Tag tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
        if (tag != null) handleNfcTag(intent, tag);
    }

    private void handleNfcTag(Intent intent, Tag tag) {
        JSONObject res = new JSONObject();
        try {
            res.put("id", bytesToHex(tag.getId()));
            JSONArray techs = new JSONArray();
            for (String t : tag.getTechList()) techs.put(t);
            res.put("techs", techs);

            if (pendingNfcWriteText != null) {
                Ndef ndef = Ndef.get(tag);
                if (ndef != null) {
                    ndef.connect();
                    NdefRecord rec = NdefRecord.createTextRecord("en", pendingNfcWriteText);
                    ndef.writeNdefMessage(new NdefMessage(new NdefRecord[]{rec}));
                    ndef.close();
                    res.put("written", true);
                } else {
                    res.put("written", false);
                }
                pendingNfcWriteText = null;
            }

            Parcelable[] rawMsgs = intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES);
            JSONArray recordsArr = new JSONArray();
            if (rawMsgs != null) {
                for (Parcelable p : rawMsgs) {
                    NdefMessage msg = (NdefMessage) p;
                    for (NdefRecord r : msg.getRecords()) {
                        recordsArr.put(new String(r.getPayload(), StandardCharsets.UTF_8));
                    }
                }
            }
            res.put("records", recordsArr);
        } catch (Exception e) {
            try { res.put("error", e.getMessage()); } catch (Exception ignored) {}
        }
        evalJs("window.__onAndroidNfc && window.__onAndroidNfc(" + res + ")");
    }

    private class NativeBridge {

        // ==================== 基础系统、设备、交互 ====================

        @JavascriptInterface
        public void toast(String message) {
            runOnUiThread(() -> Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show());
        }

        @JavascriptInterface
        public void exitApp() { runOnUiThread(() -> finish()); }

        @JavascriptInterface
        public boolean openUrl(String url) { return openExternally(Uri.parse(url)); }

        @JavascriptInterface
        public boolean openLocalFile(String path, String mimeType) {
            try {
                File f = new File(path);
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(Uri.fromFile(f), (mimeType == null || mimeType.isEmpty()) ? "*/*" : mimeType);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                return true;
            } catch (Exception e) { return false; }
        }

        @JavascriptInterface
        public void scanMedia(String path) {
            MediaScannerConnection.scanFile(MainActivity.this, new String[]{path}, null, null);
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
                        if (nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) netType = "wifi";
                        else if (nc.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) netType = "cellular";
                        else netType = "other";
                    }
                }
                obj.put("networkType", netType);

                if ("wifi".equals(netType)) {
                    WifiManager wm = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
                    if (wm != null) {
                        WifiInfo info = wm.getConnectionInfo();
                        if (info != null) {
                            if (info.getSSID() != null) obj.put("wifiSsid", info.getSSID());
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

        // ==================== 后台防杀保活、通知、定时任务、WorkManager ====================

        @JavascriptInterface
        public void startKeepAlive(String title, String text) {
            runOnUiThread(() -> {
                if (Build.VERSION.SDK_INT >= 33
                        && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    MainActivity.this.requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_PERMISSIONS);
                }
                Intent intent = new Intent(MainActivity.this, KeepAliveService.class);
                if (title != null) intent.putExtra("title", title);
                if (text != null) intent.putExtra("text", text);
                if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent);
                else startService(intent);
            });
        }

        @JavascriptInterface
        public void stopKeepAlive() {
            runOnUiThread(() -> stopService(new Intent(MainActivity.this, KeepAliveService.class)));
        }

        @JavascriptInterface
        public boolean isKeepAliveRunning() { return KeepAliveService.running; }

        @JavascriptInterface
        public void showNotification(int id, String title, String text) {
            runOnUiThread(() -> {
                NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                if (nm == null) return;
                String chId = "html2apk_msg";
                if (Build.VERSION.SDK_INT >= 26) {
                    nm.createNotificationChannel(new NotificationChannel(chId, "应用通知", NotificationManager.IMPORTANCE_DEFAULT));
                }
                Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                        ? new Notification.Builder(MainActivity.this, chId)
                        : new Notification.Builder(MainActivity.this);
                nm.notify(id, builder.setContentTitle(title).setContentText(text)
                        .setSmallIcon(android.R.drawable.ic_dialog_info).setAutoCancel(true).build());
            });
        }

        @JavascriptInterface
        public boolean scheduleAlarm(String taskId, long triggerAtMs, String title, String text) {
            try {
                AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
                if (am == null) return false;
                Intent intent = new Intent(MainActivity.this, AlarmReceiver.class);
                intent.putExtra("taskId", taskId);
                intent.putExtra("title", title);
                intent.putExtra("text", text);
                PendingIntent pi = PendingIntent.getBroadcast(MainActivity.this, taskId.hashCode(),
                        intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi);
                } else {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi);
                }
                return true;
            } catch (Exception e) { return false; }
        }

        @JavascriptInterface
        public void cancelAlarm(String taskId) {
            AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            Intent intent = new Intent(MainActivity.this, AlarmReceiver.class);
            PendingIntent pi = PendingIntent.getBroadcast(MainActivity.this, taskId.hashCode(),
                    intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            am.cancel(pi);
        }

        @JavascriptInterface
        public void scheduleSilentWork(String workName, long delayMinutes, long repeatMinutes, String jsOrUrl, boolean isUrl) {
            SharedPreferences sp = getSharedPreferences("html2apk_work", Context.MODE_PRIVATE);
            sp.edit().putString(workName + "_content", jsOrUrl).putBoolean(workName + "_isUrl", isUrl).apply();

            Data input = new Data.Builder().putString("workName", workName).build();
            WorkManager wm = WorkManager.getInstance(MainActivity.this);
            if (repeatMinutes >= 15) {
                PeriodicWorkRequest req = new PeriodicWorkRequest.Builder(SilentWorker.class, repeatMinutes, TimeUnit.MINUTES)
                        .setInputData(input)
                        .build();
                wm.enqueueUniquePeriodicWork(workName, ExistingPeriodicWorkPolicy.UPDATE, req);
            } else {
                OneTimeWorkRequest req = new OneTimeWorkRequest.Builder(SilentWorker.class)
                        .setInitialDelay(Math.max(0, delayMinutes), TimeUnit.MINUTES)
                        .setInputData(input)
                        .build();
                wm.enqueueUniqueWork(workName, ExistingWorkPolicy.REPLACE, req);
            }
        }

        @JavascriptInterface
        public void cancelSilentWork(String workName) {
            WorkManager.getInstance(MainActivity.this).cancelUniqueWork(workName);
        }

        @JavascriptInterface
        public String getSilentWorkResult(String key) {
            SharedPreferences sp = getSharedPreferences("html2apk_work", Context.MODE_PRIVATE);
            return sp.getString("res_" + key, "");
        }

        // ==================== 悬浮窗、无障碍、桌面小组件、锁屏媒体、视频硬件压缩 ====================

        @JavascriptInterface
        public boolean hasOverlayPermission() {
            return Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(MainActivity.this);
        }

        @JavascriptInterface
        public void requestOverlayPermission() {
            runOnUiThread(() -> {
                if (Build.VERSION.SDK_INT >= 23) {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                }
            });
        }

        @JavascriptInterface
        public boolean startFloatingWindow(String content, boolean isUrl, int widthDp, int heightDp) {
            if (!hasOverlayPermission()) return false;
            runOnUiThread(() -> {
                Intent intent = new Intent(MainActivity.this, FloatingWindowService.class);
                intent.putExtra("content", content);
                intent.putExtra("isUrl", isUrl);
                intent.putExtra("widthDp", widthDp > 0 ? widthDp : 240);
                intent.putExtra("heightDp", heightDp > 0 ? heightDp : 180);
                startService(intent);
            });
            return true;
        }

        @JavascriptInterface
        public void stopFloatingWindow() {
            runOnUiThread(() -> stopService(new Intent(MainActivity.this, FloatingWindowService.class)));
        }

        @JavascriptInterface
        public boolean isAccessibilityEnabled() { return AutoAccessibilityService.instance != null; }

        @JavascriptInterface
        public void openAccessibilitySettings() {
            runOnUiThread(() -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        }

        @JavascriptInterface
        public boolean a11yClick(float x, float y) {
            return AutoAccessibilityService.instance != null && AutoAccessibilityService.instance.clickAt(x, y);
        }

        @JavascriptInterface
        public boolean a11ySwipe(float x1, float y1, float x2, float y2, long durationMs) {
            return AutoAccessibilityService.instance != null
                    && AutoAccessibilityService.instance.swipe(x1, y1, x2, y2, durationMs);
        }

        @JavascriptInterface
        public boolean a11yClickText(String text) {
            return AutoAccessibilityService.instance != null && AutoAccessibilityService.instance.clickByText(text);
        }

        @JavascriptInterface
        public boolean a11yGlobalAction(int action) {
            return AutoAccessibilityService.instance != null
                    && AutoAccessibilityService.instance.performGlobalAction(action);
        }

        @JavascriptInterface
        public String a11yDumpText() {
            return AutoAccessibilityService.instance != null ? AutoAccessibilityService.instance.dumpScreenTexts() : "[]";
        }

        @JavascriptInterface
        public boolean updateWidget(String base64Png) {
            try {
                String clean = base64Png.contains(",") ? base64Png.substring(base64Png.indexOf(",") + 1) : base64Png;
                byte[] data = Base64.decode(clean, Base64.DEFAULT);
                File out = new File(getFilesDir(), "widget_preview.png");
                try (FileOutputStream fos = new FileOutputStream(out)) { fos.write(data); }
                Intent intent = new Intent(MainActivity.this, CustomWidgetProvider.class);
                intent.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
                int[] ids = AppWidgetManager.getInstance(MainActivity.this)
                        .getAppWidgetIds(new ComponentName(MainActivity.this, CustomWidgetProvider.class));
                intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
                sendBroadcast(intent);
                return true;
            } catch (Exception e) { return false; }
        }

        @JavascriptInterface
        public void setMediaSession(String title, String artist, boolean isPlaying, long positionMs, long durationMs) {
            runOnUiThread(() -> {
                if (mediaSession == null) {
                    mediaSession = new MediaSession(MainActivity.this, "html2apk_media");
                    mediaSession.setCallback(new MediaSession.Callback() {
                        @Override public void onPlay() { evalJs("window.__onAndroidMediaAction && window.__onAndroidMediaAction('play',0)"); }
                        @Override public void onPause() { evalJs("window.__onAndroidMediaAction && window.__onAndroidMediaAction('pause',0)"); }
                        @Override public void onSkipToNext() { evalJs("window.__onAndroidMediaAction && window.__onAndroidMediaAction('next',0)"); }
                        @Override public void onSkipToPrevious() { evalJs("window.__onAndroidMediaAction && window.__onAndroidMediaAction('prev',0)"); }
                        @Override public void onSeekTo(long pos) { evalJs("window.__onAndroidMediaAction && window.__onAndroidMediaAction('seek'," + pos + ")"); }
                    });
                }
                mediaSession.setMetadata(new MediaMetadata.Builder()
                        .putString(MediaMetadata.METADATA_KEY_TITLE, title != null ? title : "")
                        .putString(MediaMetadata.METADATA_KEY_ARTIST, artist != null ? artist : "")
                        .putLong(MediaMetadata.METADATA_KEY_DURATION, durationMs)
                        .build());
                long actions = PlaybackState.ACTION_PLAY | PlaybackState.ACTION_PAUSE
                        | PlaybackState.ACTION_SKIP_TO_NEXT | PlaybackState.ACTION_SKIP_TO_PREVIOUS
                        | PlaybackState.ACTION_SEEK_TO;
                mediaSession.setPlaybackState(new PlaybackState.Builder()
                        .setActions(actions)
                        .setState(isPlaying ? PlaybackState.STATE_PLAYING : PlaybackState.STATE_PAUSED, positionMs, 1.0f)
                        .build());
                mediaSession.setActive(true);
            });
        }

        @JavascriptInterface
        public void compressVideo(String taskId, String optionsJson) {
            runOnUiThread(() -> {
                try {
                    cancelVideoInternal();
                    JSONObject opts = new JSONObject(optionsJson);
                    File inFile = new File(inputPath);
                    if (!inFile.exists()) {
                        JSONObject res = new JSONObject();
                        res.put("ok", false);
                        res.put("error", "输入视频不存在或无读取权限: " + inputPath);
                        postNetResult(taskId, res);
                        return;
                    }
                    String inputPath = opts.getString("inputPath");
                    String outputPath = opts.getString("outputPath");
                    int height = opts.optInt("height", 720);
                    long startMs = opts.optLong("startMs", -1);
                    long endMs = opts.optLong("endMs", -1);
                    boolean removeAudio = opts.optBoolean("removeAudio", false);
                    boolean removeVideo = opts.optBoolean("removeVideo", false);
                    boolean useHevc = opts.optBoolean("hevc", false);

                    File outFile = new File(outputPath);
                    if (outFile.getParentFile() != null) outFile.getParentFile().mkdirs();
                    if (outFile.exists()) outFile.delete();

                    MediaItem.Builder itemBuilder = new MediaItem.Builder()
                            .setUri(Uri.fromFile(new File(inputPath)));
                    if (startMs >= 0 && endMs > startMs) {
                        itemBuilder.setClippingConfiguration(new MediaItem.ClippingConfiguration.Builder()
                                .setStartPositionMs(startMs)
                                .setEndPositionMs(endMs)
                                .build());
                    }

                    EditedMediaItem.Builder editedBuilder = new EditedMediaItem.Builder(itemBuilder.build())
                            .setRemoveAudio(removeAudio)
                            .setRemoveVideo(removeVideo);
                    if (!removeVideo && height > 0) {
                        editedBuilder.setEffects(new Effects(
                                Collections.emptyList(),
                                Collections.singletonList(Presentation.createForHeight(height))));
                    }

                    Transformer.Builder tb = new Transformer.Builder(MainActivity.this)
                            .setAudioMimeType(MimeTypes.AUDIO_AAC);
                    if (!removeVideo) {
                        tb.setVideoMimeType(useHevc ? MimeTypes.VIDEO_H265 : MimeTypes.VIDEO_H264);
                    }

                    tb.addListener(new Transformer.Listener() {
                        @Override
                        public void onCompleted(Composition composition, ExportResult exportResult) {
                            stopProgressPoll();
                            activeTransformer = null;
                            JSONObject res = new JSONObject();
                            try {
                                File f = new File(outputPath);
                                res.put("ok", true);
                                res.put("path", outputPath);
                                res.put("size", f.exists() ? f.length() : 0);
                                res.put("durationMs", exportResult.durationMs);
                            } catch (Exception ignored) {}
                            postNetResult(taskId, res);
                        }

                        @Override
                        public void onError(Composition composition, ExportResult exportResult, ExportException e) {
                            stopProgressPoll();
                            activeTransformer = null;
                            JSONObject res = new JSONObject();
                            try {
                                res.put("ok", false);
                                res.put("error", e.getMessage());
                            } catch (Exception ignored) {}
                            postNetResult(taskId, res);
                        }
                    });

                    activeTransformer = tb.build();
                    activeTransformer.start(editedBuilder.build(), outputPath);

                    ProgressHolder holder = new ProgressHolder();
                    videoProgressTask = new Runnable() {
                        @Override
                        public void run() {
                            if (activeTransformer == null) return;
                            int state = activeTransformer.getProgress(holder);
                            if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                                evalJs("window.__onAndroidVideoProgress && window.__onAndroidVideoProgress("
                                        + JSONObject.quote(taskId) + "," + holder.progress + ")");
                            }
                            mainHandler.postDelayed(this, 400);
                        }
                    };
                    mainHandler.postDelayed(videoProgressTask, 400);
                } catch (Throwable e) {
                    JSONObject res = new JSONObject();
                    try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
                    postNetResult(taskId, res);
                }
            });
        }

        @JavascriptInterface
        public void cancelVideoTask() {
            runOnUiThread(MainActivity.this::cancelVideoInternal);
        }

        // ==================== TTS 朗读、语音识别、极速扫码 ====================

        @JavascriptInterface
        public void ttsSpeak(String text, float rate, float pitch) {
            runOnUiThread(() -> {
                if (tts == null) {
                    tts = new TextToSpeech(MainActivity.this, status -> {
                        if (status == TextToSpeech.SUCCESS) {
                            ttsReady = true;
                            tts.setLanguage(Locale.getDefault());
                            tts.setSpeechRate(rate > 0 ? rate : 1.0f);
                            tts.setPitch(pitch > 0 ? pitch : 1.0f);
                            tts.speak(text != null ? text : "", TextToSpeech.QUEUE_FLUSH, null, "tts_1");
                        } else {
                            evalJs("window.__onAndroidTts && window.__onAndroidTts({ok:false,error:'TTS引擎初始化失败(code=" + status + ")，请检查系统是否安装语音引擎'})");
                        }
                    });
                } else if (ttsReady) {
                    tts.setSpeechRate(rate > 0 ? rate : 1.0f);
                    tts.setPitch(pitch > 0 ? pitch : 1.0f);
                    tts.speak(text != null ? text : "", TextToSpeech.QUEUE_FLUSH, null, "tts_1");
                }
            });
        }

        @JavascriptInterface
        public void ttsStop() {
            if (tts != null) tts.stop();
        }

        @JavascriptInterface
        public void startSpeechRecognize(String langTag) {
            runOnUiThread(() -> {
                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                    MainActivity.this.requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQUEST_PERMISSIONS);
                    evalJs("window.__onAndroidSpeech && window.__onAndroidSpeech({ok:false,error:'请先授予录音权限'})");
                    return;
                }
                if (!SpeechRecognizer.isRecognitionAvailable(MainActivity.this)) {
                    evalJs("window.__onAndroidSpeech && window.__onAndroidSpeech({ok:false,error:'当前手机未安装系统语音识别服务'})");
                    return;
                }
                if (speechRecognizer != null) {
                    try { speechRecognizer.destroy(); } catch (Exception ignored) {}
                }
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(MainActivity.this);
                speechRecognizer.setRecognitionListener(new RecognitionListener() {
                    @Override public void onReadyForSpeech(Bundle params) {}
                    @Override public void onBeginningOfSpeech() {}
                    @Override public void onRmsChanged(float rmsdB) {}
                    @Override public void onBufferReceived(byte[] buffer) {}
                    @Override public void onEndOfSpeech() {}
                    @Override public void onPartialResults(Bundle partialResults) {}
                    @Override public void onEvent(int eventType, Bundle params) {}
                    @Override
                    public void onError(int error) {
                        evalJs("window.__onAndroidSpeech && window.__onAndroidSpeech({ok:false,error:'识别错误:" + error + "'})");
                    }
                    @Override
                    public void onResults(Bundle results) {
                        ArrayList<String> list = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                        String text = (list != null && !list.isEmpty()) ? list.get(0) : "";
                        JSONObject o = new JSONObject();
                        try { o.put("ok", true); o.put("text", text); } catch (Exception ignored) {}
                        evalJs("window.__onAndroidSpeech && window.__onAndroidSpeech(" + o + ")");
                    }
                });
                Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE,
                        (langTag != null && !langTag.isEmpty()) ? langTag : Locale.getDefault().toLanguageTag());
                speechRecognizer.startListening(intent);
            });
        }

        @JavascriptInterface
        public void stopSpeechRecognize() {
            runOnUiThread(() -> {
                if (speechRecognizer != null) speechRecognizer.stopListening();
            });
        }

        @JavascriptInterface
        public void scanQrCode(String prompt) {
            runOnUiThread(() -> {
                IntentIntegrator integrator = new IntentIntegrator(MainActivity.this);
                integrator.setPrompt(prompt != null && !prompt.isEmpty() ? prompt : "请对准二维码或条形码");
                integrator.setBeepEnabled(true);
                integrator.setOrientationLocked(false);
                integrator.initiateScan();
            });
        }

        // ==================== 硬件：蓝牙 (BLE & SPP)、NFC、USB OTG/串口 ====================

        @JavascriptInterface
        public boolean isBluetoothEnabled() { return btAdapter != null && btAdapter.isEnabled(); }

        @JavascriptInterface
        public void startBleScan() {
            runOnUiThread(() -> {
                if (btAdapter == null || !btAdapter.isEnabled()) return;
                bleScanner = btAdapter.getBluetoothLeScanner();
                if (bleScanner == null) return;
                stopBleScan();
                bleScanCallback = new ScanCallback() {
                    @Override
                    public void onScanResult(int callbackType, ScanResult result) {
                        JSONObject dev = new JSONObject();
                        try {
                            BluetoothDevice d = result.getDevice();
                            dev.put("address", d.getAddress());
                            dev.put("name", d.getName() != null ? d.getName() : "");
                            dev.put("rssi", result.getRssi());
                        } catch (Exception ignored) {}
                        evalJs("window.__onAndroidBleScan && window.__onAndroidBleScan(" + dev + ")");
                    }
                };
                try { bleScanner.startScan(bleScanCallback); } catch (SecurityException ignored) {}
            });
        }

        @JavascriptInterface
        public void stopBleScan() {
            if (bleScanner != null && bleScanCallback != null) {
                try { bleScanner.stopScan(bleScanCallback); } catch (Exception ignored) {}
                bleScanCallback = null;
            }
        }

        @JavascriptInterface
        public void bleConnect(String address) {
            if (btAdapter == null) return;
            try {
                if (activeGatt != null) { activeGatt.disconnect(); activeGatt.close(); }
                BluetoothDevice device = btAdapter.getRemoteDevice(address);
                activeGatt = device.connectGatt(MainActivity.this, false, new BluetoothGattCallback() {
                    @Override
                    public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
                        if (newState == BluetoothProfile.STATE_CONNECTED) {
                            try { gatt.discoverServices(); } catch (SecurityException ignored) {}
                            evalJs("window.__onAndroidBleState && window.__onAndroidBleState('connected','')");
                        } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                            evalJs("window.__onAndroidBleState && window.__onAndroidBleState('disconnected','')");
                        }
                    }

                    @Override
                    public void onServicesDiscovered(BluetoothGatt gatt, int status) {
                        JSONArray arr = new JSONArray();
                        for (BluetoothGattService s : gatt.getServices()) {
                            JSONObject so = new JSONObject();
                            try {
                                so.put("uuid", s.getUuid().toString());
                                JSONArray cs = new JSONArray();
                                for (BluetoothGattCharacteristic c : s.getCharacteristics()) cs.put(c.getUuid().toString());
                                so.put("characteristics", cs);
                            } catch (Exception ignored) {}
                            arr.put(so);
                        }
                        evalJs("window.__onAndroidBleState && window.__onAndroidBleState('services'," + arr + ")");
                    }

                    @Override
                    public void onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic c) {
                        JSONObject d = new JSONObject();
                        try {
                            d.put("uuid", c.getUuid().toString());
                            d.put("base64", Base64.encodeToString(c.getValue(), Base64.NO_WRAP));
                        } catch (Exception ignored) {}
                        evalJs("window.__onAndroidBleData && window.__onAndroidBleData(" + d + ")");
                    }

                    @Override
                    public void onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic c, int status) {
                        onCharacteristicChanged(gatt, c);
                    }
                });
            } catch (SecurityException ignored) {}
        }

        @JavascriptInterface
        public boolean bleWrite(String serviceUuid, String charUuid, String base64) {
            if (activeGatt == null) return false;
            try {
                BluetoothGattService s = activeGatt.getService(UUID.fromString(serviceUuid));
                if (s == null) return false;
                BluetoothGattCharacteristic c = s.getCharacteristic(UUID.fromString(charUuid));
                if (c == null) return false;
                c.setValue(Base64.decode(base64, Base64.DEFAULT));
                return activeGatt.writeCharacteristic(c);
            } catch (Exception e) { return false; }
        }

        @JavascriptInterface
        public boolean bleNotify(String serviceUuid, String charUuid, boolean enable) {
            if (activeGatt == null) return false;
            try {
                BluetoothGattService s = activeGatt.getService(UUID.fromString(serviceUuid));
                if (s == null) return false;
                BluetoothGattCharacteristic c = s.getCharacteristic(UUID.fromString(charUuid));
                if (c == null) return false;
                activeGatt.setCharacteristicNotification(c, enable);
                BluetoothGattDescriptor desc = c.getDescriptor(UUID.fromString("00002902-0000-1000-8000-00805f9b34fb"));
                if (desc != null) {
                    desc.setValue(enable ? BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                            : BluetoothGattDescriptor.DISABLE_NOTIFICATION_VALUE);
                    activeGatt.writeDescriptor(desc);
                }
                return true;
            } catch (Exception e) { return false; }
        }

        @JavascriptInterface
        public void bleDisconnect() {
            if (activeGatt != null) {
                try { activeGatt.disconnect(); activeGatt.close(); } catch (Exception ignored) {}
                activeGatt = null;
            }
        }

        @JavascriptInterface
        public void btClassicConnect(String address) {
            netExecutor.execute(() -> {
                try {
                    btClassicDisconnect();
                    BluetoothDevice dev = btAdapter.getRemoteDevice(address);
                    btClassicSocket = dev.createRfcommSocketToServiceRecord(
                            UUID.fromString("00001101-0000-1000-8000-00805F9B34FB"));
                    btClassicSocket.connect();
                    evalJs("window.__onAndroidBtClassic && window.__onAndroidBtClassic('open','')");
                    InputStream is = btClassicSocket.getInputStream();
                    byte[] buf = new byte[4096];
                    int n;
                    while ((n = is.read(buf)) > 0) {
                        JSONObject d = new JSONObject();
                        d.put("base64", Base64.encodeToString(buf, 0, n, Base64.NO_WRAP));
                        d.put("text", new String(buf, 0, n, StandardCharsets.UTF_8));
                        evalJs("window.__onAndroidBtClassic && window.__onAndroidBtClassic('data'," + d + ")");
                    }
                } catch (Exception e) {
                    evalJs("window.__onAndroidBtClassic && window.__onAndroidBtClassic('error'," + JSONObject.quote(e.getMessage()) + ")");
                }
            });
        }

        @JavascriptInterface
        public boolean btClassicSend(String data, boolean isBase64) {
            try {
                if (btClassicSocket == null || !btClassicSocket.isConnected()) return false;
                byte[] bytes = isBase64 ? Base64.decode(data, Base64.DEFAULT) : data.getBytes(StandardCharsets.UTF_8);
                btClassicSocket.getOutputStream().write(bytes);
                return true;
            } catch (Exception e) { return false; }
        }

        @JavascriptInterface
        public void btClassicDisconnect() {
            if (btClassicSocket != null) {
                try { btClassicSocket.close(); } catch (Exception ignored) {}
                btClassicSocket = null;
            }
        }

        @JavascriptInterface
        public boolean isNfcEnabled() { return nfcAdapter != null && nfcAdapter.isEnabled(); }

        @JavascriptInterface
        public void setNfcWriteText(String text) { pendingNfcWriteText = text; }

        @JavascriptInterface
        public String listUsbDevices() {
            JSONArray arr = new JSONArray();
            if (usbManager == null) return arr.toString();
            for (UsbDevice d : usbManager.getDeviceList().values()) {
                JSONObject o = new JSONObject();
                try {
                    o.put("name", d.getDeviceName());
                    o.put("vendorId", d.getVendorId());
                    o.put("productId", d.getProductId());
                    o.put("hasPermission", usbManager.hasPermission(d));
                } catch (Exception ignored) {}
                arr.put(o);
            }
            return arr.toString();
        }

        @JavascriptInterface
        public boolean openUsbDevice(String deviceName, int baudRate) {
            if (usbManager == null) return false;
            UsbDevice dev = usbManager.getDeviceList().get(deviceName);
            if (dev == null) return false;
            if (!usbManager.hasPermission(dev)) {
                Intent intent = new Intent("de.devilapi.html2apk.USB_PERMISSION");
                intent.setPackage(getPackageName());
                int flags = Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0;
                usbManager.requestPermission(dev, PendingIntent.getBroadcast(MainActivity.this, 0, intent, flags));
                return false;
            }
            closeUsbDevice();
            usbConn = usbManager.openDevice(dev);
            if (usbConn == null) return false;
            for (int i = 0; i < dev.getInterfaceCount(); i++) {
                UsbInterface intf = dev.getInterface(i);
                usbConn.claimInterface(intf, true);
                for (int j = 0; j < intf.getEndpointCount(); j++) {
                    UsbEndpoint ep = intf.getEndpoint(j);
                    if (ep.getDirection() == android.hardware.usb.UsbConstants.USB_DIR_IN) usbInEp = ep;
                    else usbOutEp = ep;
                }
            }
            if (baudRate > 0) {
                byte[] lineCoding = new byte[]{
                        (byte) (baudRate & 0xff), (byte) ((baudRate >> 8) & 0xff),
                        (byte) ((baudRate >> 16) & 0xff), (byte) ((baudRate >> 24) & 0xff),
                        0, 0, 8
                };
                usbConn.controlTransfer(0x21, 0x20, 0, 0, lineCoding, lineCoding.length, 1000);
                usbConn.controlTransfer(0x21, 0x22, 0x03, 0, null, 0, 1000);
            }
            if (usbInEp != null) {
                usbReading = true;
                netExecutor.execute(() -> {
                    byte[] buf = new byte[1024];
                    while (usbReading && usbConn != null) {
                        int n = usbConn.bulkTransfer(usbInEp, buf, buf.length, 500);
                        if (n > 0) {
                            JSONObject d = new JSONObject();
                            try {
                                d.put("base64", Base64.encodeToString(buf, 0, n, Base64.NO_WRAP));
                                d.put("text", new String(buf, 0, n, StandardCharsets.UTF_8));
                            } catch (Exception ignored) {}
                            evalJs("window.__onAndroidUsbData && window.__onAndroidUsbData(" + d + ")");
                        }
                    }
                });
            }
            return true;
        }

        @JavascriptInterface
        public int usbWrite(String data, boolean isBase64) {
            if (usbConn == null || usbOutEp == null) return -1;
            byte[] bytes = isBase64 ? Base64.decode(data, Base64.DEFAULT) : data.getBytes(StandardCharsets.UTF_8);
            return usbConn.bulkTransfer(usbOutEp, bytes, bytes.length, 1000);
        }

        @JavascriptInterface
        public void closeUsbDevice() {
            usbReading = false;
            if (usbConn != null) { usbConn.close(); usbConn = null; }
            usbInEp = null;
            usbOutEp = null;
        }

        // ==================== 基础硬件：剪贴板、震动、音量、亮度、手电筒、生物识别、传感器、相机录音 ====================

        @JavascriptInterface
        public void copyText(String text) {
            runOnUiThread(() -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("text", text != null ? text : ""));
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
            try { return task.get(); } catch (Exception e) { return ""; }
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
                            .setUsage(VibrationAttributes.USAGE_ALARM).build();
                    v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE), attrs);
                } else if (Build.VERSION.SDK_INT >= 26) {
                    v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    v.vibrate(ms);
                }
            });
        }

        @JavascriptInterface
        public boolean setTorch(boolean on) {
            try {
                CameraManager cm = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
                if (cm == null) return false;
                for (String id : cm.getCameraIdList()) {
                    Boolean hasFlash = cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                    if (hasFlash != null && hasFlash) { cm.setTorchMode(id, on); return true; }
                }
            } catch (Exception ignored) {}
            return false;
        }

        @JavascriptInterface
        public void authenticateBiometric(String taskId, String title, String subtitle) {
            runOnUiThread(() -> {
                if (Build.VERSION.SDK_INT < 28) {
                    JSONObject res = new JSONObject();
                    try { res.put("ok", false); res.put("error", "需要 Android 9.0 以上系统"); } catch (Exception ignored) {}
                    postNetResult(taskId, res);
                    return;
                }
                try {
                    BiometricPrompt prompt = new BiometricPrompt.Builder(MainActivity.this)
                            .setTitle(title != null ? title : "身份验证")
                            .setSubtitle(subtitle != null ? subtitle : "请验证指纹或面容")
                            .setNegativeButton("取消", getMainExecutor(), (dialog, which) -> {
                                JSONObject res = new JSONObject();
                                try { res.put("ok", false); res.put("error", "已取消"); } catch (Exception ignored) {}
                                postNetResult(taskId, res);
                            })
                            .build();
                    prompt.authenticate(new CancellationSignal(), getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
                        @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                            JSONObject res = new JSONObject();
                            try { res.put("ok", true); } catch (Exception ignored) {}
                            postNetResult(taskId, res);
                        }
                        @Override public void onAuthenticationError(int errorCode, CharSequence errString) {
                            JSONObject res = new JSONObject();
                            try { res.put("ok", false); res.put("error", errString.toString()); } catch (Exception ignored) {}
                            postNetResult(taskId, res);
                        }
                    });
                } catch (Exception e) {
                    JSONObject res = new JSONObject();
                    try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
                    postNetResult(taskId, res);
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
            am.setStreamVolume(stream, Math.max(0, Math.min(am.getStreamMaxVolume(stream), value)), 0);
        }

        @JavascriptInterface
        public void setKeepScreenOn(boolean on) {
            runOnUiThread(() -> {
                if (on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            });
        }

        @JavascriptInterface
        public float getBrightness() {
            FutureTask<Float> task = new FutureTask<>(() -> getWindow().getAttributes().screenBrightness);
            runOnUiThread(task);
            try { return task.get(); } catch (Exception e) { return -1f; }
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
                for (int i = 0; i < arr.length(); i++) perms[i] = arr.getString(i);
                runOnUiThread(() -> MainActivity.this.requestPermissions(perms, REQUEST_PERMISSIONS));
            } catch (Exception ignored) {}
        }

        @JavascriptInterface
        public boolean hasAllFilesPermission() {
            if (Build.VERSION.SDK_INT >= 30) return Environment.isExternalStorageManager();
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
        public boolean startSensor(int sensorType, int delay) {
            if (sensorManager == null) return false;
            Sensor sensor = sensorManager.getDefaultSensor(sensorType);
            if (sensor == null) return false;
            stopSensor(sensorType);
            SensorEventListener listener = new SensorEventListener() {
                @Override public void onSensorChanged(SensorEvent event) {
                    JSONArray arr = new JSONArray();
                    try { for (float v : event.values) arr.put(v); } catch (Exception ignored) {}
                    evalJs("window.__onAndroidSensor && window.__onAndroidSensor(" + sensorType + "," + arr + ")");
                }
                @Override public void onAccuracyChanged(Sensor s, int accuracy) {}
            };
            sensorListeners.put(sensorType, listener);
            return sensorManager.registerListener(listener, sensor, delay >= 0 ? delay : SensorManager.SENSOR_DELAY_NORMAL);
        }

        @JavascriptInterface
        public void stopSensor(int sensorType) {
            if (sensorManager == null) return;
            SensorEventListener listener = sensorListeners.remove(sensorType);
            if (listener != null) sensorManager.unregisterListener(listener);
        }

        @JavascriptInterface
        public void stopAllSensors() {
            if (sensorManager == null) return;
            for (SensorEventListener listener : sensorListeners.values()) sensorManager.unregisterListener(listener);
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
                    if (pendingPhotoUri != null) intent.putExtra(MediaStore.EXTRA_OUTPUT, pendingPhotoUri);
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
                    res.put("ok", false); res.put("error", "请先授予录音权限后再试");
                    return res.toString();
                }
                if (mediaRecorder != null) {
                    try { mediaRecorder.stop(); } catch (Exception ignored) {}
                    mediaRecorder.release(); mediaRecorder = null;
                }
                recordingPath = (savePath != null && !savePath.trim().isEmpty())
                        ? savePath.trim()
                        : new File(getCacheDir(), "record_" + System.currentTimeMillis() + ".m4a").getAbsolutePath();
                if (new File(recordingPath).getParentFile() != null) new File(recordingPath).getParentFile().mkdirs();

                mediaRecorder = new MediaRecorder();
                mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
                mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
                mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
                mediaRecorder.setAudioEncodingBitRate(96000);
                mediaRecorder.setAudioSamplingRate(44100);
                mediaRecorder.setOutputFile(recordingPath);
                mediaRecorder.prepare();
                mediaRecorder.start();
                res.put("ok", true); res.put("path", recordingPath);
            } catch (Exception e) {
                if (mediaRecorder != null) { mediaRecorder.release(); mediaRecorder = null; }
                try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
            }
            return res.toString();
        }

        @JavascriptInterface
        public String stopAudioRecord() {
            JSONObject res = new JSONObject();
            try {
                if (mediaRecorder == null) {
                    res.put("ok", false); res.put("error", "当前没有正在进行的录音");
                    return res.toString();
                }
                mediaRecorder.stop(); mediaRecorder.release(); mediaRecorder = null;
                File f = new File(recordingPath);
                res.put("ok", true); res.put("path", recordingPath); res.put("size", f.exists() ? f.length() : 0);
            } catch (Exception e) {
                if (mediaRecorder != null) { mediaRecorder.release(); mediaRecorder = null; }
                try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
            }
            return res.toString();
        }

        // ==================== 文件系统、分片读写、ZIP、加密哈希 ====================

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
                    res.put("ok", false); res.put("error", "目录不存在或无权限访问");
                    return res.toString();
                }
                File[] list = dir.listFiles();
                JSONArray arr = new JSONArray();
                if (list != null) {
                    for (File f : list) {
                        JSONObject item = new JSONObject();
                        item.put("name", f.getName()); item.put("path", f.getAbsolutePath());
                        item.put("isDir", f.isDirectory()); item.put("size", f.length());
                        item.put("lastModified", f.lastModified());
                        arr.put(item);
                    }
                }
                res.put("ok", true); res.put("files", arr);
            } catch (Exception e) {
                try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
            }
            return res.toString();
        }

        @JavascriptInterface public boolean exists(String path) { return new File(path).exists(); }

        @JavascriptInterface
        public String mkdir(String path) {
            JSONObject res = new JSONObject();
            try { File dir = new File(path); res.put("ok", dir.exists() ? dir.isDirectory() : dir.mkdirs()); }
            catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
            return res.toString();
        }

        @JavascriptInterface
        public String readFile(String path) {
            JSONObject res = new JSONObject();
            try (FileInputStream fis = new FileInputStream(new File(path))) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[4096]; int n;
                while ((n = fis.read(buf)) > 0) out.write(buf, 0, n);
                res.put("ok", true); res.put("content", new String(out.toByteArray(), StandardCharsets.UTF_8));
            } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
            return res.toString();
        }

        @JavascriptInterface
        public String readFileBase64(String path) {
            JSONObject res = new JSONObject();
            try (FileInputStream fis = new FileInputStream(new File(path))) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[4096]; int n;
                while ((n = fis.read(buf)) > 0) out.write(buf, 0, n);
                res.put("ok", true); res.put("base64", Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP));
            } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
            return res.toString();
        }

        @JavascriptInterface
        public String readFileChunk(String path, long offset, int length) {
            JSONObject res = new JSONObject();
            try (RandomAccessFile raf = new RandomAccessFile(new File(path), "r")) {
                long fileLen = raf.length();
                if (offset < 0 || offset >= fileLen) {
                    res.put("ok", true); res.put("base64", ""); res.put("bytesRead", 0); res.put("fileSize", fileLen);
                } else {
                    raf.seek(offset);
                    int toRead = (int) Math.min(Math.max(1, length), fileLen - offset);
                    byte[] buf = new byte[toRead];
                    int read = Math.max(0, raf.read(buf));
                    res.put("ok", true); res.put("base64", Base64.encodeToString(buf, 0, read, Base64.NO_WRAP));
                    res.put("bytesRead", read); res.put("fileSize", fileLen);
                }
            } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
            return res.toString();
        }

        @JavascriptInterface
        public String writeFile(String path, String content, boolean append) {
            JSONObject res = new JSONObject();
            try {
                File f = new File(path);
                if (f.getParentFile() != null && !f.getParentFile().exists()) f.getParentFile().mkdirs();
                try (FileOutputStream fos = new FileOutputStream(f, append)) {
                    fos.write((content != null ? content : "").getBytes(StandardCharsets.UTF_8));
                }
                res.put("ok", true);
            } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
            return res.toString();
        }

        @JavascriptInterface
        public String writeFileBase64(String path, String base64) {
            JSONObject res = new JSONObject();
            try {
                File f = new File(path);
                if (f.getParentFile() != null && !f.getParentFile().exists()) f.getParentFile().mkdirs();
                try (FileOutputStream fos = new FileOutputStream(f, false)) { fos.write(Base64.decode(base64, Base64.DEFAULT)); }
                res.put("ok", true);
            } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
            return res.toString();
        }

        @JavascriptInterface
        public String writeFileChunk(String path, long offset, String base64) {
            JSONObject res = new JSONObject();
            try {
                File f = new File(path);
                if (f.getParentFile() != null && !f.getParentFile().exists()) f.getParentFile().mkdirs();
                byte[] data = Base64.decode(base64, Base64.DEFAULT);
                try (RandomAccessFile raf = new RandomAccessFile(f, "rw")) { raf.seek(Math.max(0, offset)); raf.write(data); }
                res.put("ok", true); res.put("bytesWritten", data.length);
            } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
            return res.toString();
        }

        private boolean deleteRecursive(File file) {
            if (file.isDirectory()) {
                File[] children = file.listFiles();
                if (children != null) for (File child : children) deleteRecursive(child);
            }
            return file.delete();
        }

        @JavascriptInterface
        public String deleteFile(String path) {
            JSONObject res = new JSONObject();
            try { res.put("ok", deleteRecursive(new File(path))); }
            catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
            return res.toString();
        }

        @JavascriptInterface
        public String renameFile(String oldPath, String newPath) {
            JSONObject res = new JSONObject();
            try { res.put("ok", new File(oldPath).renameTo(new File(newPath))); }
            catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
            return res.toString();
        }

        @JavascriptInterface
        public void zipFiles(String taskId, String srcPath, String destZipPath) {
            netExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    File src = new File(srcPath), dest = new File(destZipPath);
                    if (dest.getParentFile() != null) dest.getParentFile().mkdirs();
                    try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(dest))) { zipRecursive(src, src.getName(), zos); }
                    res.put("ok", true); res.put("path", dest.getAbsolutePath()); res.put("size", dest.length());
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        private void zipRecursive(File file, String entryName, ZipOutputStream zos) throws Exception {
            if (file.isDirectory()) {
                File[] children = file.listFiles();
                if (children == null || children.length == 0) { zos.putNextEntry(new ZipEntry(entryName + "/")); zos.closeEntry(); }
                else for (File child : children) zipRecursive(child, entryName + "/" + child.getName(), zos);
            } else {
                zos.putNextEntry(new ZipEntry(entryName));
                try (FileInputStream fis = new FileInputStream(file)) {
                    byte[] buf = new byte[8192]; int n;
                    while ((n = fis.read(buf)) > 0) zos.write(buf, 0, n);
                }
                zos.closeEntry();
            }
        }

        @JavascriptInterface
        public void unzipFile(String taskId, String zipPath, String destDir) {
            netExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    File outDir = new File(destDir);
                    if (!outDir.exists()) outDir.mkdirs();
                    String destCanon = outDir.getCanonicalPath();
                    try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipPath))) {
                        ZipEntry entry; byte[] buf = new byte[8192];
                        while ((entry = zis.getNextEntry()) != null) {
                            File outFile = new File(outDir, entry.getName());
                            if (!outFile.getCanonicalPath().startsWith(destCanon + File.separator)) {
                                throw new SecurityException("非法 ZIP 路径: " + entry.getName());
                            }
                            if (entry.isDirectory()) outFile.mkdirs();
                            else {
                                if (outFile.getParentFile() != null) outFile.getParentFile().mkdirs();
                                try (FileOutputStream fos = new FileOutputStream(outFile)) {
                                    int n; while ((n = zis.read(buf)) > 0) fos.write(buf, 0, n);
                                }
                            }
                            zis.closeEntry();
                        }
                    }
                    res.put("ok", true); res.put("destDir", outDir.getAbsolutePath());
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public String hashText(String text, String algorithm) {
            try {
                MessageDigest md = MessageDigest.getInstance(algorithm != null ? algorithm : "SHA-256");
                return bytesToHex(md.digest((text != null ? text : "").getBytes(StandardCharsets.UTF_8)));
            } catch (Exception e) { return ""; }
        }

        @JavascriptInterface
        public String hmacSha256(String key, String data, boolean keyIsBase64) {
            JSONObject res = new JSONObject();
            try {
                byte[] keyBytes = keyIsBase64 ? Base64.decode(key, Base64.DEFAULT) : key.getBytes(StandardCharsets.UTF_8);
                Mac mac = Mac.getInstance("HmacSHA256");
                mac.init(new SecretKeySpec(keyBytes, "HmacSHA256"));
                byte[] out = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
                res.put("ok", true); res.put("hex", bytesToHex(out)); res.put("base64", Base64.encodeToString(out, Base64.NO_WRAP));
            } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
            return res.toString();
        }

        @JavascriptInterface
        public void hashFile(String taskId, String path, String algorithm) {
            netExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try (FileInputStream fis = new FileInputStream(new File(path))) {
                    MessageDigest md = MessageDigest.getInstance(algorithm != null ? algorithm : "SHA-256");
                    byte[] buf = new byte[8192]; int n;
                    while ((n = fis.read(buf)) > 0) md.update(buf, 0, n);
                    res.put("ok", true); res.put("hex", bytesToHex(md.digest()));
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        // ==================== 原生 SQLite 数据库 ====================

        @JavascriptInterface
        public String sqliteOpen(String dbPath) {
            JSONObject res = new JSONObject();
            try {
                File f = new File(dbPath);
                if (f.getParentFile() != null && !f.getParentFile().exists()) f.getParentFile().mkdirs();
                SQLiteDatabase db = sqliteDbs.get(dbPath);
                if (db == null || !db.isOpen()) { db = SQLiteDatabase.openOrCreateDatabase(f, null); sqliteDbs.put(dbPath, db); }
                res.put("ok", true);
            } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
            return res.toString();
        }

        @JavascriptInterface
        public String sqliteExec(String dbPath, String sql, String argsJson) {
            JSONObject res = new JSONObject();
            try {
                SQLiteDatabase db = sqliteDbs.get(dbPath);
                if (db == null || !db.isOpen()) db = SQLiteDatabase.openOrCreateDatabase(new File(dbPath), null);
                sqliteDbs.put(dbPath, db);
                if (argsJson != null && !argsJson.trim().isEmpty()) {
                    JSONArray arr = new JSONArray(argsJson);
                    Object[] args = new Object[arr.length()];
                    for (int i = 0; i < arr.length(); i++) args[i] = arr.isNull(i) ? null : arr.get(i);
                    db.execSQL(sql, args);
                } else db.execSQL(sql);
                res.put("ok", true);
            } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
            return res.toString();
        }

        @JavascriptInterface
        public String sqliteQuery(String dbPath, String sql, String argsJson) {
            JSONObject res = new JSONObject();
            try {
                SQLiteDatabase db = sqliteDbs.get(dbPath);
                if (db == null || !db.isOpen()) db = SQLiteDatabase.openOrCreateDatabase(new File(dbPath), null);
                sqliteDbs.put(dbPath, db);
                String[] args = null;
                if (argsJson != null && !argsJson.trim().isEmpty()) {
                    JSONArray arr = new JSONArray(argsJson);
                    args = new String[arr.length()];
                    for (int i = 0; i < arr.length(); i++) args[i] = arr.isNull(i) ? null : String.valueOf(arr.get(i));
                }
                JSONArray rows = new JSONArray();
                try (Cursor c = db.rawQuery(sql, args)) {
                    String[] cols = c.getColumnNames();
                    while (c.moveToNext()) {
                        JSONObject row = new JSONObject();
                        for (int i = 0; i < cols.length; i++) {
                            int type = c.getType(i);
                            if (type == Cursor.FIELD_TYPE_NULL) row.put(cols[i], JSONObject.NULL);
                            else if (type == Cursor.FIELD_TYPE_INTEGER) row.put(cols[i], c.getLong(i));
                            else if (type == Cursor.FIELD_TYPE_FLOAT) row.put(cols[i], c.getDouble(i));
                            else if (type == Cursor.FIELD_TYPE_BLOB) row.put(cols[i], Base64.encodeToString(c.getBlob(i), Base64.NO_WRAP));
                            else row.put(cols[i], c.getString(i));
                        }
                        rows.put(row);
                    }
                }
                res.put("ok", true); res.put("rows", rows);
            } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
            return res.toString();
        }

        @JavascriptInterface
        public void sqliteClose(String dbPath) {
            SQLiteDatabase db = sqliteDbs.remove(dbPath);
            if (db != null && db.isOpen()) db.close();
        }

        // ==================== 原始 TCP & UDP Socket ====================

        @JavascriptInterface
        public void tcpConnect(String connId, String host, int port, int timeoutMs) {
            netExecutor.execute(() -> {
                try {
                    tcpClose(connId);
                    Socket socket = new Socket();
                    socket.connect(new InetSocketAddress(host, port), timeoutMs > 0 ? timeoutMs : 10000);
                    tcpSockets.put(connId, socket);
                    evalJs("window.__onAndroidTcp && window.__onAndroidTcp(" + JSONObject.quote(connId) + ",'open',{})");
                    InputStream is = socket.getInputStream();
                    byte[] buf = new byte[8192]; int n;
                    while ((n = is.read(buf)) > 0) {
                        JSONObject data = new JSONObject();
                        data.put("base64", Base64.encodeToString(buf, 0, n, Base64.NO_WRAP));
                        data.put("text", new String(buf, 0, n, StandardCharsets.UTF_8));
                        evalJs("window.__onAndroidTcp && window.__onAndroidTcp(" + JSONObject.quote(connId) + ",'data'," + data + ")");
                    }
                    tcpClose(connId);
                    evalJs("window.__onAndroidTcp && window.__onAndroidTcp(" + JSONObject.quote(connId) + ",'close',{})");
                } catch (Exception e) {
                    tcpClose(connId);
                    JSONObject err = new JSONObject();
                    try { err.put("error", e.getMessage()); } catch (Exception ignored) {}
                    evalJs("window.__onAndroidTcp && window.__onAndroidTcp(" + JSONObject.quote(connId) + ",'error'," + err + ")");
                }
            });
        }

        @JavascriptInterface
        public boolean tcpSend(String connId, String data, boolean isBase64) {
            try {
                Socket s = tcpSockets.get(connId);
                if (s == null || s.isClosed()) return false;
                byte[] bytes = isBase64 ? Base64.decode(data, Base64.DEFAULT) : data.getBytes(StandardCharsets.UTF_8);
                s.getOutputStream().write(bytes);
                s.getOutputStream().flush();
                return true;
            } catch (Exception e) { return false; }
        }

        @JavascriptInterface
        public void tcpClose(String connId) {
            Socket s = tcpSockets.remove(connId);
            if (s != null) { try { s.close(); } catch (Exception ignored) {} }
        }

        @JavascriptInterface
        public void udpSend(String taskId, String host, int port, String data, boolean isBase64) {
            netExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try (DatagramSocket ds = new DatagramSocket()) {
                    ds.setBroadcast(true);
                    byte[] bytes = isBase64 ? Base64.decode(data, Base64.DEFAULT) : data.getBytes(StandardCharsets.UTF_8);
                    ds.send(new DatagramPacket(bytes, bytes.length, InetAddress.getByName(host), port));
                    res.put("ok", true);
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void udpListen(String listenId, int port) {
            netExecutor.execute(() -> {
                try {
                    udpClose(listenId);
                    DatagramSocket ds = new DatagramSocket(port);
                    ds.setBroadcast(true);
                    udpSockets.put(listenId, ds);
                    byte[] buf = new byte[8192];
                    while (!ds.isClosed()) {
                        DatagramPacket pkt = new DatagramPacket(buf, buf.length);
                        ds.receive(pkt);
                        JSONObject msg = new JSONObject();
                        msg.put("ip", pkt.getAddress().getHostAddress());
                        msg.put("port", pkt.getPort());
                        msg.put("base64", Base64.encodeToString(pkt.getData(), 0, pkt.getLength(), Base64.NO_WRAP));
                        msg.put("text", new String(pkt.getData(), 0, pkt.getLength(), StandardCharsets.UTF_8));
                        evalJs("window.__onAndroidUdp && window.__onAndroidUdp(" + JSONObject.quote(listenId) + "," + msg + ")");
                    }
                } catch (Exception ignored) {}
            });
        }

        @JavascriptInterface
        public void udpClose(String listenId) {
            DatagramSocket ds = udpSockets.remove(listenId);
            if (ds != null) ds.close();
        }

        // ==================== 无跨域 HTTP / WebDAV 客户端 ====================

        @JavascriptInterface
        public void httpRequest(String taskId, String optionsJson) {
            netExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    JSONObject opts = new JSONObject(optionsJson);
                    String url = opts.getString("url");
                    String method = opts.optString("method", "GET").toUpperCase(Locale.US);
                    String bodyStr = opts.has("body") && !opts.isNull("body") ? opts.optString("body", null) : null;
                    String contentType = opts.optString("contentType", "application/xml; charset=utf-8");

                    Request.Builder rb = new Request.Builder().url(url);
                    JSONObject headers = opts.optJSONObject("headers");
                    if (headers != null) {
                        Iterator<String> keys = headers.keys();
                        while (keys.hasNext()) { String k = keys.next(); rb.header(k, headers.optString(k, "")); }
                    }
                    RequestBody reqBody = null;
                    if (!"GET".equals(method) && !"HEAD".equals(method)) {
                        if (bodyStr != null) reqBody = RequestBody.create(bodyStr.getBytes(StandardCharsets.UTF_8), MediaType.parse(contentType));
                        else if ("POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method) || "PROPPATCH".equals(method)) {
                            reqBody = RequestBody.create(new byte[0], null);
                        }
                    }
                    rb.method(method, reqBody);
                    try (Response resp = httpClient.newCall(rb.build()).execute()) {
                        res.put("ok", resp.isSuccessful()); res.put("status", resp.code());
                        JSONObject respHeaders = new JSONObject();
                        for (String name : resp.headers().names()) respHeaders.put(name, resp.header(name));
                        res.put("headers", respHeaders);
                        res.put("body", resp.body() != null ? resp.body().string() : "");
                    }
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void httpDownload(String taskId, String url, String headersJson, String localPath) {
            netExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    Request.Builder rb = new Request.Builder().url(url).get();
                    if (headersJson != null && !headersJson.trim().isEmpty()) {
                        JSONObject headers = new JSONObject(headersJson);
                        Iterator<String> keys = headers.keys();
                        while (keys.hasNext()) { String k = keys.next(); rb.header(k, headers.optString(k, "")); }
                    }
                    try (Response resp = httpClient.newCall(rb.build()).execute()) {
                        res.put("status", resp.code());
                        if (!resp.isSuccessful() || resp.body() == null) { res.put("ok", false); res.put("error", "HTTP " + resp.code()); }
                        else {
                            File outFile = new File(localPath);
                            if (outFile.getParentFile() != null) outFile.getParentFile().mkdirs();
                            long total = 0;
                            try (InputStream is = resp.body().byteStream(); FileOutputStream fos = new FileOutputStream(outFile)) {
                                byte[] buf = new byte[8192]; int n;
                                while ((n = is.read(buf)) > 0) { fos.write(buf, 0, n); total += n; }
                            }
                            res.put("ok", true); res.put("path", outFile.getAbsolutePath()); res.put("size", total);
                        }
                    }
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void httpUpload(String taskId, String url, String method, String headersJson, String localPath) {
            netExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    File file = new File(localPath);
                    if (!file.exists() || !file.isFile()) {
                        res.put("ok", false); res.put("error", "本地文件不存在"); postNetResult(taskId, res); return;
                    }
                    String m = (method == null || method.trim().isEmpty()) ? "PUT" : method.toUpperCase(Locale.US);
                    Request.Builder rb = new Request.Builder().url(url);
                    if (headersJson != null && !headersJson.trim().isEmpty()) {
                        JSONObject headers = new JSONObject(headersJson);
                        Iterator<String> keys = headers.keys();
                        while (keys.hasNext()) { String k = keys.next(); rb.header(k, headers.optString(k, "")); }
                    }
                    rb.method(m, RequestBody.create(file, MediaType.parse("application/octet-stream")));
                    try (Response resp = httpClient.newCall(rb.build()).execute()) {
                        res.put("ok", resp.isSuccessful()); res.put("status", resp.code());
                        res.put("body", resp.body() != null ? resp.body().string() : "");
                    }
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        // ==================== 远程 FTP 客户端 ====================

        @JavascriptInterface
        public void ftpConnect(String taskId, String configJson) {
            ftpExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    if (ftpClient != null && ftpClient.isConnected()) {
                        try { ftpClient.logout(); } catch (Exception ignored) {}
                        try { ftpClient.disconnect(); } catch (Exception ignored) {}
                    }
                    JSONObject cfg = new JSONObject(configJson);
                    ftpClient = new FTPClient();
                    ftpClient.setControlEncoding(cfg.optString("encoding", "UTF-8"));
                    ftpClient.setConnectTimeout(15000);
                    ftpClient.connect(cfg.getString("host"), cfg.optInt("port", 21));
                    int reply = ftpClient.getReplyCode();
                    if (!FTPReply.isPositiveCompletion(reply)) {
                        ftpClient.disconnect(); ftpClient = null;
                        res.put("ok", false); res.put("error", "连接被拒绝: " + reply);
                    } else if (!ftpClient.login(cfg.optString("user", "anonymous"), cfg.optString("pass", ""))) {
                        String msg = ftpClient.getReplyString();
                        ftpClient.disconnect(); ftpClient = null;
                        res.put("ok", false); res.put("error", "登录失败: " + msg);
                    } else {
                        if (cfg.optBoolean("passive", true)) ftpClient.enterLocalPassiveMode();
                        else ftpClient.enterLocalActiveMode();
                        ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
                        res.put("ok", true); res.put("pwd", ftpClient.printWorkingDirectory());
                    }
                } catch (Exception e) {
                    ftpClient = null;
                    try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
                }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void ftpList(String taskId, String remotePath) {
            ftpExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    if (ftpClient == null || !ftpClient.isConnected()) { res.put("ok", false); res.put("error", "FTP 未连接"); }
                    else {
                        FTPFile[] files = ftpClient.listFiles((remotePath == null || remotePath.trim().isEmpty()) ? "/" : remotePath);
                        JSONArray arr = new JSONArray();
                        if (files != null) {
                            for (FTPFile f : files) {
                                if (".".equals(f.getName()) || "..".equals(f.getName())) continue;
                                JSONObject item = new JSONObject();
                                item.put("name", f.getName()); item.put("isDir", f.isDirectory());
                                item.put("size", f.getSize());
                                item.put("timestamp", f.getTimestamp() != null ? f.getTimestamp().getTimeInMillis() : 0);
                                arr.put(item);
                            }
                        }
                        res.put("ok", true); res.put("files", arr);
                    }
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void ftpDownload(String taskId, String remotePath, String localPath) {
            ftpExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    if (ftpClient == null || !ftpClient.isConnected()) { res.put("ok", false); res.put("error", "FTP 未连接"); }
                    else {
                        File outFile = new File(localPath);
                        if (outFile.getParentFile() != null) outFile.getParentFile().mkdirs();
                        try (FileOutputStream fos = new FileOutputStream(outFile)) {
                            boolean ok = ftpClient.retrieveFile(remotePath, fos);
                            res.put("ok", ok);
                            if (ok) { res.put("path", outFile.getAbsolutePath()); res.put("size", outFile.length()); }
                            else res.put("error", ftpClient.getReplyString());
                        }
                    }
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void ftpUpload(String taskId, String localPath, String remotePath) {
            ftpExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    if (ftpClient == null || !ftpClient.isConnected()) { res.put("ok", false); res.put("error", "FTP 未连接"); }
                    else {
                        File inFile = new File(localPath);
                        if (!inFile.exists()) { res.put("ok", false); res.put("error", "本地文件不存在"); }
                        else {
                            try (FileInputStream fis = new FileInputStream(inFile)) {
                                boolean ok = ftpClient.storeFile(remotePath, fis);
                                res.put("ok", ok);
                                if (!ok) res.put("error", ftpClient.getReplyString());
                            }
                        }
                    }
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void ftpMkdir(String taskId, String remotePath) {
            ftpExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    boolean ok = ftpClient != null && ftpClient.isConnected() && ftpClient.makeDirectory(remotePath);
                    res.put("ok", ok);
                    if (!ok && ftpClient != null) res.put("error", ftpClient.getReplyString());
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void ftpDelete(String taskId, String remotePath, boolean isDir) {
            ftpExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    if (ftpClient == null || !ftpClient.isConnected()) { res.put("ok", false); res.put("error", "FTP 未连接"); }
                    else {
                        boolean ok = isDir ? ftpClient.removeDirectory(remotePath) : ftpClient.deleteFile(remotePath);
                        res.put("ok", ok);
                        if (!ok) res.put("error", ftpClient.getReplyString());
                    }
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void ftpRename(String taskId, String oldPath, String newPath) {
            ftpExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    boolean ok = ftpClient != null && ftpClient.isConnected() && ftpClient.rename(oldPath, newPath);
                    res.put("ok", ok);
                    if (!ok && ftpClient != null) res.put("error", ftpClient.getReplyString());
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void ftpDisconnect(String taskId) {
            ftpExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    if (ftpClient != null && ftpClient.isConnected()) {
                        try { ftpClient.logout(); } catch (Exception ignored) {}
                        try { ftpClient.disconnect(); } catch (Exception ignored) {}
                    }
                    ftpClient = null; res.put("ok", true);
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        // ==================== 远程 SFTP / SSH 客户端 ====================

        @JavascriptInterface
        public void sftpConnect(String taskId, String configJson) {
            sftpExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    if (sftpChannel != null) { try { sftpChannel.disconnect(); } catch (Exception ignored) {} sftpChannel = null; }
                    if (sshSession != null) { try { sshSession.disconnect(); } catch (Exception ignored) {} sshSession = null; }
                    JSONObject cfg = new JSONObject(configJson);
                    JSch jsch = new JSch();
                    String privateKey = cfg.optString("privateKey", "").trim();
                    if (!privateKey.isEmpty()) jsch.addIdentity("key", privateKey.getBytes(StandardCharsets.UTF_8), null, null);
                    sshSession = jsch.getSession(cfg.getString("user"), cfg.getString("host"), cfg.optInt("port", 22));
                    String pass = cfg.optString("pass", "");
                    if (!pass.isEmpty()) sshSession.setPassword(pass);
                    sshSession.setConfig("StrictHostKeyChecking", "no");
                    sshSession.connect(15000);
                    sftpChannel = (ChannelSftp) sshSession.openChannel("sftp");
                    sftpChannel.connect(15000);
                    res.put("ok", true); res.put("pwd", sftpChannel.pwd());
                } catch (Exception e) {
                    sftpChannel = null; sshSession = null;
                    try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
                }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void sftpList(String taskId, String remotePath) {
            sftpExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    if (sftpChannel == null || !sftpChannel.isConnected()) { res.put("ok", false); res.put("error", "SFTP 未连接"); }
                    else {
                        Vector<?> entries = sftpChannel.ls((remotePath == null || remotePath.trim().isEmpty()) ? "." : remotePath);
                        JSONArray arr = new JSONArray();
                        for (Object o : entries) {
                            ChannelSftp.LsEntry entry = (ChannelSftp.LsEntry) o;
                            String name = entry.getFilename();
                            if (".".equals(name) || "..".equals(name)) continue;
                            JSONObject item = new JSONObject();
                            item.put("name", name); item.put("isDir", entry.getAttrs().isDir());
                            item.put("size", entry.getAttrs().getSize());
                            item.put("timestamp", entry.getAttrs().getMTime() * 1000L);
                            arr.put(item);
                        }
                        res.put("ok", true); res.put("files", arr);
                    }
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void sftpDownload(String taskId, String remotePath, String localPath) {
            sftpExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    if (sftpChannel == null || !sftpChannel.isConnected()) { res.put("ok", false); res.put("error", "SFTP 未连接"); }
                    else {
                        File outFile = new File(localPath);
                        if (outFile.getParentFile() != null) outFile.getParentFile().mkdirs();
                        sftpChannel.get(remotePath, outFile.getAbsolutePath());
                        res.put("ok", true); res.put("path", outFile.getAbsolutePath()); res.put("size", outFile.length());
                    }
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void sftpUpload(String taskId, String localPath, String remotePath) {
            sftpExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    if (sftpChannel == null || !sftpChannel.isConnected()) { res.put("ok", false); res.put("error", "SFTP 未连接"); }
                    else { sftpChannel.put(localPath, remotePath); res.put("ok", true); }
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void sftpMkdir(String taskId, String remotePath) {
            sftpExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try { sftpChannel.mkdir(remotePath); res.put("ok", true); }
                catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void sftpDelete(String taskId, String remotePath, boolean isDir) {
            sftpExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    if (isDir) sftpChannel.rmdir(remotePath); else sftpChannel.rm(remotePath);
                    res.put("ok", true);
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void sftpRename(String taskId, String oldPath, String newPath) {
            sftpExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try { sftpChannel.rename(oldPath, newPath); res.put("ok", true); }
                catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void sshExec(String taskId, String command) {
            sftpExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    if (sshSession == null || !sshSession.isConnected()) { res.put("ok", false); res.put("error", "SSH 未连接"); }
                    else {
                        ChannelExec exec = (ChannelExec) sshSession.openChannel("exec");
                        exec.setCommand(command);
                        ByteArrayOutputStream out = new ByteArrayOutputStream();
                        exec.setOutputStream(out); exec.setErrStream(out);
                        exec.connect(15000);
                        while (!exec.isClosed()) Thread.sleep(50);
                        res.put("ok", true); res.put("exitCode", exec.getExitStatus());
                        res.put("output", new String(out.toByteArray(), StandardCharsets.UTF_8));
                        exec.disconnect();
                    }
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void sftpDisconnect(String taskId) {
            sftpExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                if (sftpChannel != null) { try { sftpChannel.disconnect(); } catch (Exception ignored) {} sftpChannel = null; }
                if (sshSession != null) { try { sshSession.disconnect(); } catch (Exception ignored) {} sshSession = null; }
                try { res.put("ok", true); } catch (Exception ignored) {}
                postNetResult(taskId, res);
            });
        }

        // ==================== 远程 SMB 局域网共享客户端 ====================

        @JavascriptInterface
        public void smbConnect(String taskId, String configJson) {
            smbExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    closeSmbInternal();
                    JSONObject cfg = new JSONObject(configJson);
                    smbClient = new SMBClient();
                    smbConn = smbClient.connect(cfg.getString("host"), cfg.optInt("port", 445));
                    String user = cfg.optString("user", ""), pass = cfg.optString("pass", ""), domain = cfg.optString("domain", "");
                    AuthenticationContext ac = user.isEmpty()
                            ? AuthenticationContext.anonymous()
                            : new AuthenticationContext(user, pass.toCharArray(), domain);
                    smbSession = smbConn.authenticate(ac);
                    smbShare = (DiskShare) smbSession.connectShare(cfg.getString("share"));
                    res.put("ok", true);
                } catch (Exception e) {
                    closeSmbInternal();
                    try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
                }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void smbList(String taskId, String remotePath) {
            smbExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    if (smbShare == null) { res.put("ok", false); res.put("error", "SMB 共享未连接"); }
                    else {
                        String p = remotePath == null ? "" : remotePath.replace("/", "\\");
                        if (p.startsWith("\\")) p = p.substring(1);
                        JSONArray arr = new JSONArray();
                        for (FileIdBothDirectoryInformation info : smbShare.list(p)) {
                            String name = info.getFileName();
                            if (".".equals(name) || "..".equals(name)) continue;
                            boolean isDir = EnumWithValue.EnumUtils.isSet(
                                    info.getFileAttributes(), FileAttributes.FILE_ATTRIBUTE_DIRECTORY);
                            JSONObject item = new JSONObject();
                            item.put("name", name); item.put("isDir", isDir); item.put("size", info.getEndOfFile());
                            arr.put(item);
                        }
                        res.put("ok", true); res.put("files", arr);
                    }
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void smbDownload(String taskId, String remotePath, String localPath) {
            smbExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    if (smbShare == null) { res.put("ok", false); res.put("error", "SMB 未连接"); }
                    else {
                        String p = remotePath.replace("/", "\\");
                        if (p.startsWith("\\")) p = p.substring(1);
                        File outFile = new File(localPath);
                        if (outFile.getParentFile() != null) outFile.getParentFile().mkdirs();
                        try (com.hierynomus.smbj.share.File f = smbShare.openFile(p,
                                EnumSet.of(AccessMask.GENERIC_READ), null,
                                SMB2ShareAccess.ALL, SMB2CreateDisposition.FILE_OPEN, null);
                             InputStream is = f.getInputStream(); FileOutputStream fos = new FileOutputStream(outFile)) {
                            byte[] buf = new byte[8192]; int n;
                            while ((n = is.read(buf)) > 0) fos.write(buf, 0, n);
                        }
                        res.put("ok", true); res.put("path", outFile.getAbsolutePath()); res.put("size", outFile.length());
                    }
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void smbUpload(String taskId, String localPath, String remotePath) {
            smbExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    if (smbShare == null) { res.put("ok", false); res.put("error", "SMB 未连接"); }
                    else {
                        String p = remotePath.replace("/", "\\");
                        if (p.startsWith("\\")) p = p.substring(1);
                        try (com.hierynomus.smbj.share.File f = smbShare.openFile(p,
                                EnumSet.of(AccessMask.GENERIC_WRITE), null,
                                SMB2ShareAccess.ALL, SMB2CreateDisposition.FILE_OVERWRITE_IF, null);
                             OutputStream os = f.getOutputStream(); FileInputStream fis = new FileInputStream(new File(localPath))) {
                            byte[] buf = new byte[8192]; int n;
                            while ((n = fis.read(buf)) > 0) os.write(buf, 0, n);
                        }
                        res.put("ok", true);
                    }
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void smbMkdir(String taskId, String remotePath) {
            smbExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    String p = remotePath.replace("/", "\\");
                    if (p.startsWith("\\")) p = p.substring(1);
                    smbShare.mkdir(p); res.put("ok", true);
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void smbDelete(String taskId, String remotePath, boolean isDir) {
            smbExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    String p = remotePath.replace("/", "\\");
                    if (p.startsWith("\\")) p = p.substring(1);
                    if (isDir) smbShare.rmdir(p, true); else smbShare.rm(p);
                    res.put("ok", true);
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void smbDisconnect(String taskId) {
            smbExecutor.execute(() -> {
                closeSmbInternal();
                JSONObject res = new JSONObject();
                try { res.put("ok", true); } catch (Exception ignored) {}
                postNetResult(taskId, res);
            });
        }

        // ==================== 远程 NFSv3 客户端 ====================

        @JavascriptInterface
        public void nfsConnect(String taskId, String configJson) {
            nfsExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    JSONObject cfg = new JSONObject(configJson);
                    String host = cfg.getString("host");
                    String exportPath = cfg.getString("exportPath");
                    int uid = cfg.optInt("uid", 0);
                    int gid = cfg.optInt("gid", 0);
                    nfsClient = new Nfs3(host, exportPath, new CredentialUnix(uid, gid, null), 0);
                    res.put("ok", true);
                } catch (Exception e) {
                    nfsClient = null;
                    try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
                }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void nfsList(String taskId, String remotePath) {
            nfsExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    if (nfsClient == null) { res.put("ok", false); res.put("error", "NFS 未连接"); }
                    else {
                        String p = (remotePath == null || remotePath.trim().isEmpty()) ? "/" : remotePath;
                        Nfs3File dir = new Nfs3File(nfsClient, p);
                        List<Nfs3File> list = dir.listFiles();
                        JSONArray arr = new JSONArray();
                        if (list != null) {
                            for (Nfs3File f : list) {
                                String name = f.getName();
                                if (".".equals(name) || "..".equals(name)) continue;
                                JSONObject item = new JSONObject();
                                item.put("name", name);
                                item.put("isDir", f.isDirectory());
                                item.put("size", f.length());
                                arr.put(item);
                            }
                        }
                        res.put("ok", true); res.put("files", arr);
                    }
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void nfsDownload(String taskId, String remotePath, String localPath) {
            nfsExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    if (nfsClient == null) { res.put("ok", false); res.put("error", "NFS 未连接"); }
                    else {
                        Nfs3File rf = new Nfs3File(nfsClient, remotePath);
                        File outFile = new File(localPath);
                        if (outFile.getParentFile() != null) outFile.getParentFile().mkdirs();
                        try (NfsFileInputStream nis = new NfsFileInputStream(rf);
                             FileOutputStream fos = new FileOutputStream(outFile)) {
                            byte[] buf = new byte[8192]; int n;
                            while ((n = nis.read(buf)) > 0) fos.write(buf, 0, n);
                        }
                        res.put("ok", true); res.put("path", outFile.getAbsolutePath()); res.put("size", outFile.length());
                    }
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void nfsUpload(String taskId, String localPath, String remotePath) {
            nfsExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try {
                    if (nfsClient == null) { res.put("ok", false); res.put("error", "NFS 未连接"); }
                    else {
                        Nfs3File rf = new Nfs3File(nfsClient, remotePath);
                        try (FileInputStream fis = new FileInputStream(new File(localPath));
                             NfsFileOutputStream nos = new NfsFileOutputStream(rf)) {
                            byte[] buf = new byte[8192]; int n;
                            while ((n = fis.read(buf)) > 0) nos.write(buf, 0, n);
                        }
                        res.put("ok", true);
                    }
                } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void nfsMkdir(String taskId, String remotePath) {
            nfsExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try { new Nfs3File(nfsClient, remotePath).mkdir(); res.put("ok", true); }
                catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void nfsDelete(String taskId, String remotePath) {
            nfsExecutor.execute(() -> {
                JSONObject res = new JSONObject();
                try { new Nfs3File(nfsClient, remotePath).delete(); res.put("ok", true); }
                catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
                postNetResult(taskId, res);
            });
        }

        @JavascriptInterface
        public void nfsDisconnect(String taskId) {
            nfsExecutor.execute(() -> {
                nfsClient = null;
                JSONObject res = new JSONObject();
                try { res.put("ok", true); } catch (Exception ignored) {}
                postNetResult(taskId, res);
            });
        }

        // ==================== 本地 WebDAV & FTP 服务端 ====================

        @JavascriptInterface
        public String startWebDavServer(int port, String rootDir, String username, String password) {
            JSONObject res = new JSONObject();
            try {
                if (webDavServer != null) { webDavServer.stop(); webDavServer = null; }
                int p = port > 1024 ? port : 8080;
                String dir = (rootDir == null || rootDir.trim().isEmpty())
                        ? Environment.getExternalStorageDirectory().getAbsolutePath() : rootDir.trim();
                webDavServer = new LocalWebDavServer(p, new File(dir), username, password);
                webDavServer.start();
                res.put("ok", true); res.put("port", p); res.put("rootDir", dir);
            } catch (Exception e) {
                webDavServer = null;
                try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
            }
            return res.toString();
        }

        @JavascriptInterface
        public String stopWebDavServer() {
            JSONObject res = new JSONObject();
            if (webDavServer != null) { webDavServer.stop(); webDavServer = null; }
            try { res.put("ok", true); } catch (Exception ignored) {}
            return res.toString();
        }

        @JavascriptInterface
        public String startFtpServer(int port, String rootDir, String username, String password) {
            JSONObject res = new JSONObject();
            try {
                if (ftpServer != null) { ftpServer.stop(); ftpServer = null; }
                int p = port > 1024 ? port : 2121;
                String dir = (rootDir == null || rootDir.trim().isEmpty())
                        ? Environment.getExternalStorageDirectory().getAbsolutePath() : rootDir.trim();
                ftpServer = new LocalFtpServer(p, new File(dir), username, password);
                ftpServer.start();
                res.put("ok", true); res.put("port", p); res.put("rootDir", dir);
            } catch (Exception e) {
                ftpServer = null;
                try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
            }
            return res.toString();
        }

        @JavascriptInterface
        public String stopFtpServer() {
            JSONObject res = new JSONObject();
            if (ftpServer != null) { ftpServer.stop(); ftpServer = null; }
            try { res.put("ok", true); } catch (Exception ignored) {}
            return res.toString();
        }

        @JavascriptInterface
        public String getServerStatus() {
            JSONObject res = new JSONObject();
            try {
                res.put("webdavRunning", webDavServer != null && webDavServer.isRunning());
                res.put("webdavPort", webDavServer != null ? webDavServer.port : 0);
                res.put("webdavRoot", webDavServer != null ? webDavServer.rootDir.getAbsolutePath() : "");
                res.put("ftpRunning", ftpServer != null && ftpServer.isRunning());
                res.put("ftpPort", ftpServer != null ? ftpServer.port : 0);
                res.put("ftpRoot", ftpServer != null ? ftpServer.rootDir.getAbsolutePath() : "");
                res.put("keepAliveRunning", KeepAliveService.running);
                res.put("floatingRunning", FloatingWindowService.running);
            } catch (Exception ignored) {}
            return res.toString();
        }
    }

    private void closeSmbInternal() {
        if (smbShare != null) { try { smbShare.close(); } catch (Exception ignored) {} smbShare = null; }
        if (smbSession != null) { try { smbSession.close(); } catch (Exception ignored) {} smbSession = null; }
        if (smbConn != null) { try { smbConn.close(); } catch (Exception ignored) {} smbConn = null; }
        if (smbClient != null) { try { smbClient.close(); } catch (Exception ignored) {} smbClient = null; }
    }

    private void stopProgressPoll() {
        if (videoProgressTask != null) {
            mainHandler.removeCallbacks(videoProgressTask);
            videoProgressTask = null;
        }
    }

    private void cancelVideoInternal() {
        stopProgressPoll();
        if (activeTransformer != null) {
            try { activeTransformer.cancel(); } catch (Exception ignored) {}
            activeTransformer = null;
        }
    }

    // ==================== Lightweight Local WebDAV Server ====================

    private static class LocalWebDavServer {
        final int port; final File rootDir;
        private final String username, password;
        private ServerSocket serverSocket;
        private volatile boolean running;

        LocalWebDavServer(int port, File rootDir, String username, String password) {
            this.port = port; this.rootDir = rootDir;
            this.username = username != null ? username : "";
            this.password = password != null ? password : "";
        }

        void start() throws Exception {
            serverSocket = new ServerSocket(port);
            running = true;
            Thread t = new Thread(() -> {
                while (running) {
                    try {
                        Socket client = serverSocket.accept();
                        new Thread(() -> handleClient(client)).start();
                    } catch (Exception e) { if (running) break; }
                }
            });
            t.setDaemon(true); t.start();
        }

        void stop() { running = false; if (serverSocket != null) { try { serverSocket.close(); } catch (Exception ignored) {} } }
        boolean isRunning() { return running; }

        private void handleClient(Socket socket) {
            try (Socket s = socket) {
                BufferedInputStream in = new BufferedInputStream(s.getInputStream());
                OutputStream out = new BufferedOutputStream(s.getOutputStream());
                String requestLine = readLine(in);
                if (requestLine == null || requestLine.isEmpty()) return;
                String[] parts = requestLine.split(" ");
                if (parts.length < 2) return;
                String method = parts[0].toUpperCase(Locale.US), rawPath = parts[1];
                int qIdx = rawPath.indexOf('?');
                if (qIdx >= 0) rawPath = rawPath.substring(0, qIdx);

                Map<String, String> headers = new HashMap<>();
                String line;
                while ((line = readLine(in)) != null && !line.isEmpty()) {
                    int colon = line.indexOf(':');
                    if (colon > 0) headers.put(line.substring(0, colon).trim().toLowerCase(Locale.US), line.substring(colon + 1).trim());
                }

                if (!username.isEmpty() || !password.isEmpty()) {
                    String expected = "Basic " + Base64.encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
                    if (!expected.equals(headers.get("authorization"))) {
                        writeResponse(out, "401 Unauthorized", "WWW-Authenticate: Basic realm=\"WebDAV\"\r\nContent-Length: 0\r\n\r\n", null);
                        return;
                    }
                }

                File target = resolvePath(rawPath);
                if (target == null) { writeResponse(out, "403 Forbidden", "Content-Length: 0\r\n\r\n", null); return; }

                switch (method) {
                    case "OPTIONS":
                        writeResponse(out, "200 OK", "Allow: OPTIONS, GET, HEAD, PUT, DELETE, PROPFIND, MKCOL, MOVE, COPY\r\nDAV: 1, 2\r\nMS-Author-Via: DAV\r\nContent-Length: 0\r\n\r\n", null);
                        break;
                    case "PROPFIND": handlePropfind(out, rawPath, target, headers); break;
                    case "GET": case "HEAD": handleGet(out, target, headers, "HEAD".equals(method)); break;
                    case "PUT": handlePut(in, out, target, headers); break;
                    case "MKCOL":
                        if (target.exists()) writeResponse(out, "405 Method Not Allowed", "Content-Length: 0\r\n\r\n", null);
                        else if (target.mkdirs()) writeResponse(out, "201 Created", "Content-Length: 0\r\n\r\n", null);
                        else writeResponse(out, "409 Conflict", "Content-Length: 0\r\n\r\n", null);
                        break;
                    case "DELETE":
                        if (!target.exists()) writeResponse(out, "404 Not Found", "Content-Length: 0\r\n\r\n", null);
                        else { deleteRec(target); writeResponse(out, "204 No Content", "Content-Length: 0\r\n\r\n", null); }
                        break;
                    case "MOVE": case "COPY": handleMoveOrCopy(out, target, headers.get("destination"), "MOVE".equals(method)); break;
                    default: writeResponse(out, "501 Not Implemented", "Content-Length: 0\r\n\r\n", null); break;
                }
            } catch (Exception ignored) {}
        }

        private File resolvePath(String rawPath) {
            try {
                String decoded = URLDecoder.decode(rawPath, "UTF-8");
                if (!decoded.startsWith("/")) decoded = "/" + decoded;
                File f = new File(rootDir, decoded.substring(1));
                String rootCanon = rootDir.getCanonicalPath(), targetCanon = f.getCanonicalPath();
                if (!targetCanon.equals(rootCanon) && !targetCanon.startsWith(rootCanon + File.separator)) return null;
                return f;
            } catch (Exception e) { return null; }
        }

        private void handlePropfind(OutputStream out, String rawPath, File target, Map<String, String> headers) throws Exception {
            if (!target.exists()) { writeResponse(out, "404 Not Found", "Content-Length: 0\r\n\r\n", null); return; }
            String depth = headers.getOrDefault("depth", "1");
            StringBuilder xml = new StringBuilder("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<D:multistatus xmlns:D=\"DAV:\">\n");
            String baseHref = rawPath.isEmpty() ? "/" : rawPath;
            if (target.isDirectory() && !baseHref.endsWith("/")) baseHref += "/";
            appendPropResponse(xml, baseHref, target);
            if (target.isDirectory() && !"0".equals(depth)) {
                File[] children = target.listFiles();
                if (children != null) for (File c : children) appendPropResponse(xml, baseHref + encodeSegment(c.getName()) + (c.isDirectory() ? "/" : ""), c);
            }
            xml.append("</D:multistatus>");
            byte[] data = xml.toString().getBytes(StandardCharsets.UTF_8);
            writeResponse(out, "207 Multi-Status", "Content-Type: application/xml; charset=utf-8\r\nContent-Length: " + data.length + "\r\n\r\n", data);
        }

        private void appendPropResponse(StringBuilder xml, String href, File f) {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US);
            sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
            xml.append("  <D:response>\n    <D:href>").append(escapeXml(href)).append("</D:href>\n");
            xml.append("    <D:propstat>\n      <D:prop>\n        <D:displayname>").append(escapeXml(f.getName())).append("</D:displayname>\n");
            xml.append("        <D:getlastmodified>").append(sdf.format(new Date(f.lastModified()))).append("</D:getlastmodified>\n");
            if (f.isDirectory()) xml.append("        <D:resourcetype><D:collection/></D:resourcetype>\n");
            else xml.append("        <D:resourcetype/>\n        <D:getcontentlength>").append(f.length()).append("</D:getcontentlength>\n");
            xml.append("      </D:prop>\n      <D:status>HTTP/1.1 200 OK</D:status>\n    </D:propstat>\n  </D:response>\n");
        }

        private void handleGet(OutputStream out, File target, Map<String, String> headers, boolean headOnly) throws Exception {
            if (!target.exists()) { writeResponse(out, "404 Not Found", "Content-Length: 0\r\n\r\n", null); return; }
            if (target.isDirectory()) {
                byte[] b = "WebDAV Server Running".getBytes(StandardCharsets.UTF_8);
                writeResponse(out, "200 OK", "Content-Type: text/plain\r\nContent-Length: " + b.length + "\r\n\r\n", headOnly ? null : b);
                return;
            }
            long len = target.length(), start = 0, end = len - 1;
            boolean partial = false;
            String range = headers.get("range");
            if (range != null && range.startsWith("bytes=")) {
                partial = true;
                String[] r = range.substring(6).split("-");
                start = r[0].isEmpty() ? 0 : Long.parseLong(r[0]);
                if (r.length > 1 && !r[1].isEmpty()) end = Long.parseLong(r[1]);
                if (end >= len) end = len - 1;
            }
            long contentLen = Math.max(0, end - start + 1);
            StringBuilder hdr = new StringBuilder();
            hdr.append("Accept-Ranges: bytes\r\nContent-Type: application/octet-stream\r\nContent-Length: ").append(contentLen).append("\r\n");
            if (partial) hdr.append("Content-Range: bytes ").append(start).append("-").append(end).append("/").append(len).append("\r\n");
            hdr.append("\r\n");
            out.write(("HTTP/1.1 " + (partial ? "206 Partial Content" : "200 OK") + "\r\n" + hdr).getBytes(StandardCharsets.US_ASCII));
            if (!headOnly && contentLen > 0) {
                try (RandomAccessFile raf = new RandomAccessFile(target, "r")) {
                    raf.seek(start);
                    byte[] buf = new byte[8192]; long rem = contentLen;
                    while (rem > 0) { int n = raf.read(buf, 0, (int) Math.min(buf.length, rem)); if (n <= 0) break; out.write(buf, 0, n); rem -= n; }
                }
            }
            out.flush();
        }

        private void handlePut(InputStream in, OutputStream out, File target, Map<String, String> headers) throws Exception {
            if (target.getParentFile() != null && !target.getParentFile().exists()) target.getParentFile().mkdirs();
            String te = headers.get("transfer-encoding");
            try (FileOutputStream fos = new FileOutputStream(target)) {
                if (te != null && te.toLowerCase(Locale.US).contains("chunked")) {
                    while (true) {
                        String sizeLine = readLine(in);
                        if (sizeLine == null) break;
                        int semi = sizeLine.indexOf(';');
                        if (semi >= 0) sizeLine = sizeLine.substring(0, semi);
                        int chunkSize = Integer.parseInt(sizeLine.trim(), 16);
                        if (chunkSize == 0) { readLine(in); break; }
                        byte[] buf = new byte[8192]; int rem = chunkSize;
                        while (rem > 0) { int n = in.read(buf, 0, Math.min(buf.length, rem)); if (n <= 0) break; fos.write(buf, 0, n); rem -= n; }
                        readLine(in);
                    }
                } else {
                    long rem = Long.parseLong(headers.getOrDefault("content-length", "0"));
                    byte[] buf = new byte[8192];
                    while (rem > 0) { int n = in.read(buf, 0, (int) Math.min(buf.length, rem)); if (n <= 0) break; fos.write(buf, 0, n); rem -= n; }
                }
            }
            writeResponse(out, "201 Created", "Content-Length: 0\r\n\r\n", null);
        }

        private void handleMoveOrCopy(OutputStream out, File src, String destHeader, boolean isMove) throws Exception {
            if (!src.exists() || destHeader == null) { writeResponse(out, "404 Not Found", "Content-Length: 0\r\n\r\n", null); return; }
            String destPath = Uri.parse(destHeader).getPath();
            File dest = resolvePath(destPath != null ? destPath : "/");
            if (dest == null) { writeResponse(out, "403 Forbidden", "Content-Length: 0\r\n\r\n", null); return; }
            if (isMove) {
                boolean ok = src.renameTo(dest);
                writeResponse(out, ok ? "201 Created" : "500 Internal Server Error", "Content-Length: 0\r\n\r\n", null);
            } else {
                copyRec(src, dest);
                writeResponse(out, "201 Created", "Content-Length: 0\r\n\r\n", null);
            }
        }

        private void copyRec(File src, File dst) throws Exception {
            if (src.isDirectory()) {
                dst.mkdirs();
                File[] children = src.listFiles();
                if (children != null) for (File c : children) copyRec(c, new File(dst, c.getName()));
            } else {
                try (FileInputStream fis = new FileInputStream(src); FileOutputStream fos = new FileOutputStream(dst)) {
                    byte[] buf = new byte[8192]; int n;
                    while ((n = fis.read(buf)) > 0) fos.write(buf, 0, n);
                }
            }
        }

        private void deleteRec(File f) {
            if (f.isDirectory()) {
                File[] children = f.listFiles();
                if (children != null) for (File c : children) deleteRec(c);
            }
            f.delete();
        }

        private String readLine(InputStream in) throws Exception {
            ByteArrayOutputStream baos = new ByteArrayOutputStream(); int b;
            while ((b = in.read()) != -1) { if (b == '\n') break; if (b != '\r') baos.write(b); }
            if (b == -1 && baos.size() == 0) return null;
            return baos.toString("UTF-8");
        }

        private void writeResponse(OutputStream out, String status, String headers, byte[] body) throws Exception {
            out.write(("HTTP/1.1 " + status + "\r\n" + headers).getBytes(StandardCharsets.US_ASCII));
            if (body != null) out.write(body);
            out.flush();
        }

        private String encodeSegment(String s) throws Exception { return URLEncoder.encode(s, "UTF-8").replace("+", "%20"); }
        private String escapeXml(String s) { return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&apos;"); }
    }

    // ==================== Lightweight Local FTP Server ====================

    private static class LocalFtpServer {
        final int port; final File rootDir;
        private final String username, password;
        private ServerSocket serverSocket;
        private volatile boolean running;

        LocalFtpServer(int port, File rootDir, String username, String password) {
            this.port = port; this.rootDir = rootDir;
            this.username = username != null ? username : "";
            this.password = password != null ? password : "";
        }

        void start() throws Exception {
            serverSocket = new ServerSocket(port);
            running = true;
            Thread t = new Thread(() -> {
                while (running) {
                    try { Socket client = serverSocket.accept(); new Thread(() -> handleClient(client)).start(); }
                    catch (Exception e) { if (running) break; }
                }
            });
            t.setDaemon(true); t.start();
        }

        void stop() { running = false; if (serverSocket != null) { try { serverSocket.close(); } catch (Exception ignored) {} } }
        boolean isRunning() { return running; }

        private void handleClient(Socket socket) {
            ServerSocket pasvSocket = null;
            try (Socket s = socket) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
                OutputStream out = s.getOutputStream();
                send(out, "220 Android FTP Server Ready");
                String curDir = "/", user = "", renameFrom = null, activeHost = null;
                boolean authed = username.isEmpty() && password.isEmpty();
                int activePort = -1;

                String line;
                while ((line = reader.readLine()) != null) {
                    int sp = line.indexOf(' ');
                    String cmd = (sp >= 0 ? line.substring(0, sp) : line).toUpperCase(Locale.US).trim();
                    String arg = sp >= 0 ? line.substring(sp + 1).trim() : "";

                    if ("USER".equals(cmd)) {
                        user = arg;
                        if (username.isEmpty() && password.isEmpty()) { authed = true; send(out, "230 Logged in"); }
                        else send(out, "331 Password required");
                    } else if ("PASS".equals(cmd)) {
                        if (username.isEmpty() || (username.equals(user) && password.equals(arg))) { authed = true; send(out, "230 Logged in"); }
                        else send(out, "530 Login incorrect");
                    } else if ("QUIT".equals(cmd)) { send(out, "221 Goodbye"); break; }
                    else if ("NOOP".equals(cmd)) send(out, "200 OK");
                    else if ("SYST".equals(cmd)) send(out, "215 UNIX Type: L8");
                    else if ("FEAT".equals(cmd)) send(out, "211-Features:\r\n UTF8\r\n SIZE\r\n PASV\r\n211 End");
                    else if ("OPTS".equals(cmd) || "TYPE".equals(cmd)) send(out, "200 OK");
                    else if (!authed) send(out, "530 Not logged in");
                    else if ("PWD".equals(cmd) || "XPWD".equals(cmd)) send(out, "257 \"" + curDir + "\" is current directory");
                    else if ("CWD".equals(cmd)) {
                        String next = combinePath(curDir, arg); File f = toFile(next);
                        if (f != null && f.isDirectory()) { curDir = next; send(out, "250 Directory changed"); }
                        else send(out, "550 Directory not found");
                    } else if ("CDUP".equals(cmd)) {
                        int idx = curDir.lastIndexOf('/');
                        curDir = idx <= 0 ? "/" : curDir.substring(0, idx);
                        send(out, "250 OK");
                    } else if ("PASV".equals(cmd)) {
                        if (pasvSocket != null) try { pasvSocket.close(); } catch (Exception ignored) {}
                        pasvSocket = new ServerSocket(0); pasvSocket.setSoTimeout(30000);
                        byte[] ip = s.getLocalAddress().getAddress(); int p = pasvSocket.getLocalPort();
                        send(out, String.format(Locale.US, "227 Entering Passive Mode (%d,%d,%d,%d,%d,%d)",
                                ip[0] & 0xFF, ip[1] & 0xFF, ip[2] & 0xFF, ip[3] & 0xFF, p >> 8, p & 0xFF));
                    } else if ("PORT".equals(cmd)) {
                        String[] p = arg.split(",");
                        activeHost = p[0] + "." + p[1] + "." + p[2] + "." + p[3];
                        activePort = (Integer.parseInt(p[4]) << 8) + Integer.parseInt(p[5]);
                        send(out, "200 PORT command successful");
                    } else if ("LIST".equals(cmd) || "NLST".equals(cmd)) {
                        String targetPath = (arg.isEmpty() || arg.startsWith("-")) ? curDir : combinePath(curDir, arg);
                        File dir = toFile(targetPath);
                        if (dir == null || !dir.exists()) send(out, "550 Not found");
                        else {
                            send(out, "150 Opening data connection");
                            try (Socket dataSock = openData(pasvSocket, activeHost, activePort)) {
                                pasvSocket = null; activeHost = null;
                                OutputStream dout = dataSock.getOutputStream();
                                File[] list = dir.isDirectory() ? dir.listFiles() : new File[]{dir};
                                if (list != null) {
                                    SimpleDateFormat df = new SimpleDateFormat("MMM dd HH:mm", Locale.US);
                                    for (File f : list) {
                                        String entry = "NLST".equals(cmd) ? f.getName() + "\r\n"
                                                : String.format(Locale.US, "%s 1 owner group %10d %s %s\r\n",
                                                f.isDirectory() ? "drwxr-xr-x" : "-rw-r--r--",
                                                f.length(), df.format(new Date(f.lastModified())), f.getName());
                                        dout.write(entry.getBytes(StandardCharsets.UTF_8));
                                    }
                                }
                                dout.flush();
                            }
                            send(out, "226 Transfer complete");
                        }
                    } else if ("RETR".equals(cmd)) {
                        File f = toFile(combinePath(curDir, arg));
                        if (f == null || !f.isFile()) send(out, "550 File not found");
                        else {
                            send(out, "150 Opening data connection");
                            try (Socket dataSock = openData(pasvSocket, activeHost, activePort); FileInputStream fis = new FileInputStream(f)) {
                                pasvSocket = null; activeHost = null;
                                OutputStream dout = dataSock.getOutputStream();
                                byte[] buf = new byte[8192]; int n;
                                while ((n = fis.read(buf)) > 0) dout.write(buf, 0, n);
                                dout.flush();
                            }
                            send(out, "226 Transfer complete");
                        }
                    } else if ("STOR".equals(cmd)) {
                        File f = toFile(combinePath(curDir, arg));
                        if (f == null) send(out, "550 Invalid path");
                        else {
                            if (f.getParentFile() != null) f.getParentFile().mkdirs();
                            send(out, "150 Opening data connection");
                            try (Socket dataSock = openData(pasvSocket, activeHost, activePort); FileOutputStream fos = new FileOutputStream(f)) {
                                pasvSocket = null; activeHost = null;
                                InputStream din = dataSock.getInputStream();
                                byte[] buf = new byte[8192]; int n;
                                while ((n = din.read(buf)) > 0) fos.write(buf, 0, n);
                            }
                            send(out, "226 Transfer complete");
                        }
                    } else if ("SIZE".equals(cmd)) {
                        File f = toFile(combinePath(curDir, arg));
                        send(out, (f != null && f.isFile()) ? ("213 " + f.length()) : "550 File not found");
                    } else if ("MKD".equals(cmd) || "XMKD".equals(cmd)) {
                        File f = toFile(combinePath(curDir, arg));
                        send(out, (f != null && f.mkdirs()) ? "257 Directory created" : "550 Failed");
                    } else if ("DELE".equals(cmd)) {
                        File f = toFile(combinePath(curDir, arg));
                        send(out, (f != null && f.isFile() && f.delete()) ? "250 Deleted" : "550 Failed");
                    } else if ("RMD".equals(cmd) || "XRMD".equals(cmd)) {
                        File f = toFile(combinePath(curDir, arg));
                        send(out, (f != null && deleteRec(f)) ? "250 Removed" : "550 Failed");
                    } else if ("RNFR".equals(cmd)) {
                        renameFrom = combinePath(curDir, arg); send(out, "350 Ready for RNTO");
                    } else if ("RNTO".equals(cmd)) {
                        File src = renameFrom != null ? toFile(renameFrom) : null;
                        File dst = toFile(combinePath(curDir, arg));
                        renameFrom = null;
                        send(out, (src != null && dst != null && src.renameTo(dst)) ? "250 Renamed" : "550 Failed");
                    } else send(out, "502 Command not implemented");
                }
            } catch (Exception ignored) {
            } finally {
                if (pasvSocket != null) try { pasvSocket.close(); } catch (Exception ignored) {}
            }
        }

        private Socket openData(ServerSocket pasv, String host, int port) throws Exception {
            if (pasv != null) { Socket ds = pasv.accept(); pasv.close(); return ds; }
            return new Socket(host, port);
        }

        private void send(OutputStream out, String msg) throws Exception { out.write((msg + "\r\n").getBytes(StandardCharsets.UTF_8)); out.flush(); }
        private String combinePath(String cur, String arg) { return arg.startsWith("/") ? normalize(arg) : normalize(cur + "/" + arg); }

        private String normalize(String p) {
            List<String> stack = new ArrayList<>();
            for (String seg : p.split("/")) {
                if (seg.isEmpty() || ".".equals(seg)) continue;
                if ("..".equals(seg)) { if (!stack.isEmpty()) stack.remove(stack.size() - 1); }
                else stack.add(seg);
            }
            return "/" + String.join("/", stack);
        }

        private File toFile(String virtualPath) {
            try {
                File f = new File(rootDir, virtualPath.substring(1));
                String rc = rootDir.getCanonicalPath(), tc = f.getCanonicalPath();
                if (!tc.equals(rc) && !tc.startsWith(rc + File.separator)) return null;
                return f;
            } catch (Exception e) { return null; }
        }

        private boolean deleteRec(File f) {
            if (f.isDirectory()) {
                File[] children = f.listFiles();
                if (children != null) for (File c : children) deleteRec(c);
            }
            return f.delete();
        }
    }

    private boolean systemIsDark() {
        return (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }

    private ProgressBar buildProgressBar() {
        ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100); bar.setProgressTintList(ColorStateList.valueOf(color)); bar.setVisibility(View.GONE);
        bar.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(4), Gravity.TOP));
        return bar;
    }

    private View buildErrorView() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL); layout.setGravity(Gravity.CENTER);
        layout.setPadding(dp(32), dp(32), dp(32), dp(32)); layout.setClickable(true); layout.setVisibility(View.GONE);
        TypedArray attrs = obtainStyledAttributes(new int[] {android.R.attr.colorBackground});
        layout.setBackgroundColor(attrs.getColor(0, Color.WHITE)); attrs.recycle();

        TextView title = new TextView(this); title.setText("Can't reach this page"); title.setTextSize(20); title.setGravity(Gravity.CENTER);
        layout.addView(title);
        TextView hint = new TextView(this); hint.setText("Check your connection and try again."); hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, dp(8), 0, dp(24)); layout.addView(hint);

        Button retry = new Button(this); retry.setText("Retry"); retry.setTextColor(barTextColor);
        retry.setBackgroundTintList(ColorStateList.valueOf(color));
        retry.setOnClickListener(view -> { if (failedUrl != null) webView.loadUrl(failedUrl); });
        layout.addView(retry, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return layout;
    }

    private void setBarsHidden(boolean on) {
        immersive = on;
        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(!on);
            WindowInsetsController controller = window.getInsetsController();
            if (controller == null) return;
            if (on) {
                controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                controller.hide(WindowInsets.Type.systemBars());
            } else controller.show(WindowInsets.Type.systemBars());
        } else {
            window.getDecorView().setSystemUiVisibility(on ? LEGACY_IMMERSIVE_FLAGS : 0);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && immersive && Build.VERSION.SDK_INT < 30) {
            getWindow().getDecorView().setSystemUiVisibility(LEGACY_IMMERSIVE_FLAGS);
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (Build.VERSION.SDK_INT >= 33 && "system".equals(darkMode) && systemIsDark() != dark) recreate();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (!showReload) return false;
        MenuItem item = menu.add(Menu.NONE, MENU_RELOAD, Menu.NONE, "Reload");
        Drawable icon = getDrawable(R.drawable.ic_reload).mutate();
        icon.setTint(barTextColor); item.setIcon(icon);
        item.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == MENU_RELOAD) {
            if (failedUrl != null) webView.loadUrl(failedUrl); else webView.reload();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private static boolean sameSite(String host, String site) {
        if (host == null || site == null) return false;
        String a = host.startsWith("www.") ? host.substring(4) : host;
        String b = site.startsWith("www.") ? site.substring(4) : site;
        return a.equals(b) || a.endsWith("." + b) || b.endsWith("." + a);
    }

    private boolean openExternally(Uri uri) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, uri)); return true; }
        catch (ActivityNotFoundException e) { return false; }
    }

    private class Client extends WebViewClient {
        private final WebViewAssetLoader loader;
        Client(WebViewAssetLoader loader) { this.loader = loader; }

        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            if (loader != null) {
                WebResourceResponse response = loader.shouldInterceptRequest(request.getUrl());
                if (response != null) return response;
            }
            return super.shouldInterceptRequest(view, request);
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            Uri uri = request.getUrl(); String scheme = uri.getScheme();
            if (!"http".equals(scheme) && !"https".equals(scheme)) { openExternally(uri); return true; }
            if (externalLinks && loadedHost != null && request.isForMainFrame()
                    && !sameSite(uri.getHost(), startHost) && !sameSite(uri.getHost(), loadedHost)) {
                return openExternally(uri);
            }
            return false;
        }

        @Override public void onPageStarted(WebView view, String url, Bitmap favicon) { failedUrl = null; }

        @Override
        public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
            if (errorView != null && request.isForMainFrame()) {
                failedUrl = request.getUrl().toString(); errorView.setVisibility(View.VISIBLE);
            }
        }

        @Override
        public void onPageCommitVisible(WebView view, String url) {
            if (failedUrl != null) return;
            if (loadedHost == null) loadedHost = Uri.parse(url).getHost();
            if (loadingColor) webView.setBackgroundColor(dark ? Color.BLACK : Color.WHITE);
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            downloads.trackNames();
            if (errorView != null && failedUrl == null) errorView.setVisibility(View.GONE);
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
                            && checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) needed.add(Manifest.permission.CAMERA);
                    if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(res)
                            && checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) needed.add(Manifest.permission.RECORD_AUDIO);
                }
                if (needed.isEmpty()) request.grant(request.getResources());
                else { pendingWebPermissionRequest = request; requestPermissions(needed.toArray(new String[0]), REQUEST_WEB_PERMISSIONS); }
            });
        }

        @Override
        public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
            if (filesCallback != null) filesCallback.onReceiveValue(null);
            filesCallback = callback;
            Intent intent = params.createIntent();
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, params.getMode() == FileChooserParams.MODE_OPEN_MULTIPLE);
            try { startActivityForResult(intent, REQUEST_FILES); return true; }
            catch (ActivityNotFoundException e) { filesCallback = null; return false; }
        }

        @Override
        public void onShowCustomView(View view, CustomViewCallback callback) {
            if (videoView != null) { callback.onCustomViewHidden(); return; }
            videoView = view; videoCallback = callback;
            ((ViewGroup) getWindow().getDecorView()).addView(view, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            setBarsHidden(true); setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_FULL_USER);
        }

        @Override
        public void onHideCustomView() {
            if (videoView == null) return;
            ((ViewGroup) getWindow().getDecorView()).removeView(videoView);
            videoView = null; setBarsHidden(hideSystemBars); setRequestedOrientation(orientation);
            videoCallback.onCustomViewHidden(); videoCallback = null;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_WEB_PERMISSIONS && pendingWebPermissionRequest != null) {
            boolean allGranted = grantResults.length > 0;
            for (int r : grantResults) if (r != PackageManager.PERMISSION_GRANTED) { allGranted = false; break; }
            if (allGranted) pendingWebPermissionRequest.grant(pendingWebPermissionRequest.getResources());
            else pendingWebPermissionRequest.deny();
            pendingWebPermissionRequest = null;
            return;
        }
        if (requestCode == REQUEST_PERMISSIONS) {
            JSONObject obj = new JSONObject();
            try { for (int i = 0; i < permissions.length && i < grantResults.length; i++) obj.put(permissions[i], grantResults[i] == PackageManager.PERMISSION_GRANTED); }
            catch (Exception ignored) {}
            evalJs("window.__onAndroidPermissionResult && window.__onAndroidPermissionResult(" + obj + ")");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult scanResult = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (scanResult != null) {
            JSONObject res = new JSONObject();
            try {
                if (scanResult.getContents() != null) {
                    res.put("ok", true);
                    res.put("text", scanResult.getContents());
                    res.put("format", scanResult.getFormatName());
                } else {
                    res.put("ok", false);
                    res.put("error", "已取消扫码");
                }
            } catch (Exception ignored) {}
            evalJs("window.__onAndroidScan && window.__onAndroidScan(" + res + ")");
            return;
        }
        if (requestCode == REQUEST_CAMERA) { handleCameraResult(resultCode, data); return; }
        if (requestCode != REQUEST_FILES || filesCallback == null) { super.onActivityResult(requestCode, resultCode, data); return; }
        filesCallback.onReceiveValue(pickedFiles(resultCode, data));
        filesCallback = null;
    }

    private void handleCameraResult(int resultCode, Intent data) {
        JSONObject res = new JSONObject();
        try {
            if (resultCode != RESULT_OK) {
                if (pendingPhotoUri != null) { getContentResolver().delete(pendingPhotoUri, null, null); pendingPhotoUri = null; }
                res.put("ok", false); res.put("error", "已取消拍照");
                evalJs("window.__onAndroidPhoto && window.__onAndroidPhoto(" + res + ")");
                return;
            }
            Bitmap bmp = null;
            if (pendingPhotoUri != null) {
                try (InputStream is = getContentResolver().openInputStream(pendingPhotoUri)) {
                    BitmapFactory.Options opts = new BitmapFactory.Options(); opts.inSampleSize = 2;
                    bmp = BitmapFactory.decodeStream(is, null, opts);
                }
                getContentResolver().delete(pendingPhotoUri, null, null); pendingPhotoUri = null;
            } else if (data != null && data.getExtras() != null) bmp = (Bitmap) data.getExtras().get("data");
            if (bmp == null) { res.put("ok", false); res.put("error", "读取照片失败"); }
            else {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bmp.compress(Bitmap.CompressFormat.JPEG, 85, baos);
                byte[] jpeg = baos.toByteArray();
                File outFile = new File(getCacheDir(), "photo_" + System.currentTimeMillis() + ".jpg");
                try (FileOutputStream fos = new FileOutputStream(outFile)) { fos.write(jpeg); }
                res.put("ok", true); res.put("path", outFile.getAbsolutePath());
                res.put("dataUrl", "data:image/jpeg;base64," + Base64.encodeToString(jpeg, Base64.NO_WRAP));
            }
        } catch (Exception e) { try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {} }
        evalJs("window.__onAndroidPhoto && window.__onAndroidPhoto(" + res + ")");
    }

    private static Uri[] pickedFiles(int resultCode, Intent data) {
        if (resultCode != RESULT_OK || data == null) return null;
        List<Uri> uris = new ArrayList<>();
        ClipData clip = data.getClipData();
        if (clip != null) { for (int i = 0; i < clip.getItemCount(); i++) uris.add(clip.getItemAt(i).getUri()); }
        else if (data.getData() != null) uris.add(data.getData());
        return uris.isEmpty() ? null : uris.toArray(new Uri[0]);
    }

    private JSONObject readConfig() throws Exception {
        try (InputStream in = getAssets().open("config.json")) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[1024]; int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return new JSONObject(out.toString("UTF-8"));
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) { super.onSaveInstanceState(outState); webView.saveState(outState); }

    @Override
    protected void onDestroy() {
        activeInstance = null;
        cancelVideoInternal();
        if (tts != null) { tts.stop(); tts.shutdown(); tts = null; }
        if (speechRecognizer != null) { speechRecognizer.destroy(); speechRecognizer = null; }
        if (sensorManager != null) { for (SensorEventListener l : sensorListeners.values()) sensorManager.unregisterListener(l); sensorListeners.clear(); }
        if (mediaRecorder != null) { try { mediaRecorder.stop(); } catch (Exception ignored) {} mediaRecorder.release(); mediaRecorder = null; }
        if (webDavServer != null) { webDavServer.stop(); webDavServer = null; }
        if (ftpServer != null) { ftpServer.stop(); ftpServer = null; }
        if (activeGatt != null) { try { activeGatt.disconnect(); activeGatt.close(); } catch (Exception ignored) {} activeGatt = null; }
        if (btClassicSocket != null) { try { btClassicSocket.close(); } catch (Exception ignored) {} btClassicSocket = null; }
        usbReading = false; if (usbConn != null) { usbConn.close(); usbConn = null; }
        if (mediaSession != null) { mediaSession.release(); mediaSession = null; }
        for (Socket s : tcpSockets.values()) { try { s.close(); } catch (Exception ignored) {} }
        tcpSockets.clear();
        for (DatagramSocket ds : udpSockets.values()) ds.close();
        udpSockets.clear();
        for (SQLiteDatabase db : sqliteDbs.values()) { if (db.isOpen()) db.close(); }
        sqliteDbs.clear();
        ftpExecutor.execute(() -> { if (ftpClient != null && ftpClient.isConnected()) { try { ftpClient.disconnect(); } catch (Exception ignored) {} } });
        sftpExecutor.execute(() -> {
            if (sftpChannel != null) { try { sftpChannel.disconnect(); } catch (Exception ignored) {} }
            if (sshSession != null) { try { sshSession.disconnect(); } catch (Exception ignored) {} }
        });
        smbExecutor.execute(this::closeSmbInternal);
        netExecutor.shutdownNow(); ftpExecutor.shutdown(); sftpExecutor.shutdown(); smbExecutor.shutdown(); nfsExecutor.shutdown();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (videoView != null) webView.getWebChromeClient().onHideCustomView();
        else if (webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}
