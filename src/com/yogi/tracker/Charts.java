package com.yogi.tracker;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.text.SimpleDateFormat;

/** The trends page of the widget, drawn as one picture: weight, body fat, strength, last 5 weeks. */
class Charts {
    static void shape(Canvas c, String f, float x, float y, float r, Paint p, int color) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        Path path = new Path();
        if (f.equals("push")) { path.moveTo(x, y - r); path.lineTo(x + r, y + r); path.lineTo(x - r, y + r); }
        else if (f.equals("pull")) { path.moveTo(x - r, y - r); path.lineTo(x + r, y - r); path.lineTo(x, y + r); }
        else if (f.equals("legs")) { c.drawRect(x - r, y - r, x + r, y + r, p); return; }
        else if (f.equals("court")) { c.drawCircle(x, y, r, p); return; }
        else if (f.equals("core")) { path.moveTo(x, y - r); path.lineTo(x + r, y); path.lineTo(x, y + r); path.lineTo(x - r, y); }
        else { c.drawRect(x - r, y - r / 4, x + r, y + r / 4, p); return; }
        path.close();
        c.drawPath(path, p);
    }

    /** A card with a title; with two or more values, a line over a soft fill. */
    static void spark(Art art, Canvas c, List<Double> v, float x, float y, float w, float h, int color, String title, String empty) {
        float d = art.d;
        card(c, art, x, y, w, h);
        c.drawText(title, x + 10 * d, y + 20 * d, art.paint(13, Art.INK, true));
        if (v.size() < 2) { c.drawText(empty, x + 10 * d, y + 38 * d, art.paint(12, Art.SOFT, false)); return; }
        float left = x + 10 * d, right = x + w - 12 * d, top = y + 30 * d, bottom = y + h - 10 * d;
        double lo = v.get(0), hi = v.get(0);
        for (double n : v) { lo = Math.min(lo, n); hi = Math.max(hi, n); }
        Path path = new Path();
        float px = left, py = top;
        for (int n = 0; n < v.size(); n++) {
            px = left + (right - left) * n / (v.size() - 1);
            py = (float) (bottom - (hi == lo ? (bottom - top) / 2 : (v.get(n) - lo) / (hi - lo) * (bottom - top)));
            if (n == 0) path.moveTo(px, py); else path.lineTo(px, py);
        }
        Path under = new Path(path);
        under.lineTo(right, bottom);
        under.lineTo(left, bottom);
        under.close();
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color & 0x00FFFFFF | 0x2E000000);
        c.drawPath(under, p);
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.2f * d);
        c.drawPath(path, p);
        p.setStyle(Paint.Style.FILL);
        c.drawCircle(px, py, 3.5f * d, p);
    }

    static void card(Canvas c, Art art, float x, float y, float w, float h) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(0xFF101010);
        c.drawRoundRect(new RectF(x, y, x + w, y + h), 14 * art.d, 14 * art.d, p);
    }

    /** The three ladder colours blended by how far each has come. */
    static int mix(double[] v) {
        double r = 0, g = 0, b = 0, all = 0;
        for (int n = 0; n < 3; n++) {
            int col = TrackerWidget.color(Logic.LIFTS[n]);
            double w = v[n] * v[n];
            r += (col >> 16 & 255) * w; g += (col >> 8 & 255) * w; b += (col & 255) * w; all += w;
        }
        if (all == 0) return Art.SOFT;
        return 0xFF000000 | (int) (r / all) << 16 | (int) (g / all) << 8 | (int) (b / all);
    }

    static Path triangle(float x, float y, float[] r) {
        float[][] dir = {{0, -1}, {.866f, .5f}, {-.866f, .5f}};
        Path p = new Path();
        for (int n = 0; n < 3; n++) {
            float px = x + dir[n][0] * r[n], py = y + dir[n][1] * r[n];
            if (n == 0) p.moveTo(px, py); else p.lineTo(px, py);
        }
        p.close();
        return p;
    }

    /** width and height are in dp. */
    static Bitmap trends(Art art, JSONObject s, String k, float width, float height) throws Exception {
        float d = art.d, w0 = width * d, h0 = height * d, gap = 8 * d, col = (w0 - gap) / 2, x2 = col + gap;
        Bitmap b = art.bitmap(w0, h0);
        Canvas c = new Canvas(b);
        Paint head = art.paint(13, Art.INK, true), soft = art.paint(12, Art.SOFT, false), big = art.paint(30, Art.INK, false);
        Paint q = new Paint(Paint.ANTI_ALIAS_FLAG);

        // Strength and consistency.
        float top = 76 * d;
        card(c, art, 0, 0, col, top);
        card(c, art, x2, 0, col, top);
        int now = Logic.strength(s), up = now - s.optInt("base", now), steady = Logic.consistency(s, k);
        c.drawText("Strength", 10 * d, 18 * d, soft);
        c.drawText(String.valueOf(now), 10 * d, 50 * d, big);
        c.drawText((up >= 0 ? "+" : "") + up + " since day 1", 10 * d, 68 * d, soft);
        c.drawText("Consistency", x2 + 10 * d, 18 * d, soft);
        c.drawText(steady < 0 ? "\u2013" : steady + "%", x2 + 10 * d, 50 * d, big);
        c.drawText(steady < 0 ? "from first set" : "last 4 weeks", x2 + 10 * d, 68 * d, soft);
        c.drawText("Next: " + Logic.milestone(s), 2 * d, top + 18 * d, soft);
        JSONArray jumps = s.getJSONArray("jump");
        if (jumps.length() > 0) {
            int best = 0;
            for (int n = 0; n < jumps.length(); n++) best = Math.max(best, jumps.getJSONObject(n).optInt("broad"));
            String jump = "Jump " + best + " cm";
            float at = w0 - soft.measureText(jump) - 2 * d;
            if (best > 0 && at > 8 * d + soft.measureText("Next: " + Logic.milestone(s))) c.drawText(jump, at, top + 18 * d, soft);
        }

        // Balance of the three ladders, and the last five weeks.
        float y = top + 26 * d, rest = h0 - y;
        boolean weight = height >= 270;
        float mid = weight ? Math.min(150 * d, rest - 70 * d - gap) : rest;
        card(c, art, 0, y, col, mid);
        card(c, art, x2, y, col, mid);
        double[] v = new double[3];
        int best = 0;
        for (int n = 0; n < 3; n++) { v[n] = Logic.part(s, Logic.LIFTS[n]); if (v[n] > v[best]) best = n; }
        Paint strong = art.paint(12, TrackerWidget.color(Logic.LIFTS[best]), true);
        String word = Logic.name(Logic.LIFTS[best]).substring(2) + " leads";
        c.drawText(word, 10 * d, y + 18 * d, strong);
        float radius = Math.max(10 * d, Math.min((mid - 54 * d) / 1.5f, col / 2 - 14 * d));
        float cx = col / 2, cy = y + 28 * d + radius;
        q.setStyle(Paint.Style.STROKE);
        q.setStrokeWidth(d);
        q.setColor(0xFF2A2A2A);
        for (float ring : new float[]{1, .5f}) c.drawPath(triangle(cx, cy, new float[]{radius * ring, radius * ring, radius * ring}), q);
        float[] r = new float[3];
        for (int n = 0; n < 3; n++) r[n] = (float) (radius * v[n] / Math.max(1e-9, v[best]));
        int blend = mix(v);
        q.setStyle(Paint.Style.FILL);
        q.setColor(blend & 0x00FFFFFF | 0x59000000);
        c.drawPath(triangle(cx, cy, r), q);
        q.setStyle(Paint.Style.STROKE);
        q.setStrokeWidth(2 * d);
        q.setColor(blend);
        c.drawPath(triangle(cx, cy, r), q);
        float[][] dir = {{0, -1}, {.866f, .5f}, {-.866f, .5f}};
        for (int n = 0; n < 3; n++) shape(c, Logic.LIFTS[n], cx + dir[n][0] * r[n], cy + dir[n][1] * r[n], 4.5f * d, q, TrackerWidget.color(Logic.LIFTS[n]));
        float x = 10 * d;
        for (int n = 0; n < 3; n++) {
            String score = String.valueOf(Math.round(v[n]));
            shape(c, Logic.LIFTS[n], x + 4 * d, y + mid - 13 * d, 3.5f * d, q, TrackerWidget.color(Logic.LIFTS[n]));
            c.drawText(score, x + 11 * d, y + mid - 9 * d, soft);
            x += 20 * d + soft.measureText(score);
        }

        c.drawText("Last 5 weeks", x2 + 10 * d, y + 18 * d, head);
        float cell = Math.min((col - 20 * d) / 7, (mid - 34 * d) / 5);
        float left = x2 + (col - 7 * cell) / 2;
        Calendar day = Calendar.getInstance();
        day.add(Calendar.DATE, -34);
        SimpleDateFormat key = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        for (int n = 0; n < 35; n++, day.add(Calendar.DATE, 1)) {
            float px = left + (n % 7) * cell, py = y + 26 * d + (n / 7) * cell;
            JSONObject e = Logic.entry(s, key.format(day.getTime()));
            q.setStyle(Paint.Style.FILL);
            q.setColor(e != null ? TrackerWidget.color(e.optString("f")) : n == 34 ? 0xFF4A4A4A : 0xFF222222);
            c.drawRoundRect(new RectF(px + d, py + d, px + cell - d, py + cell - d), 3 * d, 3 * d, q);
        }

        if (!weight) return b;
        JSONArray w = s.getJSONArray("weigh");
        List<Double> kg = new ArrayList<Double>(), fat = new ArrayList<Double>();
        String lastKg = "Weight", lastFat = "Body fat";
        for (int n = 0; n < w.length(); n++) {
            JSONObject e = w.getJSONObject(n);
            kg.add(e.getDouble("kg"));
            lastKg = e.get("kg") + " kg";
            if (!e.isNull("fat")) { fat.add(e.getDouble("fat")); lastFat = e.get("fat") + "% fat"; }
        }
        float low = y + mid + gap;
        spark(art, c, kg, 0, low, col, h0 - low, 0xFF4DA3FF, lastKg, "2 weigh-ins needed");
        spark(art, c, fat, x2, low, col, h0 - low, 0xFFFFC247, lastFat, "2 readings needed");
        return b;
    }
}
