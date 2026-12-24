package de.devilapi.html2apk.template;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import org.json.JSONArray;

import java.util.List;

public class AutoAccessibilityService extends AccessibilityService {
    public static volatile AutoAccessibilityService instance;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {}

    @Override
    public void onInterrupt() {}

    @Override
    public void onDestroy() {
        instance = null;
        super.onDestroy();
    }

    public boolean clickAt(float x, float y) {
        Path p = new Path();
        p.moveTo(x, y);
        GestureDescription gd = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(p, 0, 50))
                .build();
        return dispatchGesture(gd, null, null);
    }

    public boolean swipe(float x1, float y1, float x2, float y2, long durationMs) {
        Path p = new Path();
        p.moveTo(x1, y1);
        p.lineTo(x2, y2);
        GestureDescription gd = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(p, 0, Math.max(50, durationMs)))
                .build();
        return dispatchGesture(gd, null, null);
    }

    public boolean clickByText(String text) {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null || text == null) return false;
        List<AccessibilityNodeInfo> nodes = root.findAccessibilityNodeInfosByText(text);
        if (nodes == null || nodes.isEmpty()) return false;
        for (AccessibilityNodeInfo node : nodes) {
            AccessibilityNodeInfo cur = node;
            while (cur != null) {
                if (cur.isClickable()) {
                    return cur.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                }
                cur = cur.getParent();
            }
        }
        return false;
    }

    public String dumpScreenTexts() {
        JSONArray arr = new JSONArray();
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root != null) collectText(root, arr);
        return arr.toString();
    }

    private void collectText(AccessibilityNodeInfo node, JSONArray arr) {
        if (node == null) return;
        if (node.getText() != null && node.getText().length() > 0) {
            arr.put(node.getText().toString());
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            collectText(node.getChild(i), arr);
        }
    }
}
