package com.gtafan.shieldradio;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceError;
import android.webkit.WebSettings;
import android.net.Uri;
import android.media.AudioManager;
import android.widget.Toast;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private static final String SITE = "https://gtamusic.fun/";
    private WebView web;
    private String script;
    private boolean ready = false;
    private boolean errorShown = false;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        immersive();
        try (InputStream in = getAssets().open("remote.js"); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] b = new byte[4096]; int n;
            while ((n = in.read(b)) != -1) out.write(b, 0, n);
            script = new String(out.toByteArray(), StandardCharsets.UTF_8);
        } catch (Exception e) { throw new IllegalStateException("Missing remote script", e); }
        web = new WebView(this);
        web.setBackgroundColor(0xff000000);
        setContentView(web);
        web.setFocusable(true); web.setFocusableInTouchMode(true); web.requestFocus();
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(false); s.setAllowContentAccess(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setSupportMultipleWindows(false);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setTextZoom(100);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                return req.isForMainFrame() && !allowed(req.getUrl());
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) { return !allowed(Uri.parse(url)); }
            @Override public void onPageStarted(WebView view, String url, android.graphics.Bitmap icon) { ready = false; errorShown = false; }
            @Override public void onPageFinished(WebView view, String url) {
                if (!allowed(Uri.parse(url)) || errorShown) return;
                view.evaluateJavascript(script, ignored -> { ready = true; });
            }
            @Override public void onReceivedError(WebView view, WebResourceRequest req, WebResourceError error) {
                if (req.isForMainFrame() && !errorShown && !isFinishing()) {
                    ready = false; errorShown = true;
                    new AlertDialog.Builder(MainActivity.this).setTitle("Could not load GTA Radio")
                        .setMessage(error.getDescription()).setPositiveButton("Retry", (d,w) -> web.loadUrl(SITE))
                        .setNegativeButton("Exit", (d,w) -> finish()).show();
                }
            }
        });
        web.loadUrl(SITE);
    }
    private boolean allowed(Uri uri) { return "https".equalsIgnoreCase(uri.getScheme()) && "gtamusic.fun".equalsIgnoreCase(uri.getHost()) && (uri.getPort() == -1 || uri.getPort() == 443); }
    private void immersive() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }
    @Override public void onWindowFocusChanged(boolean hasFocus) { super.onWindowFocusChanged(hasFocus); if (hasFocus) immersive(); }
    private String action(int code) {
        switch (code) {
            case KeyEvent.KEYCODE_DPAD_UP: return "up";
            case KeyEvent.KEYCODE_DPAD_DOWN: return "down";
            case KeyEvent.KEYCODE_DPAD_LEFT: return "left";
            case KeyEvent.KEYCODE_DPAD_RIGHT: return "right";
            case KeyEvent.KEYCODE_DPAD_CENTER: case KeyEvent.KEYCODE_ENTER: case KeyEvent.KEYCODE_BUTTON_A: return "select";
            case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE: case KeyEvent.KEYCODE_MEDIA_PLAY: case KeyEvent.KEYCODE_MEDIA_PAUSE: return "mute";
            case KeyEvent.KEYCODE_MENU: return "guide";
            case KeyEvent.KEYCODE_BACK: case KeyEvent.KEYCODE_ESCAPE: case KeyEvent.KEYCODE_BUTTON_B: return "back";
            default: return null;
        }
    }
    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        String a = action(e.getKeyCode());
        if (a == null) return super.dispatchKeyEvent(e);
        if (errorShown) return super.dispatchKeyEvent(e);
        if (e.getAction() == KeyEvent.ACTION_DOWN && (e.getRepeatCount() == 0 || a.equals("left") || a.equals("right") || a.equals("up") || a.equals("down"))) run(a);
        return true;
    }
    private void run(String a) {
        if (!ready || web == null) { if (a.equals("back")) finish(); return; }
        // Commands are fixed strings; no untrusted JavaScript or native bridge is exposed.
        web.evaluateJavascript("typeof window.shieldRadioRemote === 'function' && window.shieldRadioRemote('" + a + "')", result -> {
            if (a.equals("back") && !"true".equals(result) && !isFinishing()) finish();
            else if (!"true".equals(result) && a.equals("select")) Toast.makeText(this, "Radio is loading or the site controls changed", Toast.LENGTH_SHORT).show();
        });
    }
    @Override public void onBackPressed() { run("back"); }
    @Override protected void onResume() { super.onResume(); if (web != null) { web.onResume(); web.requestFocus(); } immersive(); }
    @Override protected void onPause() { if (web != null) web.onPause(); super.onPause(); }
    @Override protected void onDestroy() { if (web != null) { web.stopLoading(); ((android.view.ViewGroup)web.getParent()).removeView(web); web.destroy(); web = null; } super.onDestroy(); }
}
