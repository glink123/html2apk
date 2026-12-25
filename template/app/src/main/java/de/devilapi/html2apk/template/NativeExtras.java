package de.devilapi.html2apk.template;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.media.AudioAttributes;
import android.media.MediaScannerConnection;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Environment;
import android.os.PowerManager;
import android.os.StatFs;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.provider.OpenableColumns;
import android.provider.Settings;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class NativeExtras {
    private static final String PREF_KV = "html2apk_kv";
    private static final String CHANNEL_PROGRESS = "html2apk_progress";
    private static final String CHANNEL_ALARM = "html2apk_alarm";
    private static final List<String> pendingFiles = new ArrayList<>();

    private static BroadcastReceiver batteryReceiver;
    private static Ringtone activeRingtone;
    private static boolean alarmMinEnabled = false;
    private static int alarmMinLevel = 30;
    private static boolean alarmMaxEnabled = false;
    private static int alarmMaxLevel = 80;
    private static int lastAlarmedLevel = -1;

    private final Context context;
    private final WebView webView;
    private final ExecutorService executor = Executors.newCachedThreadPool();
    private PowerManager.WakeLock wakeLock;

    public NativeExtras(Context context, WebView webView) {
        this.context = context.getApplicationContext();
        this.webView = webView;
    }

    // ==================== 1. CPU 唤醒锁 (WakeLock) ====================
    @JavascriptInterface
    public boolean acquireWakeLock(int timeoutMinutes) {
        try {
            if (wakeLock == null) {
                PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
                wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "html2apk:TaskWakeLock");
                wakeLock.setReferenceCounted(false);
            }
            long ms = (timeoutMinutes <= 0 ? 60L : timeoutMinutes) * 60_000L;
            wakeLock.acquire(ms);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @JavascriptInterface
    public void releaseWakeLock() {
        try {
            if (wakeLock != null && wakeLock.isHeld()) wakeLock.release();
        } catch (Exception ignored) {}
    }

    // ==================== 2. 通知栏进度条 & 高优先级闹钟通知 ====================
    @JavascriptInterface
    public void showProgressNotification(int id, String title, String text, int progress, int max) {
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(CHANNEL_PROGRESS, "任务进度", NotificationManager.IMPORTANCE_LOW);
            ch.setSound(null, null);
            nm.createNotificationChannel(ch);
            builder = new Notification.Builder(context, CHANNEL_PROGRESS);
        } else {
            builder = new Notification.Builder(context);
        }
        builder.setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle(title != null ? title : "处理中")
                .setContentText(text != null ? text : "")
                .setOnlyAlertOnce(true)
                .setOngoing(max > 0 && progress < max);
        if (max > 0) builder.setProgress(max, Math.max(0, Math.min(progress, max)), false);
        else builder.setProgress(0, 0, true);
        nm.notify(id, builder.build());
    }

    @JavascriptInterface
    public void showAlarmNotification(int id, String title, String text) {
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(CHANNEL_ALARM, "电量闹钟提醒", NotificationManager.IMPORTANCE_HIGH);
            ch.enableVibration(true);
            nm.createNotificationChannel(ch);
            builder = new Notification.Builder(context, CHANNEL_ALARM);
        } else {
            builder = new Notification.Builder(context).setPriority(Notification.PRIORITY_HIGH);
        }
        Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        PendingIntent pi = launch != null ? PendingIntent.getActivity(
                context, id, launch, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE) : null;
        builder.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(title != null ? title : "电量提醒")
                .setContentText(text != null ? text : "")
                .setAutoCancel(true);
        if (pi != null) builder.setContentIntent(pi);
        nm.notify(id, builder.build());
    }

    @JavascriptInterface
    public void cancelNotification(int id) {
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.cancel(id);
    }

    // ==================== 3. 原生响铃 & 震动闹钟 ====================
    @JavascriptInterface
    public boolean playAlarmSound(boolean loop, boolean vibrate) {
        try {
            stopAlarmSound();
            Uri uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (uri == null) uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            if (uri == null) uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            activeRingtone = RingtoneManager.getRingtone(context, uri);
            if (activeRingtone != null) {
                activeRingtone.setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build());
                if (Build.VERSION.SDK_INT >= 28) activeRingtone.setLooping(loop);
                activeRingtone.play();
            }
            if (vibrate) vibratePattern(loop);
            return activeRingtone != null;
        } catch (Exception e) {
            return false;
        }
    }

    @JavascriptInterface
    public void stopAlarmSound() {
        try {
            if (activeRingtone != null && activeRingtone.isPlaying()) activeRingtone.stop();
        } catch (Exception ignored) {}
        activeRingtone = null;
        try {
            Vibrator v = getVibrator();
            if (v != null) v.cancel();
        } catch (Exception ignored) {}
    }

    private Vibrator getVibrator() {
        if (Build.VERSION.SDK_INT >= 31) {
            VibratorManager vm = (VibratorManager) context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            return vm != null ? vm.getDefaultVibrator() : null;
        }
        return (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
    }

    private void vibratePattern(boolean repeat) {
        Vibrator v = getVibrator();
        if (v == null || !v.hasVibrator()) return;
        long[] pattern = new long[]{0, 600, 400, 600, 400};
        int rep = repeat ? 0 : -1;
        if (Build.VERSION.SDK_INT >= 33) {
            v.vibrate(VibrationEffect.createWaveform(pattern, rep),
                    new VibrationAttributes.Builder().setUsage(VibrationAttributes.USAGE_ALARM).build());
        } else if (Build.VERSION.SDK_INT >= 26) {
            v.vibrate(VibrationEffect.createWaveform(pattern, rep));
        } else {
            v.vibrate(pattern, rep);
        }
    }

    // ==================== 4. 详细电池参数 & 实时电量监听 (30%-80% 闹钟) ====================
    @JavascriptInterface
    public String getBatteryDetails() {
        return buildBatteryJson(context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED))).toString();
    }

    private JSONObject buildBatteryJson(Intent bat) {
        JSONObject obj = new JSONObject();
        try {
            int level = -1;
            boolean charging = false;
            if (bat != null) {
                int raw = bat.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = bat.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                if (raw >= 0 && scale > 0) level = (raw * 100) / scale;
                int status = bat.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL;
                int plugged = bat.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
                String plugStr = plugged == BatteryManager.BATTERY_PLUGGED_AC ? "ac"
                        : plugged == BatteryManager.BATTERY_PLUGGED_USB ? "usb"
                        : plugged == BatteryManager.BATTERY_PLUGGED_WIRELESS ? "wireless" : "none";
                int temp = bat.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
                int volt = bat.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0);
                int health = bat.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN);
                String healthStr = health == BatteryManager.BATTERY_HEALTH_GOOD ? "good"
                        : health == BatteryManager.BATTERY_HEALTH_OVERHEAT ? "overheat"
                        : health == BatteryManager.BATTERY_HEALTH_DEAD ? "dead"
                        : health == BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE ? "over_voltage"
                        : health == BatteryManager.BATTERY_HEALTH_COLD ? "cold" : "unknown";

                obj.put("level", level);
                obj.put("charging", charging);
                obj.put("plugged", plugStr);
                obj.put("temperatureC", temp / 10.0);
                obj.put("voltageMv", volt);
                obj.put("health", healthStr);
                obj.put("technology", bat.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY));
                if (Build.VERSION.SDK_INT >= 34) {
                    obj.put("cycleCount", bat.getIntExtra(BatteryManager.EXTRA_CYCLE_COUNT, -1));
                }
            }

            BatteryManager bm = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
            double chargeMah = -1;
            if (bm != null) {
                int cc = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER);
                if (cc != Integer.MIN_VALUE && cc > 0) chargeMah = cc / 1000.0;
                int cNow = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW);
                int cAvg = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_AVERAGE);
                obj.put("chargeCounterMah", chargeMah);
                obj.put("currentNowUa", cNow != Integer.MIN_VALUE ? cNow : 0);
                obj.put("currentAvgUa", cAvg != Integer.MIN_VALUE ? cAvg : 0);
            }

            double designMah = -1;
            try {
                Class<?> cls = Class.forName("com.android.internal.os.PowerProfile");
                Object pp = cls.getConstructor(Context.class).newInstance(context);
                Object val = cls.getMethod("getBatteryCapacity").invoke(pp);
                if (val instanceof Double) designMah = (Double) val;
            } catch (Exception ignored) {}
            obj.put("designCapacityMah", designMah);

            double estFullMah = (chargeMah > 0 && level > 0) ? Math.round((chargeMah * 100.0 / level) * 10.0) / 10.0 : -1;
            obj.put("estimatedFullMah", estFullMah);
            if (estFullMah > 0 && designMah > 0) {
                obj.put("estimatedHealthPct", Math.round((estFullMah / designMah) * 1000.0) / 10.0);
            }
        } catch (Exception ignored) {}
        return obj;
    }

    @JavascriptInterface
    public void setBatteryAlarmThresholds(boolean minEnabled, int minPct, boolean maxEnabled, int maxPct) {
        alarmMinEnabled = minEnabled;
        alarmMinLevel = minPct;
        alarmMaxEnabled = maxEnabled;
        alarmMaxLevel = maxPct;
        lastAlarmedLevel = -1;
    }

    @JavascriptInterface
    public void startBatteryMonitor() {
        stopBatteryMonitor();
        batteryReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context c, Intent intent) {
                JSONObject info = buildBatteryJson(intent);
                int level = info.optInt("level", -1);
                boolean charging = info.optBoolean("charging", false);

                // 原生兜底：即使锁屏后台 WebView 休眠，达到 30%/80% 依然直接响铃提醒
                if (level >= 0 && level != lastAlarmedLevel) {
                    if (alarmMaxEnabled && charging && level >= alarmMaxLevel) {
                        lastAlarmedLevel = level;
                        playAlarmSound(true, true);
                        showAlarmNotification(2001, "充电上限提醒", "电量已充至 " + level + "%，请拔掉充电器");
                    } else if (alarmMinEnabled && !charging && level <= alarmMinLevel) {
                        lastAlarmedLevel = level;
                        playAlarmSound(true, true);
                        showAlarmNotification(2002, "低电量提醒", "电量已降至 " + level + "%，请及时充电");
                    }
                }
                if (webView != null) {
                    webView.post(() -> webView.evaluateJavascript(
                            "window.__onAndroidBattery && window.__onAndroidBattery(" + info + ");", null));
                }
            }
        };
        context.registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
    }

    @JavascriptInterface
    public void stopBatteryMonitor() {
        if (batteryReceiver != null) {
            try { context.unregisterReceiver(batteryReceiver); } catch (Exception ignored) {}
            batteryReceiver = null;
        }
    }

    // ==================== 5. 存储空间容量监控 ====================
    @JavascriptInterface
    public String getStorageStats() {
        JSONObject obj = new JSONObject();
        try {
            StatFs data = new StatFs(Environment.getDataDirectory().getPath());
            JSONObject internal = new JSONObject();
            internal.put("totalBytes", data.getTotalBytes());
            internal.put("availableBytes", data.getAvailableBytes());
            internal.put("freeBytes", data.getFreeBytes());
            obj.put("internal", internal);

            StatFs ext = new StatFs(Environment.getExternalStorageDirectory().getPath());
            JSONObject external = new JSONObject();
            external.put("totalBytes", ext.getTotalBytes());
            external.put("availableBytes", ext.getAvailableBytes());
            external.put("freeBytes", ext.getFreeBytes());
            obj.put("external", external);
        } catch (Exception e) {
            try { obj.put("error", e.getMessage()); } catch (Exception ignored) {}
        }
        return obj.toString();
    }

    // ==================== 6. Root Shell 接口 (读 UFS SMART / BMS 底层节点) ====================
    @JavascriptInterface
    public String runRootShell(String cmd) {
        JSONObject res = new JSONObject();
        Process proc = null;
        try {
            proc = new ProcessBuilder("su").start();
            try (DataOutputStream os = new DataOutputStream(proc.getOutputStream())) {
                os.write(((cmd != null ? cmd : "") + "\nexit\n").getBytes(StandardCharsets.UTF_8));
                os.flush();
            }
            StringBuilder out = new StringBuilder();
            StringBuilder err = new StringBuilder();
            Process pRef = proc;
            Thread tOut = new Thread(() -> readStream(pRef.getInputStream(), out));
            Thread tErr = new Thread(() -> readStream(pRef.getErrorStream(), err));
            tOut.start();
            tErr.start();

            boolean finished = proc.waitFor(10, TimeUnit.SECONDS);
            if (!finished) proc.destroyForcibly();
            tOut.join(1000);
            tErr.join(1000);

            int code = finished ? proc.exitValue() : -1;
            res.put("ok", code == 0);
            res.put("exitCode", code);
            res.put("stdout", out.toString().trim());
            res.put("stderr", err.toString().trim());
        } catch (Exception e) {
            try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
        } finally {
            if (proc != null) proc.destroy();
        }
        return res.toString();
    }

    private static void readStream(InputStream is, StringBuilder sb) {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line).append('\n');
        } catch (Exception ignored) {}
    }

    // ==================== 7. 媒体库刷新 & 电池白名单 & KV & 设备网络状态 ====================
    @JavascriptInterface
    public void scanMediaFile(String filePath) {
        if (filePath != null && !filePath.isEmpty()) {
            MediaScannerConnection.scanFile(context, new String[]{filePath}, null, null);
        }
    }

    @JavascriptInterface
    public boolean isIgnoringBatteryOptimizations() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return true;
        PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        return pm != null && pm.isIgnoringBatteryOptimizations(context.getPackageName());
    }

    @JavascriptInterface
    public void requestIgnoreBatteryOptimizations() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return;
        try {
            Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            intent.setData(Uri.parse("package:" + context.getPackageName()));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception ignored) {}
    }

    @JavascriptInterface
    public void kvSet(String key, String value) {
        context.getSharedPreferences(PREF_KV, Context.MODE_PRIVATE).edit().putString(key, value).apply();
    }

    @JavascriptInterface
    public String kvGet(String key, String defaultValue) {
        return context.getSharedPreferences(PREF_KV, Context.MODE_PRIVATE).getString(key, defaultValue);
    }

    @JavascriptInterface
    public void kvRemove(String key) {
        context.getSharedPreferences(PREF_KV, Context.MODE_PRIVATE).edit().remove(key).apply();
    }

    @JavascriptInterface
    public String kvGetAll() {
        Map<String, ?> all = context.getSharedPreferences(PREF_KV, Context.MODE_PRIVATE).getAll();
        return new JSONObject(all).toString();
    }

    @JavascriptInterface
    public String getDeviceStatus() {
        JSONObject obj = buildBatteryJson(context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED)));
        try {
            String netType = "none", ssid = "";
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                NetworkCapabilities cap = cm.getNetworkCapabilities(cm.getActiveNetwork());
                if (cap != null) {
                    if (cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                        netType = "wifi";
                        WifiManager wm = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
                        if (wm != null && wm.getConnectionInfo() != null && wm.getConnectionInfo().getSSID() != null) {
                            ssid = wm.getConnectionInfo().getSSID().replace("\"", "");
                        }
                    } else if (cap.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) netType = "cellular";
                    else netType = "other";
                }
            }
            obj.put("networkType", netType);
            obj.put("wifiSsid", ssid);
        } catch (Exception ignored) {}
        return obj.toString();
    }

    // ==================== 8. 原生 Zip & 系统分享/打开方式接收 ====================
    @JavascriptInterface
    public void zipAsync(String srcPath, String destZipPath, String callbackFn) {
        executor.execute(() -> {
            JSONObject res = new JSONObject();
            try {
                File src = new File(srcPath);
                try (ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(destZipPath)))) {
                    zipRecursive(src, src.getName(), zos);
                }
                res.put("ok", true); res.put("path", destZipPath);
            } catch (Exception e) {
                try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
            }
            postJsCallback(callbackFn, res.toString());
        });
    }

    private void zipRecursive(File file, String entryName, ZipOutputStream zos) throws Exception {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) for (File c : children) zipRecursive(c, entryName + "/" + c.getName(), zos);
        } else {
            zos.putNextEntry(new ZipEntry(entryName));
            try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(file))) {
                byte[] buf = new byte[8192]; int len;
                while ((len = bis.read(buf)) != -1) zos.write(buf, 0, len);
            }
            zos.closeEntry();
        }
    }

    @JavascriptInterface
    public void unzipAsync(String zipPath, String destDir, String callbackFn) {
        executor.execute(() -> {
            JSONObject res = new JSONObject();
            try {
                File outRoot = new File(destDir);
                if (!outRoot.exists()) outRoot.mkdirs();
                String rootCanon = outRoot.getCanonicalPath();
                try (ZipInputStream zis = new ZipInputStream(new BufferedInputStream(new FileInputStream(zipPath)))) {
                    ZipEntry entry; byte[] buf = new byte[8192];
                    while ((entry = zis.getNextEntry()) != null) {
                        File outFile = new File(outRoot, entry.getName());
                        if (!outFile.getCanonicalPath().startsWith(rootCanon + File.separator)) {
                            throw new SecurityException("Invalid zip entry: " + entry.getName());
                        }
                        if (entry.isDirectory()) outFile.mkdirs();
                        else {
                            if (outFile.getParentFile() != null) outFile.getParentFile().mkdirs();
                            try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(outFile))) {
                                int len; while ((len = zis.read(buf)) != -1) bos.write(buf, 0, len);
                            }
                        }
                        zis.closeEntry();
                    }
                }
                res.put("ok", true); res.put("dir", destDir);
            } catch (Exception e) {
                try { res.put("ok", false); res.put("error", e.getMessage()); } catch (Exception ignored) {}
            }
            postJsCallback(callbackFn, res.toString());
        });
    }

    private void postJsCallback(String fn, String jsonArg) {
        if (fn == null || fn.isEmpty() || webView == null) return;
        String safe = JSONObject.quote(jsonArg);
        webView.post(() -> webView.evaluateJavascript(
                "if(typeof " + fn + "==='function'){" + fn + "(JSON.parse(" + safe + "));}", null));
    }

    @JavascriptInterface
    public String consumePendingFiles() {
        synchronized (pendingFiles) {
            JSONArray arr = new JSONArray(pendingFiles);
            pendingFiles.clear();
            return arr.toString();
        }
    }

    public static void handleIntent(Context ctx, Intent intent, WebView webView) {
        if (intent == null) return;
        String action = intent.getAction();
        List<Uri> uris = new ArrayList<>();
        if (Intent.ACTION_VIEW.equals(action) && intent.getData() != null) uris.add(intent.getData());
        else if (Intent.ACTION_SEND.equals(action)) {
            Uri uri = intent.getParcelableExtra(Intent.EXTRA_STREAM);
            if (uri != null) uris.add(uri);
        } else if (Intent.ACTION_SEND_MULTIPLE.equals(action)) {
            ArrayList<Uri> list = intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM);
            if (list != null) uris.addAll(list);
        }
        if (uris.isEmpty()) return;

        Executors.newSingleThreadExecutor().execute(() -> {
            List<String> resolved = new ArrayList<>();
            for (Uri uri : uris) {
                String p = copyUriToLocal(ctx, uri);
                if (p != null) resolved.add(p);
            }
            if (resolved.isEmpty()) return;
            synchronized (pendingFiles) { pendingFiles.addAll(resolved); }
            if (webView != null) {
                String json = new JSONArray(resolved).toString();
                webView.post(() -> webView.evaluateJavascript(
                        "window.dispatchEvent(new CustomEvent('nativeFilesReceived',{detail:" + json + "}));", null));
            }
        });
    }

    private static String copyUriToLocal(Context ctx, Uri uri) {
        if ("file".equalsIgnoreCase(uri.getScheme())) return uri.getPath();
        try {
            ContentResolver cr = ctx.getContentResolver();
            String name = "shared_" + System.currentTimeMillis();
            try (Cursor cursor = cr.query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (idx >= 0 && cursor.getString(idx) != null) name = cursor.getString(idx);
                }
            }
            File dir = ctx.getExternalFilesDir("shared");
            if (dir == null) dir = new File(ctx.getCacheDir(), "shared");
            if (!dir.exists()) dir.mkdirs();
            File dest = new File(dir, name);
            try (InputStream in = cr.openInputStream(uri); FileOutputStream out = new FileOutputStream(dest)) {
                if (in == null) return null;
                byte[] buf = new byte[8192]; int len;
                while ((len = in.read(buf)) != -1) out.write(buf, 0, len);
            }
            return dest.getAbsolutePath();
        } catch (Exception e) { return null; }
    }
}
