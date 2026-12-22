package com.yogi.tracker;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;

/** Shows the bundled page. Only Sheets.java uses the network. */
public class MainActivity extends Activity {
    private WebView web;
    private TextToSpeech tts;
    private String pending;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        web.setBackgroundColor(0xFF000000);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setMediaPlaybackRequiresUserGesture(false);
        web.setWebChromeClient(new WebChromeClient());
        web.addJavascriptInterface(new Bridge(), "Android");
        web.loadUrl("file:///android_asset/index.html#" + tab(getIntent()));
        setContentView(web);
        tts = new TextToSpeech(this, new TextToSpeech.OnInitListener() {
            @Override public void onInit(int status) { if (status == TextToSpeech.SUCCESS) tts.setLanguage(Locale.UK); }
        });
    }

    private static String tab(Intent i) { String t = i.getStringExtra("tab"); return "trends".equals(t) || "weigh".equals(t) ? t : "today"; }
    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); web.evaluateJavascript("window.go&&go('" + tab(i) + "')", null); }
    @Override protected void onResume() { super.onResume(); web.evaluateJavascript("window.reload&&reload()", null); }
    @Override protected void onPause() { super.onPause(); TrackerWidget.refresh(this); }
    @Override protected void onDestroy() { tts.shutdown(); web.destroy(); super.onDestroy(); }

    class Bridge {
        @JavascriptInterface public String load() { return TrackerWidget.prefs(MainActivity.this).getString("state", null); }
        @JavascriptInterface public void save(String s) {
            TrackerWidget.prefs(MainActivity.this).edit().putString("state", s).commit();
            TrackerWidget.refresh(MainActivity.this);
        }
        @JavascriptInterface public String sheetUrl() { return Sheets.url(MainActivity.this); }
        @JavascriptInterface public boolean setSheetUrl(String u) {
            String v = u.trim();
            if (!v.isEmpty() && !v.startsWith(Sheets.PREFIX)) return false;
            TrackerWidget.prefs(MainActivity.this).edit().putString("url", v).remove("sent").commit();
            return true;
        }
        @JavascriptInterface public void saveDay() {
            new Thread() {
                @Override public void run() {
                    final String msg = Sheets.send(MainActivity.this);
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            android.widget.Toast.makeText(MainActivity.this, msg, android.widget.Toast.LENGTH_LONG).show();
                            TrackerWidget.refresh(MainActivity.this);
                        }
                    });
                }
            }.start();
        }
        @JavascriptInterface public void buzz(String json) {
            try {
                org.json.JSONArray a = new org.json.JSONArray(json);
                long[] p = new long[a.length()];
                for (int i = 0; i < p.length; i++) p[i] = a.getLong(i);
                Fx.buzz(MainActivity.this, p);
            } catch (org.json.JSONException e) {
                android.util.Log.e("tracker", "bad buzz", e);
            }
        }
        @JavascriptInterface public void say(String text) { tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "corner"); }
        @JavascriptInterface public void awake(final boolean on) {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    if (on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
            });
        }
        @JavascriptInterface public void exportData(String s) {
            pending = s;
            startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("application/json").putExtra(Intent.EXTRA_TITLE, "banki-backup-" + TrackerWidget.today() + ".json"), 1);
        }
        @JavascriptInterface public void importData() {
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), 2);
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        if (result != RESULT_OK || data == null) return;
        Uri u = data.getData();
        try {
            if (request == 1 && pending != null) {
                OutputStream out = getContentResolver().openOutputStream(u);
                out.write(pending.getBytes("UTF-8"));
                out.close();
            } else if (request == 2) {
                InputStream in = getContentResolver().openInputStream(u);
                ByteArrayOutputStream all = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                for (int n; (n = in.read(buf)) > 0 && all.size() < 2000000; ) all.write(buf, 0, n);
                in.close();
                web.evaluateJavascript("restore(" + JSONObject.quote(all.toString("UTF-8")) + ")", null);
            }
        } catch (Exception e) {
            android.widget.Toast.makeText(this, "Could not use that file", android.widget.Toast.LENGTH_LONG).show();
        }
    }
}
