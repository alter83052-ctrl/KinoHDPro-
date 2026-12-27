package com.kinhdpro.plus;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String HOME = "https://hdrezka.co/";
    private static final int BG = Color.rgb(8, 11, 19);
    private static final int SURFACE = Color.rgb(20, 26, 39);
    private static final int ACCENT = Color.rgb(235, 35, 75);
    private FrameLayout root;
    private LinearLayout header, controls;
    private WebView web;
    private ProgressBar progress;
    private View fullscreenView;
    private WebChromeClient.CustomViewCallback fullscreenCallback;
    private int savedSystemUi;
    private float zoom = 1.0f;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        buildScreen();
        setupWebView();
        String url = state == null ? getPreferences(MODE_PRIVATE).getString("last_url", HOME) : state.getString("url", HOME);
        if (url == null || !url.startsWith("https://")) url = HOME;
        web.loadUrl(url);
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private Button action(String value, int size) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextSize(size);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setMinWidth(dp(42));
        b.setPadding(dp(3), 0, dp(3), 0);
        b.setBackground(shape(SURFACE, 12));
        return b;
    }

    private void buildScreen() {
        root = new FrameLayout(this);
        root.setBackgroundColor(BG);
        setContentView(root);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        root.addView(page, new FrameLayout.LayoutParams(-1, -1));

        header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(14), dp(7), dp(10), dp(7));
        header.setBackgroundColor(BG);

        LinearLayout branding = new LinearLayout(this);
        branding.setOrientation(LinearLayout.VERTICAL);
        TextView logo = label("KINO HD", 19, Color.WHITE, true);
        TextView sub = label("ONLINE CINEMA", 9, 0xFF9BA7BC, true);
        branding.addView(logo);
        branding.addView(sub);
        header.addView(branding, new LinearLayout.LayoutParams(0, -2, 1));

        TextView live = label("●  ONLINE", 10, 0xFF65D6A0, true);
        live.setPadding(dp(9), dp(6), dp(9), dp(6));
        live.setBackground(shape(SURFACE, 20));
        header.addView(live);
        page.addView(header, new LinearLayout.LayoutParams(-1, dp(58)));

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgressTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        progress.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(SURFACE));
        page.addView(progress, new LinearLayout.LayoutParams(-1, dp(2)));

        web = new WebView(this);
        web.setBackgroundColor(Color.BLACK);
        page.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));

        controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        controls.setPadding(dp(8), dp(7), dp(8), dp(7));
        controls.setBackgroundColor(BG);

        Button back = action("‹", 29);
        back.setOnClickListener(v -> {
            if (web.canGoBack()) web.goBack();
            else web.loadUrl(HOME);
        });
        controls.addView(back, new LinearLayout.LayoutParams(0, dp(46), 1));

        Button home = action("⌂", 23);
        home.setOnClickListener(v -> web.loadUrl(HOME));
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(0, dp(46), 1);
        hp.leftMargin = dp(6);
        controls.addView(home, hp);

        Button smaller = action("A−", 16);
        smaller.setOnClickListener(v -> changeZoom(-0.1f));
        LinearLayout.LayoutParams smp = new LinearLayout.LayoutParams(0, dp(46), 1);
        smp.leftMargin = dp(6);
        controls.addView(smaller, smp);

        Button bigger = action("A+", 16);
        bigger.setOnClickListener(v -> changeZoom(0.1f));
        LinearLayout.LayoutParams bgp = new LinearLayout.LayoutParams(0, dp(46), 1);
        bgp.leftMargin = dp(6);
        controls.addView(bigger, bgp);

        Button refresh = action("↻", 23);
        refresh.setOnClickListener(v -> web.reload());
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(0, dp(46), 1);
        rp.leftMargin = dp(6);
        controls.addView(refresh, rp);

        page.addView(controls, new LinearLayout.LayoutParams(-1, dp(60)));
    }

    private void setupWebView() {
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setSupportZoom(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setTextZoom(110);
        s.setDefaultTextEncodingName("UTF-8");
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        s.setSupportMultipleWindows(false);
        s.setUserAgentString("Mozilla/5.0 (Linux; Android 14; Pixel 5) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36");

        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        cookies.setAcceptThirdPartyCookies(web, true);

        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String scheme = uri.getScheme();
                if ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, uri)); }
                catch (Exception e) { Toast.makeText(MainActivity.this, "Не удалось открыть ссылку", Toast.LENGTH_SHORT).show(); }
                return true;
            }

            @Override public void onPageFinished(WebView view, String url) {
                getPreferences(MODE_PRIVATE).edit().putString("last_url", url).apply();
                CookieManager.getInstance().flush();
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView view, int value) {
                progress.setProgress(value);
                progress.setVisibility(value >= 100 ? View.GONE : View.VISIBLE);
            }

            @Override public void onShowCustomView(View view, CustomViewCallback callback) {
                if (fullscreenView != null) { callback.onCustomViewHidden(); return; }
                fullscreenView = view;
                fullscreenCallback = callback;
                savedSystemUi = getWindow().getDecorView().getSystemUiVisibility();
                header.setVisibility(View.GONE);
                controls.setVisibility(View.GONE);
                progress.setVisibility(View.GONE);
                root.addView(view, new FrameLayout.LayoutParams(-1, -1));
                getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                );
            }

            @Override public void onHideCustomView() { hideFullscreen(); }
        });
    }

    private void changeZoom(float delta) {
        zoom = Math.max(0.75f, Math.min(1.5f, zoom + delta));
        web.evaluateJavascript("(function(){document.documentElement.style.zoom='" + zoom + "';})()", null);
    }

    private void hideFullscreen() {
        if (fullscreenView == null) return;
        root.removeView(fullscreenView);
        fullscreenView = null;
        if (fullscreenCallback != null) {
            fullscreenCallback.onCustomViewHidden();
            fullscreenCallback = null;
        }
        header.setVisibility(View.VISIBLE);
        controls.setVisibility(View.VISIBLE);
        getWindow().getDecorView().setSystemUiVisibility(savedSystemUi);
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (web != null && web.getUrl() != null) out.putString("url", web.getUrl());
    }

    @Override public void onBackPressed() {
        if (fullscreenView != null) { hideFullscreen(); return; }
        if (web != null && web.canGoBack()) { web.goBack(); return; }
        super.onBackPressed();
    }

    @Override protected void onDestroy() {
        if (web != null) {
            web.stopLoading();
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
