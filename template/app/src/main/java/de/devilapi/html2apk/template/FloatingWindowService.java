package de.devilapi.html2apk.template;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class FloatingWindowService extends Service {
    public static volatile boolean running = false;
    private WindowManager wm;
    private LinearLayout container;
    private WebView webView;
    private WindowManager.LayoutParams params;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) return START_NOT_STICKY;
        String content = intent.getStringExtra("content");
        boolean isUrl = intent.getBooleanExtra("isUrl", false);
        int widthDp = intent.getIntExtra("widthDp", 240);
        int heightDp = intent.getIntExtra("heightDp", 180);

        stopFloating();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        float density = getResources().getDisplayMetrics().density;

        int type = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        params = new WindowManager.LayoutParams(
                Math.round(widthDp * density),
                Math.round(heightDp * density),
                type,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 60;
        params.y = 200;

        container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setBackgroundColor(Color.parseColor("#E6222222"));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setBackgroundColor(Color.parseColor("#333333"));
        header.setPadding(16, 8, 16, 8);

        TextView dragHandle = new TextView(this);
        dragHandle.setText("≡ 拖动悬浮窗");
        dragHandle.setTextColor(Color.WHITE);
        dragHandle.setTextSize(12);
        header.addView(dragHandle, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView closeBtn = new TextView(this);
        closeBtn.setText("✕");
        closeBtn.setTextColor(Color.parseColor("#FF6B6B"));
        closeBtn.setTextSize(14);
        closeBtn.setPadding(16, 0, 8, 0);
        closeBtn.setOnClickListener(v -> stopSelf());
        header.addView(closeBtn);

        header.setOnTouchListener(new View.OnTouchListener() {
            private int initX, initY;
            private float touchX, touchY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initX = params.x;
                        initY = params.y;
                        touchX = event.getRawX();
                        touchY = event.getRawY();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        params.x = initX + (int) (event.getRawX() - touchX);
                        params.y = initY + (int) (event.getRawY() - touchY);
                        if (wm != null && container != null) wm.updateViewLayout(container, params);
                        return true;
                }
                return false;
            }
        });

        webView = new WebView(this);
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        webView.setBackgroundColor(Color.TRANSPARENT);
        webView.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void close() {
                stopSelf();
            }
        }, "FloatingBridge");

        if (isUrl) webView.loadUrl(content != null ? content : "about:blank");
        else webView.loadDataWithBaseURL(null, content != null ? content : "", "text/html", "UTF-8", null);

        container.addView(header);
        container.addView(webView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));

        wm.addView(container, params);
        running = true;
        return START_NOT_STICKY;
    }

    private void stopFloating() {
        running = false;
        if (wm != null && container != null) {
            try { wm.removeView(container); } catch (Exception ignored) {}
            container = null;
        }
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
    }

    @Override
    public void onDestroy() {
        stopFloating();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
