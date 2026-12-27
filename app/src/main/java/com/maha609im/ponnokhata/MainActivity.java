package com.maha609im.ponnokhata;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {

    /** The live website. Change this one line if the address changes. */
    private static final String SITE = "https://ponno-khata.maha609im.workers.dev/";
    private static final int PICK_FILE = 1;

    private WebView web;
    /** Waits for the photo that the user picks on an upload field. */
    private ValueCallback<Uri[]> fileCallback;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        web = new WebView(this);
        web.setBackgroundColor(Color.WHITE);
        setContentView(web);

        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        applyCacheMode();

        web.setWebChromeClient(new UploadChromeClient());
        web.setWebViewClient(new SiteClient());

        if (saved == null) web.loadUrl(SITE);
        else web.restoreState(saved);
    }

    /** A WebView ignores file inputs unless the app opens the picker itself. */
    private class UploadChromeClient extends WebChromeClient {
        @Override
        public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
            if (fileCallback != null) fileCallback.onReceiveValue(null);
            fileCallback = callback;
            try {
                startActivityForResult(params.createIntent(), PICK_FILE);
            } catch (Exception e) {
                fileCallback = null;
                return false;
            }
            return true;
        }
    }

    private class SiteClient extends WebViewClient {
        /** Our site stays inside the app. Other links open outside. */
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            Uri url = request.getUrl();
            if (Uri.parse(SITE).getHost().equals(url.getHost())) return false;
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, url));
            } catch (Exception ignored) {
                // No app can open this link.
            }
            return true;
        }

        /** Shows a retry screen when the page itself cannot load. */
        @Override
        public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
            if (!request.isForMainFrame()) return;
            String html = "<meta name='viewport' content='width=device-width'>"
                    + "<div style='text-align:center;margin-top:40vh;font-family:sans-serif'>"
                    + "<p>ইন্টারনেট সংযোগ নেই</p>"
                    + "<a href='" + SITE + "' style='color:#f97316'>আবার চেষ্টা করুন</a></div>";
            view.loadDataWithBaseURL(SITE, html, "text/html", "UTF-8", null);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_FILE || fileCallback == null) return;
        fileCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(resultCode, data));
        fileCallback = null;
    }

    /** Online: load normally. Offline: use the saved copy. */
    @SuppressWarnings("deprecation")
    private void applyCacheMode() {
        ConnectivityManager manager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo network = manager.getActiveNetworkInfo();
        boolean online = network != null && network.isConnected();
        web.getSettings().setCacheMode(online ? WebSettings.LOAD_DEFAULT : WebSettings.LOAD_CACHE_ELSE_NETWORK);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onPause() {
        super.onPause();
        web.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyCacheMode();
        web.onResume();
    }
}
