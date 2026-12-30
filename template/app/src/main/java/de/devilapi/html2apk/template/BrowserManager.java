package de.devilapi.html2apk.template;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Message;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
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
    private int blockedCount = 0;

    private View customView = null;
    private WebChromeClient.CustomViewCallback customViewCallback = null;

    private static final String MOBILE_UA = "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36";
    private static final String DESKTOP_UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36";

    private static final Set<String> AD_HOSTS = new HashSet<>(Arrays.asList(
            "pos.baidu.com", "cpro.baidu.com", "hm.baidu.com", "dup.baidustatic.com",
            "pagead2.googlesyndication.com", "googleads.g.doubleclick.net", "ad.doubleclick.net",
            "www.googletagmanager.com", "www.google-analytics.com",
            "tanx.com", "alimama.com", "mmstat.com",
            "cnzz.com", "umeng.com", "51.la", "growingio.com",
            "pangolin-sdk-toutiao.com", "gdt.qq.com", "e.qq.com"
    ));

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
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        s.setUserAgentString(desktopMode ? DESKTOP_UA : MOBILE_UA);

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

        wv.setDownloadListener((url, userAgent, contentDisposition, mimetype, contentLength) ->
                Toast.makeText(activity, "捕获下载链接，可在浏览器内接入原生下载器", Toast.LENGTH_SHORT).show());

        return wv;
    }

    private boolean isAdHost(String host) {
        if (host == null) return false;
        host = host.toLowerCase();
        if (AD_HOSTS.contains(host)) return true;
        for (String ad : AD_HOSTS) {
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
