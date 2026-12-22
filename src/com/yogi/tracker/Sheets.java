package com.yogi.tracker;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

/** Sends one day to the person's own Apps Script, which appends it to their sheet. The only network use. */
class Sheets {
    static final String PREFIX = "https://script.google.com/";

    static String url(Context c) { return TrackerWidget.prefs(c).getString("url", ""); }

    /** Call off the main thread. Returns a short message for the person. */
    static String send(Context c) {
        try {
            String url = url(c);
            if (!url.startsWith(PREFIX)) return "Set up Sheets in the app first";
            JSONArray row = Logic.row(Logic.parse(TrackerWidget.prefs(c).getString("state", null)), TrackerWidget.today());
            if (row == null) return "Nothing to save yet";
            String sig = row.toString();
            if (sig.equals(TrackerWidget.prefs(c).getString("sent", ""))) return "Already saved";
            HttpURLConnection h = (HttpURLConnection) new URL(url).openConnection();
            h.setConnectTimeout(8000);
            h.setReadTimeout(8000);
            h.setDoOutput(true);
            h.setRequestProperty("Content-Type", "application/json");
            OutputStream out = h.getOutputStream();
            out.write(new JSONObject().put("row", row).toString().getBytes("UTF-8"));
            out.close();
            InputStream in = h.getInputStream();
            Scanner sc = new Scanner(in, "UTF-8").useDelimiter("\\A");
            String reply = sc.hasNext() ? sc.next().trim() : "";
            in.close();
            if (!reply.equals("ok")) return "The sheet did not accept it";
            TrackerWidget.prefs(c).edit().putString("sent", sig).commit();
            return "Saved to your sheet";
        } catch (Exception e) {
            android.util.Log.e("tracker", "sheet save failed", e);
            return "Could not reach the sheet";
        }
    }
}
