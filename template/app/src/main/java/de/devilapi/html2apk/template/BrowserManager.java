package de.devilapi.html2apk.template;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Environment;
import android.os.Message;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.GeolocationPermissions;
import android.webkit.HttpAuthHandler;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.SslErrorHandler;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BrowserManager {

    private final Activity activity;
    private final WebView uiWebView;
    private final FrameLayout tabContainer;
    private final FrameLayout fullscreenContainer;

    private final List<TabItem> tabs = new ArrayList<>();
    private String activeTabId = null;
    private int tabCounter = 1;

    private boolean adBlockEnabled = true;
    private boolean desktopMode = false;
    private boolean blockAppJump = true;
    private boolean darkMode = false;
    private int blockedCount = 0;

    private View customView = null;
    private WebChromeClient.CustomViewCallback customViewCallback = null;

    private static final String MOBILE_UA = "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36";
    private static final String DESKTOP_UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36";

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
        String title = "新标签页";
        int progress = 100;
        boolean isHome = true;
        WebView webView;
    }

    public BrowserManager(Activity activity, WebView uiWebView, FrameLayout tabContainer, FrameLayout fullscreenContainer) {
        this.activity = activity;
        this.uiWebView = uiWebView;
        this.tabContainer = tabContainer;
        this.fullscreenContainer = fullscreenContainer;
    }

    @JavascriptInterface
    public String createTab(String url, boolean switchToIt) {
        final String id = "tab_" + (tabCounter++);
        activity.runOnUiThread(() -> {
            TabItem tab = new TabItem();
            tab.id = id;
            tab.webView = buildBrowserWebView(tab);
            tabs.add(tab);
            tabContainer.addView(tab.webView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            if (switchToIt || activeTabId == null) {
                switchTabInternal(id);
            }
            if (url != null && !url.trim().isEmpty()) {
                loadUrlInTab(tab, url);
            } else {
                setUiExpandedInternal(true);
            }
            notifyTabsChanged();
        });
        return id;
    }

    @JavascriptInterface
    public void switchTab(String id) {
        activity.runOnUiThread(() -> {
            switchTabInternal(id);
            TabItem active = getActiveTab();
            if (active != null) {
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
                setUiExpandedInternal(next.isHome);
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
                active.title = "主页";
            }
            setUiExpandedInternal(true);
            notifyStateChanged();
        });
    }

    @JavascriptInterface
    public void goBack() {
        activity.runOnUiThread(() -> {
            TabItem active = getActiveTab();
            if (active != null && !active.isHome && active.webView.canGoBack()) {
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
            if (active != null && active.webView.canGoForward()) {
                active.isHome = false;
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
        activity.runOnUiThread(() -> setUiExpandedInternal(expanded));
    }

    @JavascriptInterface
    public void setConfig(boolean adBlock, boolean desktop, boolean blockJump) {
        this.adBlockEnabled = adBlock;
        this.desktopMode = desktop;
        this.blockAppJump = blockJump;
        activity.runOnUiThread(() -> {
            String ua = desktop ? DESKTOP_UA : MOBILE_UA;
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
    public void findInPage(String text) {
        activity.runOnUiThread(() -> {
            TabItem active = getActiveTab();
            if (active != null && !active.isHome) {
                if (text == null || text.isEmpty()) active.webView.clearMatches();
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
        activity.runOnUiThread(() -> {
            TabItem active = getActiveTab();
            if (active != null) active.webView.clearMatches();
        });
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
                Toast.makeText(activity, clearCookies ? "已清理缓存与登录Cookie" : "已清理网页缓存", Toast.LENGTH_SHORT).show();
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
        TabItem active = getActiveTab();
        if (active != null && !active.isHome) {
            if (active.webView.canGoBack()) {
                active.webView.goBack();
                return true;
            } else {
                goHome();
                return true;
            }
        }
        return false;
    }

    public void cleanupOnExit() {
        try {
            for (TabItem t : tabs) {
                if (t.webView != null) {
                    t.webView.stopLoading();
                    t.webView.clearHistory();
                    t.webView.clearFormData();
                    t.webView.clearCache(true);
                    tabContainer.removeView(t.webView);
                    t.webView.destroy();
                }
            }
            tabs.clear();
            if (uiWebView != null) {
                uiWebView.clearCache(true);
            }
            deleteDirQuietly(activity.getCacheDir());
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
        s.setUserAgentString(desktopMode ? DESKTOP_UA : MOBILE_UA);
        if (Build.VERSION.SDK_INT >= 33) {
            s.setAlgorithmicDarkeningAllowed(darkMode);
        }

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(wv, true);

        wv.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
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
                return super.shouldInterceptRequest(view, request);
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                tab.url = url;
                tab.isHome = false;
                if (tab.id.equals(activeTabId)) notifyStateChanged();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                tab.url = url;
                if (tab.id.equals(activeTabId)) {
                    notifyStateChanged();
                    notifyTabsChanged();
                }
            }

            @Override
            public void onReceivedHttpAuthRequest(WebView view, HttpAuthHandler handler, String host, String realm) {
                activity.runOnUiThread(() -> {
                    LinearLayout layout = new LinearLayout(activity);
                    layout.setOrientation(LinearLayout.VERTICAL);
                    int pad = (int) TypedValue.applyDimension(
                            TypedValue.COMPLEX_UNIT_DIP, 18, activity.getResources().getDisplayMetrics());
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
                            .setTitle("需要身份验证")
                            .setMessage(host + (realm != null && !realm.isEmpty() ? "\n(" + realm + ")" : ""))
                            .setView(layout)
                            .setCancelable(false)
                            .setPositiveButton("登录", (d, w) ->
                                    handler.proceed(userInput.getText().toString(), passInput.getText().toString()))
                            .setNegativeButton("取消", (d, w) -> handler.cancel())
                            .show();
                });
            }

            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                activity.runOnUiThread(() -> new AlertDialog.Builder(activity)
                        .setTitle("安全证书提醒")
                        .setMessage("该网站的安全证书不受系统信任（常见于内网 NAS / 路由器自签名证书），是否继续访问？")
                        .setPositiveButton("继续访问", (d, w) -> handler.proceed())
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
                if (title != null && !title.isEmpty()) {
                    tab.title = title;
                    if (tab.id.equals(activeTabId)) {
                        notifyStateChanged();
                        notifyTabsChanged();
                    }
                }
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
            if (type == WebView.HitTestResult.IMAGE_TYPE || type == WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE) {
                new AlertDialog.Builder(activity)
                        .setTitle("图片操作")
                        .setItems(new String[]{"保存图片", "新标签页查看大图", "复制图片链接"}, (d, which) -> {
                            if (which == 0) enqueueDownload(extra, null, null, "image/jpeg");
                            else if (which == 1) createTab(extra, true);
                            else copyToClipboard(extra);
                        }).show();
                return true;
            } else if (type == WebView.HitTestResult.SRC_ANCHOR_TYPE) {
                new AlertDialog.Builder(activity)
                        .setTitle("链接操作")
                        .setItems(new String[]{"在新标签页打开", "复制链接地址"}, (d, which) -> {
                            if (which == 0) createTab(extra, true);
                            else copyToClipboard(extra);
                        }).show();
                return true;
            }
            return false;
        });

        wv.setDownloadListener((url, userAgent, contentDisposition, mimetype, contentLength) ->
                enqueueDownload(url, userAgent, contentDisposition, mimetype));

        return wv;
    }

    private void enqueueDownload(String url, String userAgent, String contentDisposition, String mimetype) {
        try {
            if (url != null && (url.startsWith("http://") || url.startsWith("https://"))) {
                DownloadManager.Request req = new DownloadManager.Request(Uri.parse(url));
                if (mimetype != null) req.setMimeType(mimetype);
                String cookies = CookieManager.getInstance().getCookie(url);
                if (cookies != null) req.addRequestHeader("Cookie", cookies);
                if (userAgent != null) req.addRequestHeader("User-Agent", userAgent);
                String fileName = URLUtil.guessFileName(url, contentDisposition, mimetype);
                req.setTitle(fileName);
                req.setDescription("正在下载文件...");
                req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName);
                DownloadManager dm = (DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE);
                if (dm != null) {
                    dm.enqueue(req);
                    Toast.makeText(activity, "开始下载: " + fileName, Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            Toast.makeText(activity, "暂不支持该链接格式下载", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(activity, "下载失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void copyToClipboard(String text) {
        ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("url", text));
            Toast.makeText(activity, "已复制链接", Toast.LENGTH_SHORT).show();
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
        tab.url = url;
        tab.webView.loadUrl(url);
    }

    private void switchTabInternal(String id) {
        activeTabId = id;
        for (TabItem t : tabs) {
            t.webView.setVisibility(t.id.equals(id) ? View.VISIBLE : View.GONE);
        }
    }

    private void setUiExpandedInternal(boolean expanded) {
        int barHeightPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 56, activity.getResources().getDisplayMetrics());

        FrameLayout.LayoutParams uiLp = (FrameLayout.LayoutParams) uiWebView.getLayoutParams();
        FrameLayout.LayoutParams tabLp = (FrameLayout.LayoutParams) tabContainer.getLayoutParams();

        if (expanded) {
            uiLp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            uiLp.gravity = Gravity.NO_GRAVITY;
            tabLp.bottomMargin = 0;
            uiWebView.bringToFront();
        } else {
            uiLp.height = barHeightPx;
            uiLp.gravity = Gravity.BOTTOM;
            tabLp.bottomMargin = barHeightPx;
            uiWebView.bringToFront();
        }
        uiWebView.setLayoutParams(uiLp);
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
            o.put("canGoBack", !active.isHome && active.webView.canGoBack());
            o.put("canGoForward", active.webView.canGoForward());
            o.put("blockedCount", blockedCount);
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
}
