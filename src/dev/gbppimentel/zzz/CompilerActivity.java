package dev.gbppimentel.zzz;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.*;
import android.widget.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONObject;

/** Optional web tool in its own process and WebView data directory. No native JS bridge. */
public final class CompilerActivity extends Activity {
    private static final String HOME = "https://compiler.moe/";
    private static String browserAccount;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private WebView site;
    private TextView label;
    private ValueCallback<Uri[]> picker;
    private AlertDialog confirmation;
    private String account;

    private static boolean allowed(Uri uri) {
        return uri != null && "https".equals(uri.getScheme()) && "compiler.moe".equals(uri.getAuthority());
    }
    private boolean onImport() {
        if (site == null || site.getUrl() == null) return false;
        Uri url = Uri.parse(site.getUrl());
        return allowed(url) && "import".equals(url.getFragment());
    }
    private void finishPicker(Uri file) {
        ValueCallback<Uri[]> request = picker;
        picker = null;
        if (confirmation != null) { confirmation.dismiss(); confirmation = null; }
        if (request != null) request.onReceiveValue(file == null ? null : new Uri[]{file});
    }
    private void choose() {
        ValueCallback<Uri[]> request = picker;
        io.execute(() -> {
            try {
                JSONObject snapshot = DiscInventory.read(getFilesDir(), account);
                JSONObject bag = DiscFormat.compiler(snapshot.getJSONArray("discs"));
                int count = bag.getJSONArray("discs").length();
                int omitted = snapshot.getInt("scanned") - count;
                byte[] json = bag.toString().getBytes(StandardCharsets.UTF_8);
                String note = snapshot.optBoolean("complete") ? "" : "Partial scan. ";
                String skips = omitted > 0 ? omitted + " unsupported discs skipped. " : "";
                runOnUiThread(() -> {
                    if (picker != request) return;
                    if (isDestroyed() || isFinishing() || !onImport()) { finishPicker(null); return; }
                    confirmation = new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                        .setTitle("Use " + count + " Discs In Compiler?")
                        .setMessage(note + skips + "Compiler.moe will read the disc file and replace its selected bag. Your companion scan stays intact. No UID or login is included.")
                        .setNegativeButton("Cancel", (d,i) -> { if (picker == request) finishPicker(null); })
                        .setOnCancelListener(d -> { if (picker == request) finishPicker(null); })
                        .setPositiveButton("Use Scan", (d,i) -> {
                            if (picker != request) return;
                            if (onImport() && !isFinishing()) {
                                finishPicker(CompilerFile.stage(json));
                            } else finishPicker(null);
                        }).show();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (picker != request) return;
                    finishPicker(null);
                    if (!isDestroyed()) Toast.makeText(this,"No Compatible Discs In Your Saved Scan",Toast.LENGTH_LONG).show();
                });
            }
        });
    }
    private void action(LinearLayout row, String name, Runnable run) {
        Button button = new Button(this);
        button.setAllCaps(false);
        button.setText(name);
        button.setTextColor(Color.rgb(224,255,40));
        button.setBackgroundColor(Color.rgb(32,32,32));
        button.setTextSize(12);
        button.setMinWidth(0);button.setMinimumWidth(0);
        button.setPadding(dp(12),0,dp(12),0);
        button.setOnClickListener(v -> run.run());
        row.addView(button,-2,-1);
    }
    private int dp(int n) { return Math.round(n*getResources().getDisplayMetrics().density); }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        account = getIntent().getStringExtra("account");
        if (account == null || !account.matches("[1-9][0-9]{7,11}")) { finish(); return; }
        if (browserAccount == null) {
            WebView.setDataDirectorySuffix("compiler-"+account);
            browserAccount = account;
        } else if (!browserAccount.equals(account)) {
            Toast.makeText(this,"Restart the companion before switching Compiler accounts.",Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN |
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        LinearLayout root = new LinearLayout(this), bar = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        bar.setBackgroundColor(Color.rgb(32,32,32));
        action(bar,"‹ Companion",this::finish);
        label = new TextView(this);
        label.setText("Compiler.moe");
        label.setGravity(android.view.Gravity.CENTER);
        label.setTextSize(12);
        label.setTextColor(Color.WHITE);
        bar.addView(label,new LinearLayout.LayoutParams(0,-1,1));
        action(bar,"Import",()->site.loadUrl(HOME+"#import"));
        action(bar,"Teams",()->site.loadUrl(HOME+"#optimizer"));
        action(bar,"Reload",()->site.reload());
        root.addView(bar,-1,dp(34));
        site = new WebView(this);
        site.setBackgroundColor(Color.rgb(20,20,20));
        root.addView(site,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
        WebSettings settings = site.getSettings();
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setTextZoom(100);
        CookieManager.getInstance().setAcceptThirdPartyCookies(site,false);
        site.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView w, WebResourceRequest r) {
                return !allowed(r.getUrl());
            }
            @Override public void onReceivedError(WebView w, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) label.setText("Check Internet · Reload");
            }
            @Override public void onPageStarted(WebView w,String url,android.graphics.Bitmap icon) {
                finishPicker(null);
                label.setText("Compiler.moe");
            }
        });
        site.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView w,ValueCallback<Uri[]> callback, FileChooserParams p) {
                if (picker != null || !onImport() || p.getMode()!=FileChooserParams.MODE_OPEN ||
                        !String.join(",",p.getAcceptTypes()).toLowerCase(java.util.Locale.ROOT).contains("json")) {
                    callback.onReceiveValue(null);
                    return true;
                }
                picker = callback;
                choose();
                return true;
            }
        });
        site.loadUrl(HOME+(getIntent().getBooleanExtra("import",false)?"#import":"#optimizer"));
    }
    @Override public void onBackPressed() { finish(); }
    @Override protected void onDestroy() {
        finishPicker(null);
        CompilerFile.clear();
        io.shutdownNow();
        if (site != null) {
            site.stopLoading();
            ((android.view.ViewGroup)site.getParent()).removeView(site);
            site.destroy();
            site = null;
        }
        super.onDestroy();
    }
}
