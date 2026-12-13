package com.samay.sarni;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Thin WebView shell around the bundled single-file time table app
 * (src/<flavor>/assets/index.html). All data stays on the phone in the
 * WebView's localStorage; nothing is sent anywhere.
 *
 * Bridge methods used by the page (window.AndroidBridge):
 *   saveFile(name, text)            -> "Save as" picker (text files: json, csv, html)
 *   saveFileB64(name, base64, mime) -> "Save as" picker (binary files: docx, xlsx, zip)
 *   printHtml(html, job, landscape) -> Android print dialog (printers or "Save as PDF")
 *   shareText(text)                 -> share sheet (WhatsApp etc.)
 */
public class MainActivity extends Activity {

    private static final String HOME = "file:///android_asset/index.html";
    private static final String ASSET_PREFIX = "file:///android_asset/";
    private static final int REQ_PICK = 1001;
    private static final int REQ_SAVE = 1002;

    private WebView web;
    private WebView printWeb;
    private ValueCallback<Uri[]> pickCallback;
    private byte[] pendingBytes;

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);          // localStorage = the app's saved data
        s.setAllowFileAccess(true);            // needed to read file:///android_asset
        s.setAllowFileAccessFromFileURLs(false);
        s.setAllowUniversalAccessFromFileURLs(false);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setTextZoom(100);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        WebView.setWebContentsDebuggingEnabled(false);

        web.addJavascriptInterface(new Bridge(), "AndroidBridge");

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri u = request.getUrl();
                String url = u.toString();
                if (url.startsWith(ASSET_PREFIX)) return false;      // our own page / hash routes
                String scheme = u.getScheme() == null ? "" : u.getScheme().toLowerCase(Locale.ROOT);
                if (scheme.equals("http") || scheme.equals("https") || scheme.equals("mailto") || scheme.equals("tel")) {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (ActivityNotFoundException ignored) { }
                }
                return true;                                          // never navigate the app away
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (pickCallback != null) pickCallback.onReceiveValue(null);
                pickCallback = callback;
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");                                    // .json is often not typed correctly
                try {
                    startActivityForResult(i, REQ_PICK);
                } catch (ActivityNotFoundException e) {
                    pickCallback = null;
                    callback.onReceiveValue(null);
                    toast(R.string.no_file_app);
                }
                return true;
            }
        });

        if (state == null || web.restoreState(state) == null) web.loadUrl(HOME);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (req == REQ_PICK) {
            if (pickCallback != null) {
                pickCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, data));
                pickCallback = null;
            }
            return;
        }
        if (req == REQ_SAVE) {
            byte[] bytes = pendingBytes;
            pendingBytes = null;
            if (res == RESULT_OK && data != null && data.getData() != null && bytes != null) {
                try (OutputStream os = getContentResolver().openOutputStream(data.getData(), "wt")) {
                    os.write(bytes);
                    os.flush();
                    toast(R.string.saved_ok);
                } catch (Exception e) {
                    toast(R.string.saved_fail);
                }
            }
            return;
        }
        super.onActivityResult(req, res, data);
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (web != null) web.saveState(out);
    }

    @Override protected void onPause()  { if (web != null) web.onPause();  super.onPause();  }
    @Override protected void onResume() { super.onResume(); if (web != null) web.onResume(); }

    @Override
    protected void onDestroy() {
        if (printWeb != null) { printWeb.destroy(); printWeb = null; }
        if (web != null) { web.destroy(); web = null; }
        super.onDestroy();
    }

    private void toast(int resId) { Toast.makeText(this, resId, Toast.LENGTH_SHORT).show(); }

    private static String mime(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        if (n.endsWith(".json")) return "application/json";
        if (n.endsWith(".csv")) return "text/csv";
        if (n.endsWith(".html") || n.endsWith(".htm")) return "text/html";
        if (n.endsWith(".docx")) return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        if (n.endsWith(".xlsx")) return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        if (n.endsWith(".zip")) return "application/zip";
        if (n.endsWith(".pdf")) return "application/pdf";
        return "text/plain";
    }

    private void startSave(final String name, final byte[] bytes, final String type) {
        runOnUiThread(new Runnable() {
            @Override public void run() {
                pendingBytes = bytes;
                Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType(type == null || type.length() == 0 ? mime(name) : type);
                i.putExtra(Intent.EXTRA_TITLE, name);
                try {
                    startActivityForResult(i, REQ_SAVE);
                } catch (ActivityNotFoundException e) {
                    pendingBytes = null;
                    toast(R.string.saved_fail);
                }
            }
        });
    }

    /** Methods callable from the page as window.AndroidBridge.* */
    public class Bridge {
        @JavascriptInterface
        public boolean saveFile(String name, String text) {
            if (name == null || text == null) return false;
            startSave(name, text.getBytes(StandardCharsets.UTF_8), mime(name));
            return true;
        }

        @JavascriptInterface
        public boolean saveFileB64(String name, String b64, String type) {
            if (name == null || b64 == null) return false;
            try {
                startSave(name, Base64.decode(b64, Base64.DEFAULT), type);
                return true;
            } catch (IllegalArgumentException e) {
                return false;
            }
        }

        @JavascriptInterface
        public void shareText(final String text) {
            if (text == null) return;
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    Intent i = new Intent(Intent.ACTION_SEND);
                    i.setType("text/plain");
                    i.putExtra(Intent.EXTRA_TEXT, text);
                    try { startActivity(Intent.createChooser(i, null)); } catch (ActivityNotFoundException ignored) { }
                }
            });
        }

        @JavascriptInterface
        public void printHtml(final String html, final String job, final boolean landscape) {
            if (html == null) return;
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    if (printWeb != null) { printWeb.destroy(); printWeb = null; }
                    final WebView pw = new WebView(MainActivity.this);
                    printWeb = pw;                                    // keep a reference until printing is done
                    final String name = (job == null || job.length() == 0) ? "timetable" : job;
                    pw.setWebViewClient(new WebViewClient() {
                        private boolean started;
                        @Override public void onPageFinished(WebView v, String url) {
                            if (started) return;
                            started = true;
                            PrintManager pm = (PrintManager) getSystemService(Context.PRINT_SERVICE);
                            PrintDocumentAdapter adapter = v.createPrintDocumentAdapter(name);
                            PrintAttributes attrs = new PrintAttributes.Builder()
                                    .setMediaSize(landscape ? PrintAttributes.MediaSize.ISO_A4.asLandscape() : PrintAttributes.MediaSize.ISO_A4)
                                    .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                                    .build();
                            if (pm != null) pm.print(name, adapter, attrs);
                        }
                    });
                    pw.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
                }
            });
        }
    }
}
