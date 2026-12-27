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
import android.view.ViewGroup;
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
    private static final String HOME = "https://hdrezka.ag/";
    private static final int BG = Color.rgb(10, 12, 18);
    private static final int BAR = Color.rgb(20, 24, 34);
    private static final int ACCENT = Color.rgb(229, 9, 69);

    private FrameLayout root;
    private LinearLayout toolbar;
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
        String url = state == null ? HOME : state.getString("url", HOME);
        web.loadUrl(url);
    }

    private GradientDrawable rounded(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(10));
        return d;
    }

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private Button control(String label, int size) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(size);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setMinWidth(dp(42));
        b.setPadding(dp(4), 0, dp(4), 0);
        b.setBackground(rounded(BAR));
        return b;
    }

    private void buildScreen() {
        root = new FrameLayout(this);
        root.setBackgroundColor(BG);
        setContentView(root);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        root.addView(page, new FrameLayout.LayoutParams(-1, -1));

        toolbar = new LinearLayout(this);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setPadding(dp(7), dp(5), dp(7), dp(5));
        toolbar.setBackgroundColor(BG);

        TextView logo = new TextView(this);
        logo.setText("KINO HD");
        logo.setTextSize(17);
        logo.setTextColor(Color.WHITE);
        logo.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        logo.setPadding(dp(5), 0, dp(8), 0);
        toolbar.addView(logo, new LinearLayout.LayoutParams(0, dp(44), 1));

        Button back = control("‹", 29);
        back.setOnClickListener(v -> { if (web != null && web.canGoBack()) web.goBack(); else web.loadUrl(HOME); });
        toolbar.addView(back, new LinearLayout.LayoutParams(dp(43), dp(42)));

        Button zoomOut = control("−", 22);
        zoomOut.setOnClickListener(v -> changeZoom(-0.1f));
        LinearLayout.LayoutParams zp = new LinearLayout.LayoutParams(dp(43), dp(42));
        zp.leftMargin = dp(4);
        toolbar.addView(zoomOut, zp);

        Button zoomIn = control("+", 22);
        zoomIn.setOnClickListener(v -> changeZoom(0.1f));
        LinearLayout.LayoutParams zip = new LinearLayout.LayoutParams(dp(43), dp(42));
        zip.leftMargin = dp(4);
        toolbar.addView(zoomIn, zip);

        Button refresh = control("↻", 23);
        refresh.setOnClickListener(v -> { if (web != null) web.reload(); });
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(dp(43), dp(42));
        rp.leftMargin = dp(4);
        toolbar.addView(refresh, rp);

        page.addView(toolbar, new LinearLayout.LayoutParams(-1, dp(52)));

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgressTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        progress.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(BAR));
        page.addView(progress, new LinearLayout.LayoutParams(-1, dp(2)));

        web = new WebView(this);
        web.setBackgroundColor(Color.BLACK);
        page.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));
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
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView view, int value) {
                progress.setProgress(value);
                progress.setVisibility(value >= 100 ? View.GONE : View.VISIBLE);
            }

            @Override public void onShowCustomView(View view, CustomViewCallback callback) {
                if (fullscreenView != null) {
                    callback.onCustomViewHidden();
                    return;
                }
                fullscreenView = view;
                fullscreenCallback = callback;
                savedSystemUi = getWindow().getDecorView().getSystemUiVisibility();
                toolbar.setVisibility(View.GONE);
                progress.setVisibility(View.GONE);
                view.setBackgroundColor(Color.BLACK);
                root.addView(view, new FrameLayout.LayoutParams(-1, -1));
                getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN |
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                );
            }

            @Override public void onHideCustomView() {
                hideFullscreen();
            }
        });
    }

    private void hideFullscreen() {
        if (fullscreenView == null) return;
        root.removeView(fullscreenView);
        fullscreenView = null;
        if (fullscreenCallback != null) {
            fullscreenCallback.onCustomViewHidden();
            fullscreenCallback = null;
        }
        toolbar.setVisibility(View.VISIBLE);
        getWindow().getDecorView().setSystemUiVisibility(savedSystemUi);
    }

    private void changeZoom(float delta) {
        zoom = Math.max(0.7f, Math.min(1.6f, zoom + delta));
        web.evaluateJavascript("(function(){document.documentElement.style.zoom='" + zoom + "';})()", null);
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
