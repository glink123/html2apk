package de.devilapi.html2apk.template;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Environment;
import android.os.Message;
import android.provider.MediaStore;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.GeolocationPermissions;
import android.webkit.HttpAuthHandler;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.SslErrorHandler;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebBackForwardList;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.FileProvider;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BrowserManager {

    private final Activity activity;
    private final WebView uiWebView;
    private final FrameLayout tabContainer;
    private final FrameLayout fullscreenContainer;

    private FrameLayout topBarContainer;
    private LinearLayout topExpandedRow;
    private LinearLayout topCompactRow;
    private LinearLayout topPillBox;
    private ImageView topFaviconView;
    private TextView topTitleView;
    private TextView topCompactTitleView;
    private EditText topUrlInput;
    private ImageView topShieldIcon;
    private ImageView topSmallShield;
    private ImageView topGoBtn;
    private ImageView topBookmarkBtn;
    private ImageView topRefreshBtn;

    private int topBarHeightDp = 48;
    private int topCompactHeightDp = 48;
    private int bottomBarHeightDp = 56;
    private int padHDp = 12;
    private int padVDp = 0;
    private int pillHeightDp = 32;
    private int pillRadiusDp = 16;
    private int pillPadLDp = 14;
    private int pillPadRDp = 6;
    private int shieldSizeDp = 20;
    private int shieldGapDp = 10;
    private int compactShieldSizeDp = 16;
    private int compactShieldGapDp = 6;
    private int faviconSizeDp = 16;
    private int faviconGapDp = 6;
    private int actionIconSizeDp = 18;
    private int actionBtnSizeDp = 30;
    private int actionBtnPadDp = 6;
    private int shieldColorInt = Color.parseColor("#18B566");
    private int actionIconColorInt = Color.parseColor("#33363B");
    private int uiElevationDp = 12;
    private int fullscreenElevationDp = 16;

    private int toastBgColorInt = Color.parseColor("#E0222222");
    private int toastTextColorInt = Color.WHITE;
    private int toastRadiusDp = 20;
    private float toastTextSizeSp = 13f;
    private int toastElevationDp = 20;
    private int toastDurationMs = 2000;
    private int toastBottomGapDp = 20;

    private boolean showShieldEnabled = true;
    private boolean showFaviconEnabled = true;
    private boolean showBookmarkBtnEnabled = true;
    private boolean showRefreshBtnEnabled = true;
    private boolean compactOnScrollEnabled = true;
    private int compactScrollThresholdDp = 32;
    private String searchEngineUrl = "https://www.baidu.com/s?wd=";
    private String loadingTitleText = "加载中...";
    private String homeTitleText = "主页";

    private boolean isTopCompact = false;
    private boolean isEditingUrl = false;
    private boolean isUiExpanded = true;
    private boolean isFinding = false;
    private long lastBackPressTime = 0;

    private TextView nativeToastView;
    private final Runnable hideToastRunnable = () -> {
        if (nativeToastView != null) {
            nativeToastView.animate().alpha(0f).setDuration(180)
                    .withEndAction(() -> nativeToastView.setVisibility(View.GONE)).start();
        }
    };

    private final List<TabItem> tabs = new ArrayList<>();
    private String activeTabId = null;
    private int tabCounter = 1;

    private final List<DownloadTask> downloads = new ArrayList<>();
    private long downloadIdCounter = 1;
    private static final String PREFS_DL = "pw_downloads_prefs";
    private final Map<String, String[]> httpAuthCache = new ConcurrentHashMap<>();

    private boolean adBlockEnabled = true;
    private boolean desktopMode = false;
    private boolean blockAppJump = true;
    private boolean darkMode = false;
    private int exitCleanMode = 2;
    private int blockedCount = 0;

    private View customView = null;
    private WebChromeClient.CustomViewCallback customViewCallback = null;

    private String mobileUa = "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36";
    private String desktopUa = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36";

    private static final Set<String> DEFAULT_AD_HOSTS = new HashSet<>(Arrays.asList(
            "pos.baidu.com", "cpro.baidu.com", "hm.baidu.com", "dup.baidustatic.com",
            "pagead2.googlesyndication.com", "googleads.g.doubleclick.net", "ad.doubleclick.net",
            "www.googletagmanager.com", "www.google-analytics.com",
            "tanx.com", "alimama.com", "mmstat.com",
            "cnzz.com", "umeng.com", "51.la", "growingio.com",
            "pangolin-sdk-toutiao.com", "gdt.qq.com", "e.qq.com"
    ));
    private final Set<String> customAdHosts = new HashSet<>();

    static class TabItem {
        String id;
        String url = "";
        String title = "主页";
        String thumbBase64 = null;
        String faviconBase64 = null;
        Bitmap faviconBitmap = null;
        int progress = 100;
        boolean isHome = true;
        boolean hasSslError = false;
        final Set<String> sniffedUrls = new java.util.LinkedHashSet<>();
        WebView webView;
    }

    static class DownloadTask {
        long id;
        String url;
        String userAgent;
        String title;
        String mimeType;
        String tempPath;
        String contentUri;
        volatile int status = 1; // 1:等待, 2:下载中, 4:已暂停, 8:已完成, 16:失败
        volatile long totalSize = 0;
        volatile long downloadedSize = 0;
        volatile long time = 0;
        volatile boolean pauseRequested = false;
        volatile boolean cancelRequested = false;
    }

    public BrowserManager(Activity activity, WebView uiWebView, FrameLayout tabContainer, FrameLayout fullscreenContainer) {
        this.activity = activity;
        this.uiWebView = uiWebView;
        this.tabContainer = tabContainer;
        this.fullscreenContainer = fullscreenContainer;
        this.uiWebView.setBackgroundColor(Color.TRANSPARENT);
        this.uiWebView.setElevation(dp(uiElevationDp));
        loadSavedDownloads();
        initTopBar();
    }

    @JavascriptInterface
    public void showToast(String msg) {
        if (msg == null || msg.isEmpty()) return;
        activity.runOnUiThread(() -> {
            if (nativeToastView == null && tabContainer.getParent() instanceof FrameLayout) {
                FrameLayout root = (FrameLayout) tabContainer.getParent();
                nativeToastView = new TextView(activity);
                nativeToastView.setGravity(Gravity.CENTER);
                nativeToastView.setPadding(dp(18), dp(9), dp(18), dp(9));
                nativeToastView.setVisibility(View.GONE);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
                lp.leftMargin = dp(24);
                lp.rightMargin = dp(24);
                root.addView(nativeToastView, lp);
            }
            if (nativeToastView != null) {
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(toastBgColorInt);
                bg.setCornerRadius(dp(toastRadiusDp));
                nativeToastView.setBackground(bg);
                nativeToastView.setTextColor(toastTextColorInt);
                nativeToastView.setTextSize(TypedValue.COMPLEX_UNIT_SP, toastTextSizeSp);
                nativeToastView.setElevation(dp(toastElevationDp));
                FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) nativeToastView.getLayoutParams();
                lp.bottomMargin = dp(bottomBarHeightDp + toastBottomGapDp);
                nativeToastView.setLayoutParams(lp);

                nativeToastView.removeCallbacks(hideToastRunnable);
                nativeToastView.setText(msg);
                nativeToastView.setAlpha(0f);
                nativeToastView.setVisibility(View.VISIBLE);
                nativeToastView.bringToFront();
                nativeToastView.animate().alpha(1f).setDuration(160).start();
                nativeToastView.postDelayed(hideToastRunnable, toastDurationMs);
            }
        });
    }

    private synchronized void loadSavedDownloads() {
        try {
            SharedPreferences sp = activity.getSharedPreferences(PREFS_DL, Context.MODE_PRIVATE);
            String json = sp.getString("list", "[]");
            JSONArray arr = new JSONArray(json);
            downloads.clear();
            long maxId = 0;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                DownloadTask t = new DownloadTask();
                t.id = o.optLong("id", i + 1);
                t.url = o.optString("url", "");
                t.userAgent = o.optString("userAgent", "");
                t.title = o.optString("title", "未知文件");
                t.mimeType = o.optString("mimeType", "*/*");
                t.tempPath = o.optString("tempPath", "");
                t.contentUri = o.optString("contentUri", "");
                t.status = o.optInt("status", 16);
                if (t.status == 1 || t.status == 2) t.status = 4;
                t.totalSize = o.optLong("totalSize", 0);
                t.downloadedSize = o.optLong("downloadedSize", 0);
                t.time = o.optLong("time", 0);
                downloads.add(t);
                if (t.id > maxId) maxId = t.id;
            }
            downloadIdCounter = maxId + 1;
        } catch (Exception ignored) {}
    }

    private synchronized void saveDownloads() {
        try {
            JSONArray arr = new JSONArray();
            for (DownloadTask t : downloads) {
                JSONObject o = new JSONObject();
                o.put("id", t.id);
                o.put("url", t.url);
                o.put("userAgent", t.userAgent);
                o.put("title", t.title);
                o.put("mimeType", t.mimeType);
                o.put("tempPath", t.tempPath);
                o.put("contentUri", t.contentUri);
                o.put("status", t.status);
                o.put("totalSize", t.totalSize);
                o.put("downloadedSize", t.downloadedSize);
                o.put("time", t.time);
                arr.put(o);
            }
            activity.getSharedPreferences(PREFS_DL, Context.MODE_PRIVATE)
                    .edit().putString("list", arr.toString()).apply();
        } catch (Exception ignored) {}
    }

    private void initTopBar() {
        topBarContainer = new FrameLayout(activity);
        topBarContainer.setBackgroundColor(Color.WHITE);
        topBarContainer.setElevation(dp(2));
        topBarContainer.setVisibility(View.GONE);

        topExpandedRow = new LinearLayout(activity);
        topExpandedRow.setOrientation(LinearLayout.HORIZONTAL);
        topExpandedRow.setGravity(Gravity.CENTER_VERTICAL);
        topExpandedRow.setPadding(dp(padHDp), dp(padVDp), dp(padHDp), dp(padVDp));

        topShieldIcon = new ImageView(activity);
        topShieldIcon.setImageDrawable(createShieldDrawable(dp(shieldSizeDp)));
        topShieldIcon.setVisibility(View.GONE);
        LinearLayout.LayoutParams shieldLp = new LinearLayout.LayoutParams(dp(shieldSizeDp), dp(shieldSizeDp));
        shieldLp.rightMargin = dp(shieldGapDp);
        topExpandedRow.addView(topShieldIcon, shieldLp);

        topPillBox = new LinearLayout(activity);
        topPillBox.setOrientation(LinearLayout.HORIZONTAL);
        topPillBox.setGravity(Gravity.CENTER_VERTICAL);
        topPillBox.setPadding(dp(pillPadLDp), 0, dp(pillPadRDp), 0);
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setColor(Color.parseColor("#F2F3F5"));
        pillBg.setCornerRadius(dp(pillRadiusDp));
        topPillBox.setBackground(pillBg);

        topFaviconView = new ImageView(activity);
        topFaviconView.setImageDrawable(createDefaultFaviconDrawable(dp(faviconSizeDp)));
        LinearLayout.LayoutParams favLp = new LinearLayout.LayoutParams(dp(faviconSizeDp), dp(faviconSizeDp));
        favLp.rightMargin = dp(faviconGapDp);
        topPillBox.addView(topFaviconView, favLp);

        topTitleView = new TextView(activity);
        topTitleView.setTextColor(Color.parseColor("#222222"));
        topTitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        topTitleView.setSingleLine(true);
        topTitleView.setEllipsize(TextUtils.TruncateAt.END);
        topTitleView.setGravity(Gravity.CENTER_VERTICAL);
        topTitleView.setPadding(0, 0, 0, 0);
        topTitleView.setIncludeFontPadding(false);
        topTitleView.setOnClickListener(v -> enterUrlEditMode());
        topPillBox.addView(topTitleView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        topUrlInput = new EditText(activity);
        topUrlInput.setHint("输入网址或百度搜索...");
        topUrlInput.setHintTextColor(Color.parseColor("#888C94"));
        topUrlInput.setTextColor(Color.parseColor("#222222"));
        topUrlInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        topUrlInput.setSingleLine(true);
        topUrlInput.setBackground(null);
        topUrlInput.setPadding(0, 0, 0, 0);
        topUrlInput.setGravity(Gravity.CENTER_VERTICAL);
        topUrlInput.setIncludeFontPadding(false);
        topUrlInput.setImeOptions(EditorInfo.IME_ACTION_GO);
        topUrlInput.setSelectAllOnFocus(true);
        topUrlInput.setVisibility(View.GONE);
        topUrlInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO || actionId == EditorInfo.IME_ACTION_SEARCH
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                submitTopUrl();
                return true;
            }
            return false;
        });
        topUrlInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus && isEditingUrl) {
                topBarContainer.postDelayed(() -> {
                    if (isEditingUrl && !topUrlInput.hasFocus()) exitUrlEditMode();
                }, 150);
            }
        });
        topPillBox.addView(topUrlInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        topGoBtn = new ImageView(activity);
        topGoBtn.setImageDrawable(createEnterDrawable(dp(actionIconSizeDp)));
        topGoBtn.setPadding(dp(actionBtnPadDp), dp(actionBtnPadDp), dp(actionBtnPadDp), dp(actionBtnPadDp));
        topGoBtn.setVisibility(View.GONE);
        topGoBtn.setOnClickListener(v -> submitTopUrl());
        topPillBox.addView(topGoBtn, new LinearLayout.LayoutParams(dp(actionBtnSizeDp), dp(actionBtnSizeDp)));

        topBookmarkBtn = new ImageView(activity);
        topBookmarkBtn.setImageDrawable(createBookmarkAddDrawable(dp(actionIconSizeDp)));
        topBookmarkBtn.setPadding(dp(actionBtnPadDp), dp(actionBtnPadDp), dp(actionBtnPadDp), dp(actionBtnPadDp));
        topBookmarkBtn.setOnClickListener(v -> dispatchJs("addBookmark", "{}"));
        topPillBox.addView(topBookmarkBtn, new LinearLayout.LayoutParams(dp(actionBtnSizeDp), dp(actionBtnSizeDp)));

        topRefreshBtn = new ImageView(activity);
        topRefreshBtn.setImageDrawable(createRefreshDrawable(dp(actionIconSizeDp)));
        topRefreshBtn.setPadding(dp(actionBtnPadDp), dp(actionBtnPadDp), dp(actionBtnPadDp), dp(actionBtnPadDp));
        topRefreshBtn.setOnClickListener(v -> reload());
        topPillBox.addView(topRefreshBtn, new LinearLayout.LayoutParams(dp(actionBtnSizeDp), dp(actionBtnSizeDp)));

        topExpandedRow.addView(topPillBox, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(pillHeightDp)));

        topCompactRow = new LinearLayout(activity);
        topCompactRow.setOrientation(LinearLayout.HORIZONTAL);
        topCompactRow.setGravity(Gravity.CENTER);
        topCompactRow.setPadding(dp(16), 0, dp(16), 0);
        topCompactRow.setVisibility(View.GONE);
        topCompactRow.setOnClickListener(v -> {
            setTopBarCompact(false);
            enterUrlEditMode();
        });

        topSmallShield = new ImageView(activity);
        topSmallShield.setImageDrawable(createShieldDrawable(dp(compactShieldSizeDp)));
        topSmallShield.setVisibility(View.GONE);
        LinearLayout.LayoutParams smallShieldLp = new LinearLayout.LayoutParams(dp(compactShieldSizeDp), dp(compactShieldSizeDp));
        smallShieldLp.rightMargin = dp(compactShieldGapDp);
        topCompactRow.addView(topSmallShield, smallShieldLp);

        topCompactTitleView = new TextView(activity);
        topCompactTitleView.setTextColor(Color.parseColor("#555960"));
        topCompactTitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        topCompactTitleView.setSingleLine(true);
        topCompactTitleView.setEllipsize(TextUtils.TruncateAt.END);
        topCompactTitleView.setIncludeFontPadding(false);
        topCompactRow.addView(topCompactTitleView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        topBarContainer.addView(topExpandedRow, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(topBarHeightDp)));
        topBarContainer.addView(topCompactRow, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(topCompactHeightDp)));

        if (tabContainer.getParent() instanceof FrameLayout) {
            FrameLayout root = (FrameLayout) tabContainer.getParent();
            FrameLayout.LayoutParams barLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(topBarHeightDp), Gravity.TOP);
            root.addView(topBarContainer, barLp);
        }
    }

    @JavascriptInterface
    public void setTopBarStyle(String jsonStr) {
        if (jsonStr == null || jsonStr.trim().isEmpty()) return;
        activity.runOnUiThread(() -> {
            try {
                JSONObject cfg = new JSONObject(jsonStr);

                if (cfg.has("barHeight")) {
                    topBarHeightDp = Math.max(32, cfg.optInt("barHeight", topBarHeightDp));
                    if (!cfg.has("compactHeight")) topCompactHeightDp = topBarHeightDp;
                }
                if (cfg.has("compactHeight")) {
                    topCompactHeightDp = Math.max(24, cfg.optInt("compactHeight", topCompactHeightDp));
                }
                if (cfg.has("bottomBarHeight")) {
                    bottomBarHeightDp = Math.max(36, cfg.optInt("bottomBarHeight", bottomBarHeightDp));
                }
                if (cfg.has("padH") || cfg.has("padV")) {
                    padHDp = Math.max(0, cfg.optInt("padH", padHDp));
                    padVDp = Math.max(0, cfg.optInt("padV", padVDp));
                    topExpandedRow.setPadding(dp(padHDp), dp(padVDp), dp(padHDp), dp(padVDp));
                }
                if (cfg.has("pillHeight")) {
                    pillHeightDp = Math.max(24, cfg.optInt("pillHeight", pillHeightDp));
                }
                if (cfg.has("pillRadius")) {
                    pillRadiusDp = Math.max(0, cfg.optInt("pillRadius", pillRadiusDp));
                }
                if (cfg.has("pillPadL") || cfg.has("pillPadR")) {
                    pillPadLDp = Math.max(0, cfg.optInt("pillPadL", pillPadLDp));
                    pillPadRDp = Math.max(0, cfg.optInt("pillPadR", pillPadRDp));
                    topPillBox.setPadding(dp(pillPadLDp), 0, dp(pillPadRDp), 0);
                }
                if (cfg.has("elevation")) {
                    topBarContainer.setElevation(dp(Math.max(0, cfg.optInt("elevation", 2))));
                }
                if (cfg.has("uiElevation")) {
                    uiElevationDp = Math.max(0, cfg.optInt("uiElevation", uiElevationDp));
                    uiWebView.setElevation(dp(uiElevationDp));
                }
                if (cfg.has("fullscreenElevation")) {
                    fullscreenElevationDp = Math.max(0, cfg.optInt("fullscreenElevation", fullscreenElevationDp));
                }

                if (cfg.has("toastBgColor")) toastBgColorInt = Color.parseColor(cfg.getString("toastBgColor"));
                if (cfg.has("toastTextColor")) toastTextColorInt = Color.parseColor(cfg.getString("toastTextColor"));
                if (cfg.has("toastRadius")) toastRadiusDp = Math.max(0, cfg.optInt("toastRadius", toastRadiusDp));
                if (cfg.has("toastSize")) toastTextSizeSp = (float) cfg.getDouble("toastSize");
                if (cfg.has("toastElevation")) toastElevationDp = Math.max(0, cfg.optInt("toastElevation", toastElevationDp));
                if (cfg.has("toastDuration")) toastDurationMs = Math.max(500, cfg.optInt("toastDuration", toastDurationMs));
                if (cfg.has("toastBottomGap")) toastBottomGapDp = Math.max(0, cfg.optInt("toastBottomGap", toastBottomGapDp));

                ViewGroup.LayoutParams expLp = topExpandedRow.getLayoutParams();
                expLp.height = dp(topBarHeightDp);
                topExpandedRow.setLayoutParams(expLp);

                ViewGroup.LayoutParams cmpLp = topCompactRow.getLayoutParams();
                cmpLp.height = dp(topCompactHeightDp);
                topCompactRow.setLayoutParams(cmpLp);

                ViewGroup.LayoutParams pillLp = topPillBox.getLayoutParams();
                pillLp.height = dp(pillHeightDp);
                topPillBox.setLayoutParams(pillLp);

                if (cfg.has("bgColor")) topBarContainer.setBackgroundColor(Color.parseColor(cfg.getString("bgColor")));
                if (cfg.has("pillColor") || cfg.has("pillRadius")) {
                    GradientDrawable pillBg = new GradientDrawable();
                    pillBg.setColor(Color.parseColor(cfg.optString("pillColor", "#F2F3F5")));
                    pillBg.setCornerRadius(dp(pillRadiusDp));
                    topPillBox.setBackground(pillBg);
                }
                if (cfg.has("titleColor")) {
                    int c = Color.parseColor(cfg.getString("titleColor"));
                    topTitleView.setTextColor(c);
                    topUrlInput.setTextColor(c);
                }
                if (cfg.has("compactTitleColor")) {
                    topCompactTitleView.setTextColor(Color.parseColor(cfg.getString("compactTitleColor")));
                }
                if (cfg.has("hintColor")) {
                    topUrlInput.setHintTextColor(Color.parseColor(cfg.getString("hintColor")));
                }
                if (cfg.has("shieldColor")) shieldColorInt = Color.parseColor(cfg.getString("shieldColor"));
                if (cfg.has("iconColor")) actionIconColorInt = Color.parseColor(cfg.getString("iconColor"));

                if (cfg.has("titleSize")) topTitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, (float) cfg.getDouble("titleSize"));
                if (cfg.has("inputSize")) topUrlInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, (float) cfg.getDouble("inputSize"));
                if (cfg.has("compactTitleSize")) topCompactTitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, (float) cfg.getDouble("compactTitleSize"));
                if (cfg.has("hintText")) topUrlInput.setHint(cfg.getString("hintText"));
                if (cfg.has("loadingText")) loadingTitleText = cfg.getString("loadingText");
                if (cfg.has("homeTitle")) homeTitleText = cfg.getString("homeTitle");
                if (cfg.has("searchEngine")) searchEngineUrl = cfg.getString("searchEngine");

                if (cfg.has("shieldSize") || cfg.has("shieldGap")) {
                    shieldSizeDp = Math.max(12, cfg.optInt("shieldSize", shieldSizeDp));
                    shieldGapDp = Math.max(0, cfg.optInt("shieldGap", shieldGapDp));
                    LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) topShieldIcon.getLayoutParams();
                    lp.width = dp(shieldSizeDp);
                    lp.height = dp(shieldSizeDp);
                    lp.rightMargin = dp(shieldGapDp);
                    topShieldIcon.setLayoutParams(lp);
                }
                if (cfg.has("compactShieldSize") || cfg.has("compactShieldGap")) {
                    compactShieldSizeDp = Math.max(10, cfg.optInt("compactShieldSize", compactShieldSizeDp));
                    compactShieldGapDp = Math.max(0, cfg.optInt("compactShieldGap", compactShieldGapDp));
                    LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) topSmallShield.getLayoutParams();
                    lp.width = dp(compactShieldSizeDp);
                    lp.height = dp(compactShieldSizeDp);
                    lp.rightMargin = dp(compactShieldGapDp);
                    topSmallShield.setLayoutParams(lp);
                }
                if (cfg.has("showFavicon")) showFaviconEnabled = cfg.getBoolean("showFavicon");
                if (cfg.has("faviconSize") || cfg.has("faviconGap")) {
                    faviconSizeDp = Math.max(12, cfg.optInt("faviconSize", faviconSizeDp));
                    faviconGapDp = Math.max(0, cfg.optInt("faviconGap", faviconGapDp));
                    LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) topFaviconView.getLayoutParams();
                    lp.width = dp(faviconSizeDp);
                    lp.height = dp(faviconSizeDp);
                    lp.rightMargin = dp(faviconGapDp);
                    topFaviconView.setLayoutParams(lp);
                }
                if (cfg.has("actionIconSize")) {
                    actionIconSizeDp = Math.max(10, cfg.optInt("actionIconSize", actionIconSizeDp));
                }
                if (cfg.has("actionBtnSize") || cfg.has("actionBtnPad")) {
                    actionBtnSizeDp = Math.max(20, cfg.optInt("actionBtnSize", actionBtnSizeDp));
                    actionBtnPadDp = Math.max(0, cfg.optInt("actionBtnPad", actionBtnPadDp));
                    for (ImageView btn : new ImageView[]{topGoBtn, topBookmarkBtn, topRefreshBtn}) {
                        ViewGroup.LayoutParams lp = btn.getLayoutParams();
                        lp.width = dp(actionBtnSizeDp);
                        lp.height = dp(actionBtnSizeDp);
                        btn.setLayoutParams(lp);
                        btn.setPadding(dp(actionBtnPadDp), dp(actionBtnPadDp), dp(actionBtnPadDp), dp(actionBtnPadDp));
                    }
                }

                topShieldIcon.setImageDrawable(createShieldDrawable(dp(shieldSizeDp)));
                topSmallShield.setImageDrawable(createShieldDrawable(dp(compactShieldSizeDp)));
                topGoBtn.setImageDrawable(createEnterDrawable(dp(actionIconSizeDp)));
                topBookmarkBtn.setImageDrawable(createBookmarkAddDrawable(dp(actionIconSizeDp)));
                topRefreshBtn.setImageDrawable(createRefreshDrawable(dp(actionIconSizeDp)));

                if (cfg.has("showShield")) showShieldEnabled = cfg.getBoolean("showShield");
                if (cfg.has("showBookmarkBtn")) showBookmarkBtnEnabled = cfg.getBoolean("showBookmarkBtn");
                if (cfg.has("showRefreshBtn")) showRefreshBtnEnabled = cfg.getBoolean("showRefreshBtn");
                if (cfg.has("compactOnScroll")) compactOnScrollEnabled = cfg.getBoolean("compactOnScroll");
                if (cfg.has("scrollThreshold")) compactScrollThresholdDp = Math.max(10, cfg.optInt("scrollThreshold", compactScrollThresholdDp));

                if (!isEditingUrl) {
                    topFaviconView.setVisibility(showFaviconEnabled ? View.VISIBLE : View.GONE);
                    topBookmarkBtn.setVisibility(showBookmarkBtnEnabled ? View.VISIBLE : View.GONE);
                    topRefreshBtn.setVisibility(showRefreshBtnEnabled ? View.VISIBLE : View.GONE);
                }

                updateTopBarTitle(getActiveTab());
                setUiExpandedInternal(isUiExpanded);
            } catch (Exception ignored) {}
        });
    }

    @JavascriptInterface
    public void setUserAgents(String mobile, String desktop) {
        if (!TextUtils.isEmpty(mobile)) this.mobileUa = mobile;
        if (!TextUtils.isEmpty(desktop)) this.desktopUa = desktop;
    }

    @JavascriptInterface
    public void tryExitApp(String tipText) {
        activity.runOnUiThread(() -> {
            long now = System.currentTimeMillis();
            if (now - lastBackPressTime < 2000) {
                activity.finish();
            } else {
                lastBackPressTime = now;
                if (!TextUtils.isEmpty(tipText)) showToast(tipText);
            }
        });
    }

    @JavascriptInterface
    public synchronized String getDownloadsJson() {
        try {
            JSONArray arr = new JSONArray();
            for (DownloadTask t : downloads) {
                JSONObject o = new JSONObject();
                o.put("id", t.id);
                o.put("title", t.title);
                o.put("status", t.status);
                o.put("totalSize", t.totalSize);
                o.put("downloadedSize", t.downloadedSize);
                o.put("mimeType", t.mimeType);
                o.put("time", t.time);
                arr.put(o);
            }
            return arr.toString();
        } catch (Exception e) {
            return "[]";
        }
    }

    @JavascriptInterface
    public void startDownload(String url, String userAgent, String fileName, String mimeType) {
        if (TextUtils.isEmpty(url)) return;
        final String finalName = TextUtils.isEmpty(fileName) ? ("download_" + System.currentTimeMillis()) : fileName;
        final String finalMime = TextUtils.isEmpty(mimeType) ? "*/*" : mimeType;
        DownloadTask task = new DownloadTask();
        synchronized (BrowserManager.this) {
            task.id = downloadIdCounter++;
            task.url = url;
            task.userAgent = userAgent;
            task.title = finalName;
            task.mimeType = finalMime;
            task.status = 1;
            task.time = System.currentTimeMillis();
            File dir = activity.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if (dir == null) dir = activity.getCacheDir();
            if (!dir.exists()) dir.mkdirs();
            task.tempPath = new File(dir, "dl_" + task.id + "_" + finalName).getAbsolutePath();
            downloads.add(0, task);
            saveDownloads();
        }
        startDownloadTask(task);
    }

    @JavascriptInterface
    public synchronized void pauseDownload(long id) {
        DownloadTask t = findDownload(id);
        if (t != null && (t.status == 1 || t.status == 2)) {
            t.pauseRequested = true;
            t.status = 4;
            saveDownloads();
        }
    }

    @JavascriptInterface
    public synchronized void resumeDownload(long id) {
        DownloadTask t = findDownload(id);
        if (t != null && (t.status == 4 || t.status == 16)) {
            t.pauseRequested = false;
            t.cancelRequested = false;
            t.status = 1;
            saveDownloads();
            startDownloadTask(t);
        }
    }

    @JavascriptInterface
    public synchronized boolean deleteDownload(long id) {
        DownloadTask t = findDownload(id);
        if (t == null) return false;
        t.cancelRequested = true;
        t.pauseRequested = true;
        downloads.remove(t);
        saveDownloads();
        try {
            if (!TextUtils.isEmpty(t.tempPath)) {
                File f = new File(t.tempPath);
                if (f.exists()) f.delete();
            }
            if (!TextUtils.isEmpty(t.contentUri) && t.contentUri.startsWith("content://")) {
                activity.getContentResolver().delete(Uri.parse(t.contentUri), null, null);
            }
        } catch (Exception ignored) {}
        return true;
    }

    @JavascriptInterface
    public void openDownload(long id) {
        activity.runOnUiThread(() -> {
            DownloadTask t = findDownload(id);
            if (t == null || t.status != 8 || TextUtils.isEmpty(t.contentUri)) {
                dispatchJs("toast", JSONObject.quote("文件不存在或尚未下载完成"));
                return;
            }
            try {
                Uri uri = Uri.parse(t.contentUri);
                String mime = !TextUtils.isEmpty(t.mimeType) ? t.mimeType : "*/*";
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(uri, mime);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(intent);
            } catch (Exception e) {
                dispatchJs("toast", JSONObject.quote("暂无可打开此文件的应用"));
            }
        });
    }

    private synchronized DownloadTask findDownload(long id) {
        for (DownloadTask t : downloads) {
            if (t.id == id) return t;
        }
        return null;
    }

    private void enterUrlEditMode() {
        isEditingUrl = true;
        TabItem active = getActiveTab();
        topUrlInput.setText(active != null && !active.isHome ? active.url : "");
        topFaviconView.setVisibility(View.GONE);
        topTitleView.setVisibility(View.GONE);
        topBookmarkBtn.setVisibility(View.GONE);
        topRefreshBtn.setVisibility(View.GONE);
        topUrlInput.setVisibility(View.VISIBLE);
        topGoBtn.setVisibility(View.VISIBLE);
        topUrlInput.requestFocus();
        topUrlInput.selectAll();
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.showSoftInput(topUrlInput, InputMethodManager.SHOW_IMPLICIT);
    }

    private void exitUrlEditMode() {
        isEditingUrl = false;
        topUrlInput.clearFocus();
        topUrlInput.setVisibility(View.GONE);
        topGoBtn.setVisibility(View.GONE);
        topFaviconView.setVisibility(showFaviconEnabled ? View.VISIBLE : View.GONE);
        topTitleView.setVisibility(View.VISIBLE);
        topBookmarkBtn.setVisibility(showBookmarkBtnEnabled ? View.VISIBLE : View.GONE);
        topRefreshBtn.setVisibility(showRefreshBtnEnabled ? View.VISIBLE : View.GONE);
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(topUrlInput.getWindowToken(), 0);
    }

    private void setTopBarCompact(boolean compact) {
        if (isTopCompact == compact) return;
        isTopCompact = compact;
        if (compact) {
            if (isEditingUrl) exitUrlEditMode();
            topExpandedRow.setVisibility(View.GONE);
            topCompactRow.setVisibility(View.VISIBLE);
        } else {
            topCompactRow.setVisibility(View.GONE);
            topExpandedRow.setVisibility(View.VISIBLE);
        }
        updateContainerMargins();
    }

    private void updateTopBarTitle(TabItem tab) {
        if (tab == null || topTitleView == null) return;
        String display = !TextUtils.isEmpty(tab.title) ? tab.title : tab.url;
        if (TextUtils.isEmpty(display)) display = loadingTitleText;
        topTitleView.setText(display);
        topCompactTitleView.setText(display);

        boolean isSecure = showShieldEnabled && !tab.isHome && !tab.hasSslError
                && tab.url != null && tab.url.startsWith("https://");
        int shieldVis = isSecure ? View.VISIBLE : View.GONE;
        if (topShieldIcon != null) topShieldIcon.setVisibility(shieldVis);
        if (topSmallShield != null) topSmallShield.setVisibility(shieldVis);

        if (topFaviconView != null) {
            if (!isEditingUrl) topFaviconView.setVisibility(showFaviconEnabled ? View.VISIBLE : View.GONE);
            if (tab.faviconBitmap != null) {
                topFaviconView.setImageBitmap(tab.faviconBitmap);
            } else {
                topFaviconView.setImageDrawable(createDefaultFaviconDrawable(dp(faviconSizeDp)));
            }
        }
    }

    private void submitTopUrl() {
        String raw = topUrlInput.getText().toString().trim();
        exitUrlEditMode();
        if (raw.isEmpty()) return;

        String target;
        if (raw.startsWith("http://") || raw.startsWith("https://")) {
            target = raw;
        } else if (raw.matches("^[\\w-]+(\\.[\\w-]+)+(:\\d+)?(/.*)?$") || raw.matches("^(\\d{1,3}\\.){3}\\d{1,3}.*")) {
            target = "http://" + raw;
        } else {
            try {
                target = searchEngineUrl + URLEncoder.encode(raw, "UTF-8");
            } catch (Exception e) {
                target = searchEngineUrl + raw;
            }
        }
        loadUrl(target);
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, activity.getResources().getDisplayMetrics());
    }

    private boolean canReallyGoBack(TabItem tab) {
        if (tab == null || tab.isHome || tab.webView == null || !tab.webView.canGoBack()) {
            return false;
        }
        WebBackForwardList list = tab.webView.copyBackForwardList();
        int prevIdx = list.getCurrentIndex() - 1;
        if (prevIdx >= 0) {
            String prevUrl = list.getItemAtIndex(prevIdx).getUrl();
            return !"about:blank".equals(prevUrl);
        }
        return false;
    }

    @JavascriptInterface
    public String createTab(String url, boolean switchToIt) {
        final String id = "tab_" + (tabCounter++);
        activity.runOnUiThread(() -> {
            TabItem active = getActiveTab();
            if (active != null && !active.isHome) captureTabThumbnail(active);

            TabItem tab = new TabItem();
            tab.id = id;
            tab.title = homeTitleText;
            tab.webView = buildBrowserWebView(tab);
            tabs.add(tab);
            tabContainer.addView(tab.webView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            if (switchToIt || activeTabId == null) {
                switchTabInternal(id);
            }
            if (url != null && !url.trim().isEmpty()) {
                loadUrlInTab(tab, url);
                setUiExpandedInternal(false);
            } else {
                setUiExpandedInternal(true);
            }
            notifyTabsChanged();
            notifyStateChanged();
        });
        return id;
    }

    @JavascriptInterface
    public void switchTab(String id) {
        activity.runOnUiThread(() -> {
            TabItem old = getActiveTab();
            if (old != null && !old.isHome) captureTabThumbnail(old);

            switchTabInternal(id);
            TabItem active = getActiveTab();
            if (active != null) {
                setTopBarCompact(false);
                updateTopBarTitle(active);
                setUiExpandedInternal(active.isHome);
            }
            notifyTabsChanged();
            notifyStateChanged();
        });
    }

    @JavascriptInterface
    public void closeTab(String id) {
        activity.runOnUiThread(() -> {
            TabItem target = findTab(id);
            if (target == null) return;

            tabContainer.removeView(target.webView);
            target.webView.stopLoading();
            target.webView.clearHistory();
            target.webView.destroy();
            tabs.remove(target);

            if (tabs.isEmpty()) {
                activeTabId = null;
                createTab("", true);
                return;
            }
            if (id.equals(activeTabId)) {
                TabItem next = tabs.get(tabs.size() - 1);
                switchTabInternal(next.id);
                setTopBarCompact(false);
                updateTopBarTitle(next);
                setUiExpandedInternal(isUiExpanded || next.isHome);
            }
            notifyTabsChanged();
            notifyStateChanged();
        });
    }

    @JavascriptInterface
    public void loadUrl(String url) {
        activity.runOnUiThread(() -> {
            TabItem active = getActiveTab();
            if (active == null) {
                createTab(url, true);
                return;
            }
            setTopBarCompact(false);
            loadUrlInTab(active, url);
            setUiExpandedInternal(false);
        });
    }

    @JavascriptInterface
    public void goHome() {
        activity.runOnUiThread(() -> {
            TabItem active = getActiveTab();
            if (active != null) {
                active.isHome = true;
                active.hasSslError = false;
                active.title = homeTitleText;
                active.url = "";
                active.thumbBase64 = null;
                active.faviconBitmap = null;
                active.faviconBase64 = null;
                if (active.webView != null) {
                    active.webView.stopLoading();
                    active.webView.loadUrl("about:blank");
                    active.webView.clearHistory();
                }
            }
            if (isEditingUrl) exitUrlEditMode();
            setTopBarCompact(false);
            setUiExpandedInternal(true);
            notifyTabsChanged();
            notifyStateChanged();
        });
    }

    @JavascriptInterface
    public void goBack() {
        activity.runOnUiThread(() -> {
            TabItem active = getActiveTab();
            if (canReallyGoBack(active)) {
                active.webView.goBack();
            } else {
                goHome();
            }
        });
    }

    @JavascriptInterface
    public void goForward() {
        activity.runOnUiThread(() -> {
            TabItem active = getActiveTab();
            if (active != null && !active.isHome && active.webView.canGoForward()) {
                setTopBarCompact(false);
                setUiExpandedInternal(false);
                active.webView.goForward();
            }
        });
    }

    @JavascriptInterface
    public void reload() {
        activity.runOnUiThread(() -> {
            TabItem active = getActiveTab();
            if (active != null && !active.isHome) {
                active.webView.reload();
            }
        });
    }

    @JavascriptInterface
    public void setUiExpanded(boolean expanded) {
        activity.runOnUiThread(() -> {
            if (expanded) {
                TabItem active = getActiveTab();
                if (active != null && !active.isHome) {
                    captureTabThumbnail(active);
                    notifyTabsChanged();
                }
            }
            setUiExpandedInternal(expanded);
        });
    }

    @JavascriptInterface
    public void setConfig(boolean adBlock, boolean desktop, boolean blockJump) {
        this.adBlockEnabled = adBlock;
        this.desktopMode = desktop;
        this.blockAppJump = blockJump;
        activity.runOnUiThread(() -> {
            String ua = desktop ? desktopUa : mobileUa;
            for (TabItem tab : tabs) {
                tab.webView.getSettings().setUserAgentString(ua);
            }
            TabItem active = getActiveTab();
            if (active != null && !active.isHome) {
                active.webView.reload();
            }
        });
    }

    @JavascriptInterface
    public void setDarkMode(boolean dark) {
        this.darkMode = dark;
        activity.runOnUiThread(() -> {
            if (Build.VERSION.SDK_INT >= 33) {
                for (TabItem tab : tabs) {
                    tab.webView.getSettings().setAlgorithmicDarkeningAllowed(dark);
                }
            }
        });
    }

    @JavascriptInterface
    public void setExitCleanMode(int mode) {
        this.exitCleanMode = mode;
    }

    @JavascriptInterface
    public void findInPage(String text) {
        this.isFinding = !TextUtils.isEmpty(text);
        activity.runOnUiThread(() -> {
            TabItem active = getActiveTab();
            if (active != null && !active.isHome) {
                if (TextUtils.isEmpty(text)) active.webView.clearMatches();
                else active.webView.findAllAsync(text);
            }
        });
    }

    @JavascriptInterface
    public void findNext(boolean forward) {
        activity.runOnUiThread(() -> {
            TabItem active = getActiveTab();
            if (active != null && !active.isHome) {
                active.webView.findNext(forward);
            }
        });
    }

    @JavascriptInterface
    public void clearFind() {
        this.isFinding = false;
        activity.runOnUiThread(() -> {
            TabItem active = getActiveTab();
            if (active != null) active.webView.clearMatches();
        });
    }

    @JavascriptInterface
    public void setFinding(boolean finding) {
        this.isFinding = finding;
    }

    @JavascriptInterface
    public void evalInActiveTab(String jsCode, String callbackEvent) {
        activity.runOnUiThread(() -> {
            TabItem active = getActiveTab();
            if (active == null || active.isHome || active.webView == null) {
                if (!TextUtils.isEmpty(callbackEvent)) dispatchJs(callbackEvent, "null");
                return;
            }
            active.webView.evaluateJavascript(jsCode, value -> {
                if (!TextUtils.isEmpty(callbackEvent)) {
                    dispatchJs(callbackEvent, (value == null) ? "null" : value);
                }
            });
        });
    }

    @JavascriptInterface
    public void getPageSource() {
        evalInActiveTab(
                "(function(){ return document.documentElement ? document.documentElement.outerHTML : ''; })()",
                "pageSource");
    }

    @JavascriptInterface
    public void sniffResources() {
        activity.runOnUiThread(() -> {
            TabItem active = getActiveTab();
            if (active == null || active.isHome || active.webView == null) {
                dispatchJs("sniffedResources", "[]");
                return;
            }
            String js = "(function(){"
                    + "var res=[]; var seen={};"
                    + "function add(u,t){"
                    + "  if(!u || typeof u!=='string') return;"
                    + "  u=u.trim();"
                    + "  if(!/^https?:\\/\\//i.test(u)) return;"
                    + "  if(seen[u]) return; seen[u]=1;"
                    + "  res.push({url:u,type:t});"
                    + "}"
                    + "document.querySelectorAll('img').forEach(function(el){add(el.currentSrc||el.src||el.getAttribute('data-src'),'image');});"
                    + "document.querySelectorAll('video').forEach(function(el){add(el.currentSrc||el.src,'video'); el.querySelectorAll('source').forEach(function(s){add(s.src,'video');});});"
                    + "document.querySelectorAll('audio').forEach(function(el){add(el.currentSrc||el.src,'audio'); el.querySelectorAll('source').forEach(function(s){add(s.src,'audio');});});"
                    + "document.querySelectorAll('a[href]').forEach(function(el){"
                    + "  var h=el.href||'';"
                    + "  if(/\\.(mp4|m3u8|webm|mov|mkv)(\\?|$)/i.test(h)) add(h,'video');"
                    + "  else if(/\\.(mp3|m4a|wav|aac|flac|ogg)(\\?|$)/i.test(h)) add(h,'audio');"
                    + "  else if(/\\.(pdf|doc|docx|xls|xlsx|ppt|pptx|zip|rar|7z|apk|txt)(\\?|$)/i.test(h)) add(h,'doc');"
                    + "  else if(/\\.(jpg|jpeg|png|gif|webp)(\\?|$)/i.test(h)) add(h,'image');"
                    + "});"
                    + "return res;"
                    + "})()";
            active.webView.evaluateJavascript(js, value -> {
                try {
                    JSONArray arr = (value != null && value.startsWith("[")) ? new JSONArray(value) : new JSONArray();
                    Set<String> seen = new HashSet<>();
                    for (int i = 0; i < arr.length(); i++) {
                        seen.add(arr.getJSONObject(i).optString("url", ""));
                    }
                    synchronized (active.sniffedUrls) {
                        for (String u : active.sniffedUrls) {
                            if (seen.contains(u)) continue;
                            String type = classifyResourceType(u);
                            if (type != null) {
                                JSONObject o = new JSONObject();
                                o.put("url", u);
                                o.put("type", type);
                                arr.put(o);
                                seen.add(u);
                            }
                        }
                    }
                    dispatchJs("sniffedResources", arr.toString());
                } catch (Exception e) {
                    dispatchJs("sniffedResources", "[]");
                }
            });
        });
    }

    @JavascriptInterface
    public void requestDownload(String url, String mimeHint) {
        TabItem active = getActiveTab();
        String ua = (active != null && active.webView != null)
                ? active.webView.getSettings().getUserAgentString() : mobileUa;
        enqueueDownload(url, ua, null, mimeHint);
    }

    @JavascriptInterface
    public void copyText(String text) {
        if (text == null) return;
        activity.runOnUiThread(() -> {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("text", text));
        });
    }

    private String classifyResourceType(String url) {
        if (url == null) return null;
        String clean = url.split("[?#]")[0].toLowerCase();
        if (clean.endsWith(".jpg") || clean.endsWith(".jpeg") || clean.endsWith(".png")
                || clean.endsWith(".webp") || clean.endsWith(".gif") || clean.endsWith(".bmp")) {
            return "image";
        }
        if (clean.endsWith(".mp4") || clean.endsWith(".m3u8") || clean.endsWith(".webm")
                || clean.endsWith(".mov") || clean.endsWith(".mkv")) {
            return "video";
        }
        if (clean.endsWith(".mp3") || clean.endsWith(".m4a") || clean.endsWith(".wav")
                || clean.endsWith(".aac") || clean.endsWith(".flac") || clean.endsWith(".ogg")) {
            return "audio";
        }
        if (clean.endsWith(".pdf") || clean.endsWith(".doc") || clean.endsWith(".docx")
                || clean.endsWith(".xls") || clean.endsWith(".xlsx") || clean.endsWith(".ppt")
                || clean.endsWith(".pptx") || clean.endsWith(".zip") || clean.endsWith(".rar")
                || clean.endsWith(".7z") || clean.endsWith(".apk") || clean.endsWith(".txt")) {
            return "doc";
        }
        return null;
    }

    @JavascriptInterface
    public void setCustomAdHosts(String hostsJson) {
        try {
            JSONArray arr = new JSONArray(hostsJson);
            customAdHosts.clear();
            for (int i = 0; i < arr.length(); i++) {
                String h = arr.optString(i, "").trim().toLowerCase();
                if (!h.isEmpty()) customAdHosts.add(h);
            }
        } catch (Exception ignored) {}
    }

    @JavascriptInterface
    public void clearCacheNow(boolean clearCookies) {
        activity.runOnUiThread(() -> {
            try {
                for (TabItem t : tabs) {
                    if (t.webView != null) {
                        t.webView.clearHistory();
                        t.webView.clearFormData();
                        t.webView.clearCache(true);
                    }
                }
                if (uiWebView != null) uiWebView.clearCache(true);
                if (clearCookies) {
                    CookieManager.getInstance().removeAllCookies(null);
                    CookieManager.getInstance().flush();
                }
                deleteDirQuietly(activity.getCacheDir());
                dispatchJs("toast", JSONObject.quote(clearCookies ? "已清理缓存与登录Cookie" : "已清理网页缓存"));
            } catch (Exception ignored) {}
        });
    }

    @JavascriptInterface
    public String getTabsJson() {
        try {
            JSONArray arr = new JSONArray();
            for (TabItem t : tabs) {
                JSONObject o = new JSONObject();
                o.put("id", t.id);
                o.put("url", t.url);
                o.put("title", t.title);
                o.put("isHome", t.isHome);
                o.put("active", t.id.equals(activeTabId));
                if (t.thumbBase64 != null) o.put("thumb", t.thumbBase64);
                arr.put(o);
            }
            return arr.toString();
        } catch (Exception e) {
            return "[]";
        }
    }

    public boolean handleBackPress() {
        if (customView != null) {
            if (customViewCallback != null) customViewCallback.onCustomViewHidden();
            return true;
        }
        if (isEditingUrl) {
            exitUrlEditMode();
            return true;
        }
        if (isFinding) {
            isFinding = false;
            dispatchJs("closeFind", "{}");
            return true;
        }
        TabItem active = getActiveTab();
        if (active != null && !active.isHome && !isUiExpanded) {
            if (canReallyGoBack(active)) {
                active.webView.goBack();
                return true;
            } else {
                goHome();
                return true;
            }
        }
        if (uiWebView != null && uiWebView.canGoBack()) {
            uiWebView.goBack();
            return true;
        }
        dispatchJs("backPress", "{}");
        return true;
    }

    public void cleanupOnExit() {
        if (activity.isChangingConfigurations()) return;
        try {
            for (TabItem t : tabs) {
                if (t.webView != null) {
                    t.webView.stopLoading();
                    if (exitCleanMode > 0) {
                        t.webView.clearHistory();
                        t.webView.clearFormData();
                        t.webView.clearCache(true);
                    }
                    tabContainer.removeView(t.webView);
                    t.webView.destroy();
                }
            }
            tabs.clear();

            if (exitCleanMode == 0) return;

            if (uiWebView != null) uiWebView.clearCache(true);
            deleteDirQuietly(activity.getCacheDir());
            deleteDirQuietly(activity.getCodeCacheDir());
            deleteDirQuietly(activity.getExternalCacheDir());

            if (exitCleanMode == 2) {
                WebStorage.getInstance().deleteAllData();
                CookieManager.getInstance().removeAllCookies(null);
                CookieManager.getInstance().flush();
                File dataDir = new File(activity.getApplicationInfo().dataDir);
                deleteDirQuietly(new File(dataDir, "app_webview"));
                deleteDirQuietly(new File(dataDir, "app_textures"));
                deleteDirQuietly(new File(dataDir, "databases"));
                deleteDirQuietly(new File(dataDir, "shared_prefs"));

                ActivityManager am = (ActivityManager) activity.getSystemService(Context.ACTIVITY_SERVICE);
                if (am != null) am.clearApplicationUserData();
            }
        } catch (Exception ignored) {}
    }

    private void deleteDirQuietly(File dir) {
        if (dir == null || !dir.exists()) return;
        File[] children = dir.listFiles();
        if (children != null) {
            for (File child : children) {
                if (child.isDirectory()) deleteDirQuietly(child);
                else child.delete();
            }
        }
    }

    private void captureTabThumbnail(TabItem tab) {
        try {
            WebView wv = tab.webView;
            if (wv == null || wv.getWidth() <= 0 || wv.getHeight() <= 0) return;
            int targetW = 240;
            float scale = (float) targetW / wv.getWidth();
            int targetH = Math.min(360, Math.max(160, (int) (wv.getHeight() * scale)));

            Bitmap bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.RGB_565);
            Canvas canvas = new Canvas(bmp);
            canvas.scale(scale, scale);
            canvas.translate(-wv.getScrollX(), -wv.getScrollY());
            wv.draw(canvas);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.JPEG, 65, baos);
            bmp.recycle();
            tab.thumbBase64 = "data:image/jpeg;base64," + Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);
        } catch (Exception ignored) {}
    }

    @SuppressLint("SetJavaScriptEnabled")
    private WebView buildBrowserWebView(TabItem tab) {
        WebView wv = new WebView(activity);
        WebSettings s = wv.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setSupportMultipleWindows(true);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        s.setUserAgentString(desktopMode ? desktopUa : mobileUa);
        if (Build.VERSION.SDK_INT >= 33) {
            s.setAlgorithmicDarkeningAllowed(darkMode);
        }

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(wv, true);

        wv.setOnScrollChangeListener((v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            if (!compactOnScrollEnabled || !tab.id.equals(activeTabId) || tab.isHome || isUiExpanded) return;
            if (scrollY - oldScrollY > 6 && scrollY > dp(compactScrollThresholdDp)) {
                setTopBarCompact(true);
            }
        });

        wv.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if ("about:blank".equals(url)) return false;
                if (url.startsWith("http://") || url.startsWith("https://")) {
                    return false;
                }
                if (blockAppJump) {
                    return true;
                }
                try {
                    activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                } catch (Exception ignored) {}
                return true;
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                if (adBlockEnabled && request.getUrl() != null) {
                    String host = request.getUrl().getHost();
                    if (isAdHost(host)) {
                        blockedCount++;
                        return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
                    }
                }
                if (request.getUrl() != null) {
                    String reqUrl = request.getUrl().toString();
                    if (classifyResourceType(reqUrl) != null) {
                        synchronized (tab.sniffedUrls) {
                            if (tab.sniffedUrls.size() < 200) tab.sniffedUrls.add(reqUrl);
                        }
                    }
                }
                return super.shouldInterceptRequest(view, request);
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                if ("about:blank".equals(url)) return;
                synchronized (tab.sniffedUrls) { tab.sniffedUrls.clear(); }
                tab.hasSslError = false;
                if (!url.equals(tab.url)) {
                    tab.title = url;
                    tab.faviconBitmap = null;
                    tab.faviconBase64 = null;
                }
                tab.url = url;
                tab.isHome = false;
                if (tab.id.equals(activeTabId)) {
                    updateTopBarTitle(tab);
                    notifyStateChanged();
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if ("about:blank".equals(url)) {
                    if (tab.isHome) view.clearHistory();
                    return;
                }
                tab.url = url;
                if (tab.id.equals(activeTabId)) {
                    updateTopBarTitle(tab);
                    notifyStateChanged();
                    notifyTabsChanged();
                }
            }

            @Override
            public void onReceivedHttpAuthRequest(WebView view, HttpAuthHandler handler, String host, String realm) {
                activity.runOnUiThread(() -> {
                    LinearLayout layout = new LinearLayout(activity);
                    layout.setOrientation(LinearLayout.VERTICAL);
                    int pad = dp(18);
                    layout.setPadding(pad, pad / 2, pad, 0);

                    final EditText userInput = new EditText(activity);
                    userInput.setHint("用户名");
                    userInput.setSingleLine(true);
                    layout.addView(userInput);

                    final EditText passInput = new EditText(activity);
                    passInput.setHint("密码");
                    passInput.setSingleLine(true);
                    passInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    layout.addView(passInput);

                    new AlertDialog.Builder(activity)
                            .setTitle("登录")
                            .setMessage(host + (realm != null && !realm.isEmpty() ? "\n(" + realm + ")" : ""))
                            .setView(layout)
                            .setCancelable(false)
                            .setPositiveButton("登录", (d, w) -> {
                                String u = userInput.getText().toString();
                                String p = passInput.getText().toString();
                                if (host != null && !host.isEmpty()) {
                                    String h = host.toLowerCase();
                                    httpAuthCache.put(h, new String[]{u, p});
                                    int colon = h.indexOf(':');
                                    if (colon > 0) {
                                        httpAuthCache.put(h.substring(0, colon), new String[]{u, p});
                                    }
                                }
                                handler.proceed(u, p);
                            })
                            .setNegativeButton("取消", (d, w) -> handler.cancel())
                            .show();
                });
            }

            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                activity.runOnUiThread(() -> new AlertDialog.Builder(activity)
                        .setTitle("安全证书提醒")
                        .setMessage("该网站的安全证书不受系统信任，是否继续访问？")
                        .setPositiveButton("继续访问", (d, w) -> {
                            tab.hasSslError = true;
                            updateTopBarTitle(tab);
                            handler.proceed();
                        })
                        .setNegativeButton("取消", (d, w) -> handler.cancel())
                        .show());
            }
        });

        wv.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                tab.progress = newProgress;
                if (tab.id.equals(activeTabId)) notifyStateChanged();
            }

            @Override
            public void onReceivedTitle(WebView view, String title) {
                if ("about:blank".equals(tab.url) || tab.isHome) return;
                if (title != null && !title.isEmpty()) {
                    tab.title = title;
                    if (tab.id.equals(activeTabId)) {
                        updateTopBarTitle(tab);
                        notifyStateChanged();
                        notifyTabsChanged();
                    }
                }
            }

            @Override
            public void onReceivedIcon(WebView view, Bitmap icon) {
                if (icon == null || tab.isHome) return;
                try {
                    Bitmap scaled = Bitmap.createScaledBitmap(icon, 48, 48, true);
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    scaled.compress(Bitmap.CompressFormat.PNG, 90, baos);
                    tab.faviconBitmap = scaled;
                    tab.faviconBase64 = "data:image/png;base64," + Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);
                    if (tab.id.equals(activeTabId)) {
                        updateTopBarTitle(tab);
                        notifyStateChanged();
                    }
                } catch (Exception ignored) {}
            }

            @Override
            public boolean onShowFileChooser(WebView webView, ValueCallback<Uri[]> filePathCallback, FileChooserParams fileChooserParams) {
                if (activity instanceof MainActivity) {
                    return ((MainActivity) activity).launchFileChooser(filePathCallback, fileChooserParams);
                }
                return false;
            }

            @Override
            public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback callback) {
                activity.runOnUiThread(() -> new AlertDialog.Builder(activity)
                        .setTitle("位置权限请求")
                        .setMessage(origin + " 请求获取您的位置信息，是否允许？")
                        .setPositiveButton("允许", (d, w) -> callback.invoke(origin, true, false))
                        .setNegativeButton("拒绝", (d, w) -> callback.invoke(origin, false, false))
                        .show());
            }

            @Override
            public void onPermissionRequest(PermissionRequest request) {
                activity.runOnUiThread(() -> new AlertDialog.Builder(activity)
                        .setTitle("媒体权限请求")
                        .setMessage("该网页请求使用相机或麦克风，是否允许？")
                        .setPositiveButton("允许", (d, w) -> request.grant(request.getResources()))
                        .setNegativeButton("拒绝", (d, w) -> request.deny())
                        .show());
            }

            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
                WebView.HitTestResult result = view.getHitTestResult();
                if (result != null && result.getExtra() != null) {
                    createTab(result.getExtra(), true);
                    return true;
                }
                return false;
            }

            @Override
            public void onShowCustomView(View view, CustomViewCallback callback) {
                if (customView != null) {
                    callback.onCustomViewHidden();
                    return;
                }
                customView = view;
                customViewCallback = callback;
                fullscreenContainer.addView(customView, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                fullscreenContainer.setVisibility(View.VISIBLE);
                fullscreenContainer.setElevation(dp(fullscreenElevationDp));
                fullscreenContainer.bringToFront();
            }

            @Override
            public void onHideCustomView() {
                if (customView == null) return;
                fullscreenContainer.removeView(customView);
                fullscreenContainer.setVisibility(View.GONE);
                customView = null;
                if (customViewCallback != null) customViewCallback.onCustomViewHidden();
            }
        });

        wv.setOnLongClickListener(v -> {
            WebView.HitTestResult result = wv.getHitTestResult();
            if (result == null || result.getExtra() == null) return false;
            int type = result.getType();
            String extra = result.getExtra();
            String menuType = null;
            if (type == WebView.HitTestResult.IMAGE_TYPE || type == WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE) {
                menuType = "image";
            } else if (type == WebView.HitTestResult.SRC_ANCHOR_TYPE) {
                menuType = "link";
            }
            if (menuType != null) {
                try {
                    JSONObject o = new JSONObject();
                    o.put("type", menuType);
                    o.put("url", extra);
                    dispatchJs("contextMenu", o.toString());
                    return true;
                } catch (Exception ignored) {}
            }
            return false;
        });

        wv.setFindListener((activeMatchOrdinal, numberOfMatches, isDoneCounting) -> {
            if (tab.id.equals(activeTabId) && isDoneCounting) {
                try {
                    JSONObject o = new JSONObject();
                    o.put("active", numberOfMatches > 0 ? (activeMatchOrdinal + 1) : 0);
                    o.put("total", numberOfMatches);
                    dispatchJs("findResult", o.toString());
                } catch (Exception ignored) {}
            }
        });

        wv.setDownloadListener((url, userAgent, contentDisposition, mimetype, contentLength) ->
                enqueueDownload(url, userAgent, contentDisposition, mimetype));

        return wv;
    }

    private boolean isGenericMime(String mimetype) {
        if (mimetype == null) return true;
        String m = mimetype.trim().toLowerCase();
        return m.isEmpty()
                || "application/octet-stream".equals(m)
                || "binary/octet-stream".equals(m)
                || "application/force-download".equals(m)
                || "application/download".equals(m)
                || "application/unknown".equals(m)
                || "*/*".equals(m);
    }

    private void enqueueDownload(String url, String userAgent, String contentDisposition, String mimetype) {
        if (url == null || (!url.startsWith("http://") && !url.startsWith("https://"))) {
            dispatchJs("toast", JSONObject.quote("暂不支持该链接格式下载"));
            return;
        }
        String effectiveMime = isGenericMime(mimetype) ? null : mimetype;
        String fileName = URLUtil.guessFileName(url, contentDisposition, effectiveMime);
        if (fileName != null && fileName.toLowerCase().endsWith(".apk.bin")) {
            fileName = fileName.substring(0, fileName.length() - 4);
        }
        final String finalFileName = TextUtils.isEmpty(fileName) ? ("download_" + System.currentTimeMillis()) : fileName;
        final String finalMime = finalFileName.toLowerCase().endsWith(".apk")
                ? "application/vnd.android.package-archive"
                : (effectiveMime != null ? effectiveMime : "*/*");

        activity.runOnUiThread(() -> {
            try {
                JSONObject o = new JSONObject();
                o.put("url", url);
                o.put("userAgent", userAgent == null ? "" : userAgent);
                o.put("fileName", finalFileName);
                o.put("mimeType", finalMime);
                dispatchJs("confirmDownload", o.toString());
            } catch (Exception ignored) {}
        });
    }

    private void startDownloadTask(DownloadTask task) {
        new Thread(() -> {
            HttpURLConnection conn = null;
            InputStream in = null;
            FileOutputStream out = null;
            try {
                task.status = 2;
                File tempFile = new File(task.tempPath);
                long existing = tempFile.exists() ? tempFile.length() : 0;
                task.downloadedSize = existing;

                String currentUrl = task.url;
                int redirects = 0;
                while (redirects < 6) {
                    if (task.cancelRequested || task.pauseRequested) return;
                    conn = (HttpURLConnection) new URL(currentUrl).openConnection();
                    conn.setConnectTimeout(15000);
                    conn.setReadTimeout(20000);
                    conn.setInstanceFollowRedirects(false);
                    if (!TextUtils.isEmpty(task.userAgent)) {
                        conn.setRequestProperty("User-Agent", task.userAgent);
                    }
                    String cookies = CookieManager.getInstance().getCookie(currentUrl);
                    if (!TextUtils.isEmpty(cookies)) {
                        conn.setRequestProperty("Cookie", cookies);
                    }
                    String[] creds = findHttpAuthCreds(currentUrl);
                    if (creds != null) {
                        String basic = Base64.encodeToString(
                                (creds[0] + ":" + creds[1]).getBytes(StandardCharsets.UTF_8),
                                Base64.NO_WRAP);
                        conn.setRequestProperty("Authorization", "Basic " + basic);
                    }
                    if (existing > 0) {
                        conn.setRequestProperty("Range", "bytes=" + existing + "-");
                    }
                    int code = conn.getResponseCode();
                    if (code == HttpURLConnection.HTTP_MOVED_TEMP
                            || code == HttpURLConnection.HTTP_MOVED_PERM
                            || code == HttpURLConnection.HTTP_SEE_OTHER
                            || code == 307 || code == 308) {
                        String loc = conn.getHeaderField("Location");
                        conn.disconnect();
                        if (TextUtils.isEmpty(loc)) break;
                        currentUrl = new URL(new URL(currentUrl), loc).toString();
                        redirects++;
                        continue;
                    }
                    break;
                }

                if (conn == null) throw new Exception("连接失败");
                int code = conn.getResponseCode();

                if (code == HttpURLConnection.HTTP_UNAUTHORIZED) {
                    String wwwAuth = conn.getHeaderField("WWW-Authenticate");
                    String[] creds = findHttpAuthCreds(currentUrl);
                    if (creds != null && wwwAuth != null && wwwAuth.toLowerCase().startsWith("digest ")) {
                        String digestHeader = buildDigestAuthHeader(creds[0], creds[1], "GET", new URL(currentUrl).getFile(), wwwAuth);
                        if (digestHeader != null) {
                            conn.disconnect();
                            conn = (HttpURLConnection) new URL(currentUrl).openConnection();
                            conn.setConnectTimeout(15000);
                            conn.setReadTimeout(20000);
                            if (!TextUtils.isEmpty(task.userAgent)) conn.setRequestProperty("User-Agent", task.userAgent);
                            String cookies = CookieManager.getInstance().getCookie(currentUrl);
                            if (!TextUtils.isEmpty(cookies)) conn.setRequestProperty("Cookie", cookies);
                            if (existing > 0) conn.setRequestProperty("Range", "bytes=" + existing + "-");
                            conn.setRequestProperty("Authorization", digestHeader);
                            code = conn.getResponseCode();
                        }
                    }
                }

                if (code == 416) {
                    conn.disconnect();
                    existing = 0;
                    task.downloadedSize = 0;
                    if (tempFile.exists()) tempFile.delete();
                    conn = (HttpURLConnection) new URL(currentUrl).openConnection();
                    conn.setConnectTimeout(15000);
                    conn.setReadTimeout(20000);
                    if (!TextUtils.isEmpty(task.userAgent)) conn.setRequestProperty("User-Agent", task.userAgent);
                    String cookies = CookieManager.getInstance().getCookie(currentUrl);
                    if (!TextUtils.isEmpty(cookies)) conn.setRequestProperty("Cookie", cookies);
                    String[] creds = findHttpAuthCreds(currentUrl);
                    if (creds != null) {
                        String basic = Base64.encodeToString(
                                (creds[0] + ":" + creds[1]).getBytes(StandardCharsets.UTF_8),
                                Base64.NO_WRAP);
                        conn.setRequestProperty("Authorization", "Basic " + basic);
                    }
                    code = conn.getResponseCode();
                }

                if (code < 200 || code >= 300) {
                    throw new Exception("HTTP " + code);
                }

                boolean append = (code == 206 && existing > 0);
                long contentLen = conn.getContentLengthLong();
                if (contentLen > 0) {
                    task.totalSize = append ? (existing + contentLen) : contentLen;
                }
                if (!append) {
                    task.downloadedSize = 0;
                }

                in = conn.getInputStream();
                out = new FileOutputStream(tempFile, append);
                byte[] buf = new byte[8192];
                int n;
                long lastSave = System.currentTimeMillis();
                while ((n = in.read(buf)) != -1) {
                    if (task.cancelRequested) {
                        out.close();
                        tempFile.delete();
                        return;
                    }
                    if (task.pauseRequested) {
                        task.status = 4;
                        saveDownloads();
                        return;
                    }
                    out.write(buf, 0, n);
                    task.downloadedSize += n;
                    long now = System.currentTimeMillis();
                    if (now - lastSave > 1500) {
                        saveDownloads();
                        lastSave = now;
                    }
                }
                out.flush();
                out.close();
                out = null;

                String savedUri = saveTempToDownloads(tempFile, task.title, task.mimeType);
                tempFile.delete();
                task.contentUri = savedUri;
                if (task.totalSize <= 0) task.totalSize = task.downloadedSize;
                task.status = 8;
                task.time = System.currentTimeMillis();
                saveDownloads();

                activity.runOnUiThread(() ->
                        dispatchJs("toast", JSONObject.quote("下载完成: " + task.title)));
            } catch (Exception e) {
                if (!task.pauseRequested && !task.cancelRequested) {
                    task.status = 16;
                    saveDownloads();
                }
            } finally {
                try { if (in != null) in.close(); } catch (Exception ignored) {}
                try { if (out != null) out.close(); } catch (Exception ignored) {}
                if (conn != null) conn.disconnect();
            }
        }).start();
    }

    private String[] findHttpAuthCreds(String urlStr) {
        try {
            URL u = new URL(urlStr);
            String host = u.getHost() != null ? u.getHost().toLowerCase() : "";
            int port = u.getPort();
            if (port > 0) {
                String[] c = httpAuthCache.get(host + ":" + port);
                if (c != null) return c;
            }
            return httpAuthCache.get(host);
        } catch (Exception e) {
            return null;
        }
    }

    private String buildDigestAuthHeader(String user, String pass, String method, String uri, String wwwAuth) {
        try {
            if (TextUtils.isEmpty(uri)) uri = "/";
            String realm = extractAuthParam(wwwAuth, "realm");
            String nonce = extractAuthParam(wwwAuth, "nonce");
            String qop = extractAuthParam(wwwAuth, "qop");
            String opaque = extractAuthParam(wwwAuth, "opaque");
            if (realm == null || nonce == null) return null;

            String ha1 = md5Hex(user + ":" + realm + ":" + pass);
            String ha2 = md5Hex(method + ":" + uri);
            StringBuilder sb = new StringBuilder();
            sb.append("Digest username=\"").append(user).append("\"")
              .append(", realm=\"").append(realm).append("\"")
              .append(", nonce=\"").append(nonce).append("\"")
              .append(", uri=\"").append(uri).append("\"");

            if (qop != null && qop.contains("auth")) {
                String nc = "00000001";
                String cnonce = Long.toHexString(System.currentTimeMillis());
                String resp = md5Hex(ha1 + ":" + nonce + ":" + nc + ":" + cnonce + ":auth:" + ha2);
                sb.append(", qop=auth, nc=").append(nc)
                  .append(", cnonce=\"").append(cnonce).append("\"")
                  .append(", response=\"").append(resp).append("\"");
            } else {
                String resp = md5Hex(ha1 + ":" + nonce + ":" + ha2);
                sb.append(", response=\"").append(resp).append("\"");
            }
            if (opaque != null) {
                sb.append(", opaque=\"").append(opaque).append("\"");
            }
            return sb.toString();
        } catch (Exception e) {
            return null;
        }
    }

    private String extractAuthParam(String header, String key) {
        Matcher m = Pattern
                .compile(key + "\\s*=\\s*(?:\"([^\"]*)\"|([^,\\s]+))", Pattern.CASE_INSENSITIVE)
                .matcher(header);
        if (m.find()) {
            return m.group(1) != null ? m.group(1) : m.group(2);
        }
        return null;
    }

    private String md5Hex(String s) throws Exception {
        byte[] bytes = MessageDigest.getInstance("MD5")
                .digest(s.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b & 0xff));
        return sb.toString();
    }

    private String saveTempToDownloads(File tempFile, String fileName, String mimeType) throws Exception {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentResolver resolver = activity.getContentResolver();
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
            if (!TextUtils.isEmpty(mimeType) && !"*/*".equals(mimeType)) {
                cv.put(MediaStore.Downloads.MIME_TYPE, mimeType);
            }
            cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            cv.put(MediaStore.Downloads.IS_PENDING, 1);

            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) throw new Exception("无法创建下载文件");
            try (InputStream fis = new FileInputStream(tempFile);
                 OutputStream os = resolver.openOutputStream(uri)) {
                if (os == null) throw new Exception("无法写入下载文件");
                byte[] buf = new byte[8192];
                int n;
                while ((n = fis.read(buf)) != -1) {
                    os.write(buf, 0, n);
                }
            }
            cv.clear();
            cv.put(MediaStore.Downloads.IS_PENDING, 0);
            resolver.update(uri, cv, null, null);
            return uri.toString();
        } else {
            File dlDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (!dlDir.exists()) dlDir.mkdirs();
            File dest = new File(dlDir, fileName);
            int idx = 1;
            while (dest.exists()) {
                int dot = fileName.lastIndexOf('.');
                String name = dot > 0
                        ? fileName.substring(0, dot) + "(" + idx + ")" + fileName.substring(dot)
                        : fileName + "(" + idx + ")";
                dest = new File(dlDir, name);
                idx++;
            }
            try (InputStream fis = new FileInputStream(tempFile);
                 OutputStream os = new FileOutputStream(dest)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = fis.read(buf)) != -1) {
                    os.write(buf, 0, n);
                }
            }
            return FileProvider.getUriForFile(activity, activity.getPackageName() + ".fileprovider", dest).toString();
        }
    }

    private boolean isAdHost(String host) {
        if (host == null) return false;
        host = host.toLowerCase();
        if (DEFAULT_AD_HOSTS.contains(host) || customAdHosts.contains(host)) return true;
        for (String ad : DEFAULT_AD_HOSTS) {
            if (host.endsWith("." + ad)) return true;
        }
        for (String ad : customAdHosts) {
            if (host.endsWith("." + ad)) return true;
        }
        return false;
    }

    private void loadUrlInTab(TabItem tab, String url) {
        tab.isHome = false;
        tab.hasSslError = false;
        tab.faviconBitmap = null;
        tab.faviconBase64 = null;
        tab.url = url;
        tab.title = url;
        if (tab.id.equals(activeTabId)) {
            updateTopBarTitle(tab);
        }
        tab.webView.loadUrl(url);
    }

    private void switchTabInternal(String id) {
        activeTabId = id;
        for (TabItem t : tabs) {
            t.webView.setVisibility(t.id.equals(id) ? View.VISIBLE : View.GONE);
        }
    }

    private void setUiExpandedInternal(boolean expanded) {
        isUiExpanded = expanded;
        TabItem active = getActiveTab();
        boolean showTopBar = (active != null && !active.isHome);
        FrameLayout.LayoutParams uiLp = (FrameLayout.LayoutParams) uiWebView.getLayoutParams();
        if (expanded) {
            if (topBarContainer != null) {
                topBarContainer.setVisibility(showTopBar ? View.VISIBLE : View.GONE);
            }
            uiLp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            uiLp.gravity = Gravity.NO_GRAVITY;
            uiWebView.setLayoutParams(uiLp);
            uiWebView.bringToFront();
        } else {
            if (topBarContainer != null) {
                topBarContainer.setVisibility(showTopBar ? View.VISIBLE : View.GONE);
                if (showTopBar) topBarContainer.bringToFront();
            }
            uiLp.height = dp(bottomBarHeightDp);
            uiLp.gravity = Gravity.BOTTOM;
            uiWebView.setLayoutParams(uiLp);
            uiWebView.bringToFront();
        }
        updateContainerMargins();
    }

    private void updateContainerMargins() {
        TabItem active = getActiveTab();
        boolean showTopBar = (active != null && !active.isHome);
        FrameLayout.LayoutParams tabLp = (FrameLayout.LayoutParams) tabContainer.getLayoutParams();
        if (!showTopBar) {
            tabLp.topMargin = 0;
            tabLp.bottomMargin = 0;
        } else {
            int topH = isTopCompact ? dp(topCompactHeightDp) : dp(topBarHeightDp);
            if (topBarContainer != null) {
                FrameLayout.LayoutParams barLp = (FrameLayout.LayoutParams) topBarContainer.getLayoutParams();
                barLp.height = topH;
                topBarContainer.setLayoutParams(barLp);
            }
            tabLp.topMargin = topH;
            tabLp.bottomMargin = dp(bottomBarHeightDp);
        }
        tabContainer.setLayoutParams(tabLp);
    }

    private TabItem getActiveTab() {
        return findTab(activeTabId);
    }

    private TabItem findTab(String id) {
        if (id == null) return null;
        for (TabItem t : tabs) {
            if (t.id.equals(id)) return t;
        }
        return null;
    }

    private void notifyStateChanged() {
        TabItem active = getActiveTab();
        if (active == null) return;
        try {
            JSONObject o = new JSONObject();
            o.put("id", active.id);
            o.put("url", active.url);
            o.put("title", active.title);
            o.put("progress", active.progress);
            o.put("isHome", active.isHome);
            o.put("canGoBack", canReallyGoBack(active));
            o.put("canGoForward", !active.isHome && active.webView.canGoForward());
            o.put("blockedCount", blockedCount);
            o.put("favicon", active.faviconBase64 != null ? active.faviconBase64 : "");
            dispatchJs("state", o.toString());
        } catch (Exception ignored) {}
    }

    private void notifyTabsChanged() {
        dispatchJs("tabs", getTabsJson());
    }

    private void dispatchJs(String event, String json) {
        String js = "if(window.onBrowserEvent) window.onBrowserEvent(" + JSONObject.quote(event) + "," + json + ");";
        uiWebView.evaluateJavascript(js, null);
    }

    private Drawable createDefaultFaviconDrawable(int sizePx) {
        return new Drawable() {
            final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            {
                p.setStyle(Paint.Style.STROKE);
                p.setColor(Color.parseColor("#9AA0A6"));
                p.setStrokeCap(Paint.Cap.ROUND);
            }
            @Override
            public void draw(Canvas c) {
                float s = sizePx / 24f;
                c.save();
                c.scale(s, s);
                p.setStrokeWidth(1.6f);
                c.drawCircle(12, 12, 6.8f, p);
                c.save();
                c.rotate(-32, 12, 12);
                c.drawArc(2.5f, 9.2f, 21.5f, 14.8f, -35, 250, false, p);
                c.restore();
                c.restore();
            }
            @Override public void setAlpha(int alpha) { p.setAlpha(alpha); }
            @Override public void setColorFilter(ColorFilter cf) { p.setColorFilter(cf); }
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
            @Override public int getIntrinsicWidth() { return sizePx; }
            @Override public int getIntrinsicHeight() { return sizePx; }
        };
    }

    private Drawable createShieldDrawable(int sizePx) {
        final int color = shieldColorInt;
        return new Drawable() {
            final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override
            public void draw(Canvas c) {
                float s = sizePx / 24f;
                c.save();
                c.scale(s, s);
                Path shield = new Path();
                shield.moveTo(12, 2);
                shield.lineTo(20, 5.5f);
                shield.lineTo(20, 11.5f);
                shield.cubicTo(20, 16.8f, 16.6f, 20.6f, 12, 22);
                shield.cubicTo(7.4f, 20.6f, 4, 16.8f, 4, 11.5f);
                shield.lineTo(4, 5.5f);
                shield.close();
                p.setStyle(Paint.Style.FILL);
                p.setColor(color);
                c.drawPath(shield, p);

                Path bolt = new Path();
                bolt.moveTo(13, 6.5f);
                bolt.lineTo(9.2f, 12.6f);
                bolt.lineTo(12, 12.6f);
                bolt.lineTo(11, 17.5f);
                bolt.lineTo(14.8f, 11.4f);
                bolt.lineTo(12, 11.4f);
                bolt.close();
                p.setColor(Color.WHITE);
                c.drawPath(bolt, p);
                c.restore();
            }
            @Override public void setAlpha(int alpha) { p.setAlpha(alpha); }
            @Override public void setColorFilter(ColorFilter cf) { p.setColorFilter(cf); }
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
            @Override public int getIntrinsicWidth() { return sizePx; }
            @Override public int getIntrinsicHeight() { return sizePx; }
        };
    }

    private Drawable createEnterDrawable(int sizePx) {
        final int color = actionIconColorInt;
        return new Drawable() {
            final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            {
                p.setStyle(Paint.Style.STROKE);
                p.setColor(color);
                p.setStrokeCap(Paint.Cap.ROUND);
                p.setStrokeJoin(Paint.Join.ROUND);
            }
            @Override
            public void draw(Canvas c) {
                float s = sizePx / 24f;
                c.save();
                c.scale(s, s);
                p.setStrokeWidth(1.9f);
                Path path = new Path();
                path.moveTo(19, 6);
                path.lineTo(19, 13);
                path.lineTo(6, 13);
                c.drawPath(path, p);
                Path arrow = new Path();
                arrow.moveTo(10, 9);
                arrow.lineTo(6, 13);
                arrow.lineTo(10, 17);
                c.drawPath(arrow, p);
                c.restore();
            }
            @Override public void setAlpha(int alpha) { p.setAlpha(alpha); }
            @Override public void setColorFilter(ColorFilter cf) { p.setColorFilter(cf); }
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
            @Override public int getIntrinsicWidth() { return sizePx; }
            @Override public int getIntrinsicHeight() { return sizePx; }
        };
    }

    private Drawable createBookmarkAddDrawable(int sizePx) {
        final int color = actionIconColorInt;
        return new Drawable() {
            final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            {
                p.setStyle(Paint.Style.STROKE);
                p.setColor(color);
                p.setStrokeCap(Paint.Cap.ROUND);
                p.setStrokeJoin(Paint.Join.ROUND);
            }
            @Override
            public void draw(Canvas c) {
                float s = sizePx / 24f;
                c.save();
                c.scale(s, s);
                p.setStrokeWidth(1.8f);
                Path bm = new Path();
                bm.moveTo(6, 4);
                bm.lineTo(18, 4);
                bm.lineTo(18, 20);
                bm.lineTo(12, 15.8f);
                bm.lineTo(6, 20);
                bm.close();
                c.drawPath(bm, p);
                c.drawLine(12, 8.2f, 12, 12.8f, p);
                c.drawLine(9.7f, 10.5f, 14.3f, 10.5f, p);
                c.restore();
            }
            @Override public void setAlpha(int alpha) { p.setAlpha(alpha); }
            @Override public void setColorFilter(ColorFilter cf) { p.setColorFilter(cf); }
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
            @Override public int getIntrinsicWidth() { return sizePx; }
            @Override public int getIntrinsicHeight() { return sizePx; }
        };
    }

    private Drawable createRefreshDrawable(int sizePx) {
        final int color = actionIconColorInt;
        return new Drawable() {
            final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            {
                p.setStyle(Paint.Style.STROKE);
                p.setColor(color);
                p.setStrokeCap(Paint.Cap.ROUND);
                p.setStrokeJoin(Paint.Join.ROUND);
            }
            @Override
            public void draw(Canvas c) {
                float s = sizePx / 24f;
                c.save();
                c.scale(s, s);
                p.setStrokeWidth(1.8f);
                c.drawArc(4.5f, 4.5f, 19.5f, 19.5f, 35, 290, false, p);
                Path arrow = new Path();
                arrow.moveTo(16.2f, 5.2f);
                arrow.lineTo(19.5f, 5.5f);
                arrow.lineTo(18.8f, 8.8f);
                c.drawPath(arrow, p);
                c.restore();
            }
            @Override public void setAlpha(int alpha) { p.setAlpha(alpha); }
            @Override public void setColorFilter(ColorFilter cf) { p.setColorFilter(cf); }
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
            @Override public int getIntrinsicWidth() { return sizePx; }
            @Override public int getIntrinsicHeight() { return sizePx; }
        };
    }
}
