package com.transportesyeshua.pasajero;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.webkit.GeolocationPermissions;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

public final class MainActivity extends Activity {
    private static final String HOST = "juan12vasquez.github.io";
    private static final String ROOT = "/Yeshua-ride/";
    private static final String START = "https://" + HOST + ROOT;
    private static final int LOCATION = 42;
    private WebView web;
    private LinearLayout error;
    private ProgressBar progress;
    private String pendingOrigin;
    private GeolocationPermissions.Callback pendingCallback;

    private static boolean trustedOrigin(Uri uri) {
        return "https".equalsIgnoreCase(uri.getScheme())
            && HOST.equalsIgnoreCase(uri.getHost())
            && (uri.getPort() == -1 || uri.getPort() == 443);
    }
    private static boolean passengerPage(Uri uri) {
        if (!trustedOrigin(uri)) return false;
        String path = uri.getPath();
        return ROOT.equals(path) || (ROOT + "index.html").equals(path)
            || (ROOT + "privacidad.html").equals(path);
    }
    private boolean locationGranted() {
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            || checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        final int bg = Color.rgb(16, 24, 39);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(bg);
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            root.setOnApplyWindowInsetsListener((v, insets) -> {
                android.graphics.Insets safe = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                v.setPadding(safe.left, safe.top, safe.right, safe.bottom);
                return insets;
            });
        }
        web = new WebView(this);
        web.setBackgroundColor(bg);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setGeolocationEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setSupportMultipleWindows(false);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                if (!request.isForMainFrame()) return false;
                Uri uri = request.getUrl();
                if (passengerPage(uri)) return false;
                if (request.hasGesture() && "https".equalsIgnoreCase(uri.getScheme()) && !trustedOrigin(uri)) {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, uri)); }
                    catch (ActivityNotFoundException ignored) {}
                }
                return true;
            }
            @Override public void onPageStarted(WebView v, String url, android.graphics.Bitmap favicon) {
                error.setVisibility(View.GONE);
                progress.setVisibility(View.VISIBLE);
            }
            @Override public void onPageFinished(WebView v, String url) {
                progress.setVisibility(View.GONE);
            }
            @Override public void onReceivedError(WebView v, WebResourceRequest request, WebResourceError e) {
                if (request.isForMainFrame()) showError();
            }
            @Override public void onReceivedHttpError(WebView v, WebResourceRequest request, WebResourceResponse e) {
                if (request.isForMainFrame()) showError();
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback cb) {
                if (!trustedOrigin(Uri.parse(origin)) || web.getUrl() == null || !passengerPage(Uri.parse(web.getUrl()))) {
                    cb.invoke(origin, false, false); return;
                }
                if (locationGranted()) { cb.invoke(origin, true, false); return; }
                if (pendingCallback != null) { cb.invoke(origin, false, false); return; }
                pendingOrigin = origin;
                pendingCallback = cb;
                requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, LOCATION);
            }
            @Override public void onGeolocationPermissionsHidePrompt() { finishLocation(false); }
        });
        root.addView(web, new FrameLayout.LayoutParams(-1, -1));
        progress = new ProgressBar(this);
        root.addView(progress, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        error = new LinearLayout(this);
        error.setOrientation(LinearLayout.VERTICAL);
        error.setGravity(Gravity.CENTER);
        int p = Math.round(24 * getResources().getDisplayMetrics().density);
        error.setPadding(p,p,p,p);
        error.setBackgroundColor(bg);
        TextView message = new TextView(this);
        message.setText(R.string.load_error);
        message.setTextColor(Color.WHITE);
        message.setTextSize(18);
        message.setGravity(Gravity.CENTER);
        error.addView(message, new LinearLayout.LayoutParams(-1,-2));
        Button retry = new Button(this);
        retry.setText(R.string.retry);
        retry.setOnClickListener(v -> web.loadUrl(START));
        error.addView(retry);
        error.setVisibility(View.GONE);
        root.addView(error,new FrameLayout.LayoutParams(-1,-1));
        setContentView(root);
        if (state == null || web.restoreState(state) == null) web.loadUrl(START);
    }
    private void showError() {
        progress.setVisibility(View.GONE);
        error.setVisibility(View.VISIBLE);
    }
    private void finishLocation(boolean grant) {
        if (pendingCallback != null) {
            pendingCallback.invoke(pendingOrigin, grant, false);
            pendingCallback = null;
            pendingOrigin = null;
        }
    }
    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grants) {
        super.onRequestPermissionsResult(requestCode, permissions, grants);
        if (requestCode == LOCATION) finishLocation(locationGranted());
    }
    @Override protected void onSaveInstanceState(Bundle state) {
        web.saveState(state);
        super.onSaveInstanceState(state);
    }
    @Override protected void onDestroy() {
        finishLocation(false);
        if (web != null) { web.stopLoading(); web.destroy(); }
        super.onDestroy();
    }
}
