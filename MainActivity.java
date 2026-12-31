package com.alkazmi.mps;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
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
    private static final String HOST = "sultankazmi51214-hue.github.io";
    private static final String HOME = "https://" + HOST + "/";
    private static final int PICK_FILE = 1;

    private WebView web;
    private ProgressBar progress;
    private View offline;
    private ValueCallback<Uri[]> fileCallback;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setBackgroundColor(getColor(R.color.green));
        root.setOnApplyWindowInsetsListener((v, in) -> {
            v.setPadding(in.getSystemWindowInsetLeft(), in.getSystemWindowInsetTop(),
                    in.getSystemWindowInsetRight(), in.getSystemWindowInsetBottom());
            return in.consumeSystemWindowInsets();
        });

        TextView title = label("Al-Kazmi MPS", 20);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(52)));
        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        root.addView(progress, new LinearLayout.LayoutParams(-1, dp(3)));

        FrameLayout content = new FrameLayout(this);
        web = new WebView(this);
        content.addView(web, new FrameLayout.LayoutParams(-1, -1));
        offline = offlineView();
        content.addView(offline, new FrameLayout.LayoutParams(-1, -1));
        root.addView(content, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout nav = new LinearLayout(this);
        addTab(nav, "ہوم", () -> open(""));
        addTab(nav, "تاریخ", () -> open("#history"));
        addTab(nav, "تصاویر", () -> open("#gallery"));
        addTab(nav, "شجرہ", () -> open("#tree"));
        addTab(nav, "مزید", this::showMore);
        root.addView(nav, new LinearLayout.LayoutParams(-1, dp(56)));
        setContentView(root);

        setupWeb();
        if (b == null || web.restoreState(b) == null) web.loadUrl(HOME);
    }

    private void setupWeb() {
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);   // Supabase login session
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                String path = u.getPath() == null ? "" : u.getPath().toLowerCase();
                if (HOST.equals(u.getHost()) && "https".equals(u.getScheme()) && !path.endsWith(".pdf")) return false;
                external(u);
                return true;
            }
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) offline.setVisibility(View.VISIBLE);
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView v, int p) {
                progress.setProgress(p);
                progress.setVisibility(p < 100 ? View.VISIBLE : View.INVISIBLE);
            }
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = cb;
                try {
                    startActivityForResult(params.createIntent(), PICK_FILE);
                } catch (ActivityNotFoundException e) {
                    fileCallback = null;
                    return false;
                }
                return true;
            }
        });
        web.setDownloadListener((url, agent, disposition, mime, length) -> external(Uri.parse(url)));
    }

    private void external(Uri u) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, u));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "اسے کھولنے کے لیے کوئی ایپ نہیں ملی", Toast.LENGTH_SHORT).show();
        }
    }

    private void open(String anchor) {
        offline.setVisibility(View.GONE);
        web.animate().cancel();
        web.setAlpha(0.3f);
        web.loadUrl(HOME + anchor);
        web.animate().alpha(1f).setDuration(300);
    }

    private void showMore() {
        String[] items = {"تعارف", "ایڈمن لاگ ان", "رابطہ", "ویب سائٹ براؤزر میں کھولیں", "دوبارہ لوڈ کریں"};
        new AlertDialog.Builder(this).setTitle("Al-Kazmi MPS").setItems(items, (d, i) -> {
            if (i == 0) open("#intro");
            else if (i == 1) open("#admin");
            else if (i == 2) contact();
            else if (i == 3) external(Uri.parse(HOME));
            else { offline.setVisibility(View.GONE); web.reload(); }
        }).show();
    }

    private void contact() {
        new AlertDialog.Builder(this).setTitle("رابطہ")
                .setMessage("بانی و ڈویلپر: سید سلطان اکبر شاہ کاظمی\n\n" + HOME)
                .setPositiveButton("ٹھیک ہے", null).show();
    }

    private View offlineView() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setBackgroundColor(getColor(R.color.green));
        box.addView(label("انٹرنیٹ کنکشن چیک کریں", 18));
        Button retry = new Button(this);
        retry.setText("دوبارہ کوشش کریں");
        retry.setOnClickListener(v -> { offline.setVisibility(View.GONE); web.reload(); });
        box.addView(retry, new LinearLayout.LayoutParams(-2, -2));
        box.setVisibility(View.GONE);
        return box;
    }

    private void addTab(LinearLayout nav, String name, Runnable action) {
        TextView t = label(name, 15);
        t.setOnClickListener(v -> action.run());
        nav.addView(t, new LinearLayout.LayoutParams(0, -1, 1));
    }

    private TextView label(String s, int size) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(getColor(R.color.gold));
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        if (req == PICK_FILE && fileCallback != null) {
            fileCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, data));
            fileCallback = null;
        }
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @SuppressWarnings("deprecation")
    @Override public void onBackPressed() {
        if (web.canGoBack()) { offline.setVisibility(View.GONE); web.goBack(); }
        else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }
}
