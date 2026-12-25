package de.devilapi.html2apk.template;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.work.Worker;
import androidx.work.WorkerParameters;
import androidx.webkit.WebViewAssetLoader;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class SilentWorker extends Worker {
    public SilentWorker(Context context, WorkerParameters params) {
        super(context, params);
    }

    @Override
    public Result doWork() {
        String workName = getInputData().getString("workName");
        SharedPreferences sp = getApplicationContext().getSharedPreferences("html2apk_work", Context.MODE_PRIVATE);
        String content = sp.getString(workName + "_content", "");
        boolean isUrl = sp.getBoolean(workName + "_isUrl", false);
        if (content == null || content.trim().isEmpty()) return Result.success();

        CountDownLatch latch = new CountDownLatch(1);
        Handler main = new Handler(Looper.getMainLooper());
        final WebView[] holder = new WebView[1];

        main.post(() -> {
            try {
                WebView wv = new WebView(getApplicationContext());
                holder[0] = wv;
                WebSettings ws = wv.getSettings();
                ws.setJavaScriptEnabled(true);
                ws.setDomStorageEnabled(true);

                WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
                        .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(getApplicationContext()))
                        .build();

                wv.setWebViewClient(new WebViewClient() {
                    @Override
                    public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                        WebResourceResponse resp = loader.shouldInterceptRequest(request.getUrl());
                        return resp != null ? resp : super.shouldInterceptRequest(view, request);
                    }
                });

                wv.addJavascriptInterface(new Object() {
                    @JavascriptInterface
                    public void saveResult(String key, String value) {
                        sp.edit().putString("res_" + key, value).apply();
                    }
                    public void done() {
                        latch.countDown();
                    }
                }, "SilentBridge");

                if (isUrl) {
                    wv.loadUrl(content);
                } else {
                    String html = "<!DOCTYPE html><html><script>" + content + "</script></html>";
                    wv.loadDataWithBaseURL("https://" + WebViewAssetLoader.DEFAULT_DOMAIN + "/assets/site/",
                            html, "text/html", "UTF-8", null);
                }
            } catch (Exception e) {
                latch.countDown();
            }
        });

        try {
            latch.await(25, TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {}

        main.post(() -> {
            if (holder[0] != null) {
                try { holder[0].destroy(); } catch (Exception ignored) {}
            }
        });
        return Result.success();
    }
}
