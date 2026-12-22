package com.yogi.tracker;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.media.AudioAttributes;
import android.os.Vibrator;

/** The widget's copy of assets/fx.js: same moments, same times. */
class Fx {
    static final int[] HUES = {0xFF4DA3FF, 0xFFFF6B6B, 0xFF4ADE80, 0xFFFFC247, 0xFFC084FC};
    static final int WHITE = 0xFFFFFFFF, GOLD = 0xFFFFC247, GREY = 0xFF9E9E9E;

    String kind, title = "", sub = "", old = "", neu = "";
    int color = WHITE, n = 1, s0, s1;
    int[] week = new int[7];
    double[] from = new double[3], to = new double[3];

    Fx(String kind) { this.kind = kind; }

    static int ms(String k) { return k.equals("set") || k.equals("combo") ? 700 : k.equals("done") ? 3900 : k.equals("up") ? 3500 : k.equals("pb") ? 1600 : k.equals("rate") ? 900 : 0; }
    static int[][] beats(String k) {
        if (k.equals("set")) return new int[][]{{0, 90}};
        if (k.equals("combo")) return new int[][]{{0, 90}, {150, 40}};
        if (k.equals("done")) return new int[][]{{450, 15}, {580, 20}, {710, 25}, {840, 35}, {1150, 250}, {1550, 40}, {1870, 40}, {2190, 40}, {2800, 30}, {3100, 15}, {3220, 15}, {3340, 15}};
        if (k.equals("up")) return new int[][]{{0, 20}, {140, 20}, {280, 20}, {420, 200}, {2000, 15}, {2180, 15}, {2360, 15}, {2540, 15}, {2900, 120}};
        if (k.equals("pb")) return new int[][]{{300, 60}, {420, 140}};
        if (k.equals("rate")) return new int[][]{{0, 40}, {80, 90}};
        return new int[][]{{0, 30}, {100, 30}};
    }
    /** Android's form: wait, buzz, wait, buzz. */
    static long[] pattern(String k) {
        int[][] b = beats(k);
        long[] out = new long[b.length * 2];
        int at = 0;
        for (int i = 0; i < b.length; i++) { out[2 * i] = b[i][0] - at; out[2 * i + 1] = b[i][1]; at = b[i][0] + b[i][1]; }
        return out;
    }
    /** Marked as a notification, or Android drops vibration from an app that is not on screen. */
    @SuppressWarnings("deprecation")
    static void buzz(Context c, long[] p) {
        Vibrator v = (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
        if (v == null) return;
        v.cancel();
        if (p.length > 0) v.vibrate(p, -1, new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT).build());
    }

    private Canvas g;
    private float w, h, u, cx, cy, t;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    static float clamp(float x) { return Math.max(0, Math.min(1, x)); }
    static float ease(float x) { float y = 1 - clamp(x); return 1 - y * y * y; }
    static float back(float x) { float y = clamp(x) - 1; return 1 + 2.7f * y * y * y + 1.7f * y * y; }

    private void paint(int c, float a) { p.setStyle(Paint.Style.FILL); p.setColor(c); p.setAlpha(Math.round(255 * clamp(a))); }
    private void fill(int c, float a) { paint(c, a); g.drawRect(0, 0, w, h, p); }
    private void flash(float at, int c, float len, float top) { float k = (t - at) / len; if (k >= 0 && k < 1) fill(c, top * (1 - k)); }
    private void ring(float x, float y, float r, int c, float a, float lw) {
        if (a <= 0 || r <= 0) return;
        paint(c, a); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(lw * u); g.drawCircle(x, y, r, p);
    }
    private void burst(float at, float x, float y, int count, int[] cols, float v) {
        float a = (t - at) / 1000;
        if (a < 0 || a > 1.1f) return;
        for (int i = 0; i < count; i++) {
            double th = i * 2.399963;
            float s = v * u * (.35f + (i * .754877f) % 1), r = s * (float) (1 - Math.exp(-3.5 * a));
            paint(cols[i % cols.length], 1 - a / 1.1f);
            g.drawCircle(x + (float) Math.cos(th) * r, y + (float) Math.sin(th) * r + 28 * u * a * a, u * (.7f + (i % 3) * .45f), p);
        }
    }
    private void text(String s, float x, float y, float size, int c, float a) {
        if (a <= 0) return;
        paint(c, a); p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL)); p.setTextAlign(Paint.Align.CENTER); p.setTextSize(size);
        float m = p.measureText(s);
        if (m > w * .92f) p.setTextSize(size * w * .92f / m);
        g.drawText(s, x, y + p.getTextSize() * .35f, p);
    }
    private Path corners(float x, float y, float r, double[] v) {
        Path path = new Path();
        for (int i = 0; i < 3; i++) {
            double a = -Math.PI / 2 + i * 2.0944;
            float k = r * (v == null ? 1 : (float) v[i]), px = x + k * (float) Math.cos(a), py = y + k * (float) Math.sin(a);
            if (i == 0) path.moveTo(px, py); else path.lineTo(px, py);
        }
        path.close();
        return path;
    }
    private void card(String s, float y, int bg, int fg, float sc) {
        float bw = Math.min(w * .86f, u * 140) * sc, bh = u * 17 * sc;
        paint(bg, 1); g.drawRect(cx - bw / 2, y - bh / 2, cx + bw / 2, y + bh / 2, p);
        text(s, cx, y, u * 7 * sc, fg, 1);
    }

    void draw(Bitmap b, float time) {
        b.eraseColor(0);
        g = new Canvas(b); w = b.getWidth(); h = b.getHeight(); u = Math.min(w, h) / 100; cx = w / 2; cy = h * .42f; t = time;
        if (kind.equals("set") || kind.equals("combo")) {
            flash(0, WHITE, 350, .8f);
            ring(cx, h * .82f, u * (4 + 80 * ease(t / 600)), color, 1 - t / 600, 1.6f);
            if (kind.equals("combo") && t >= 150) text("\u00D7" + n, w * .78f, h * .24f, u * (12 + Math.min(n, 5) * 3) * (3 - 2 * back((t - 150) / 220)), HUES[(Math.max(1, n) - 1) % 5], 1 - clamp((t - 550) / 150));
        } else if (kind.equals("done")) {
            fill(0xFF000000, Math.min(.94f, t / 200) * (1 - clamp((t - 3700) / 200)));
            if (t < 1150) {
                for (int i = 0; i < 4; i++) { float k = (t - i * 130) / 450; if (k >= 0 && k < 1) ring(cx, cy, u * 60 * (1 - k * k) + u, color, .2f + k, 1); }
                paint(color, 1); g.drawPath(corners(cx, cy, u * 18 * (1 - .85f * ease(t / 900)), null), p);
            } else {
                if (t < 2450) { paint(color, 1); g.drawPath(corners(cx, cy, u * 24 * back((t - 1150) / 450), null), p); text(title, cx, h * .7f, u * 9, WHITE, (t - 1300) / 200); }
                ring(cx, cy, u * 90 * ease((t - 1150) / 700), color, 1 - (t - 1150) / 700, 1.6f);
                if (t >= 1270) ring(cx, cy, u * 70 * ease((t - 1270) / 700), WHITE, 1 - (t - 1270) / 700, 1);
            }
            flash(1150, WHITE, 420, .85f); burst(1150, cx, cy, 90, HUES, 70);
            float[][] at = {{.25f, .3f}, {.75f, .26f}, {.5f, .5f}};
            for (int i = 0; i < 3; i++) { flash(1550 + i * 320, HUES[i], 300, .3f); burst(1550 + i * 320, w * at[i][0], h * at[i][1], 46, new int[]{HUES[i], WHITE}, 45); }
            if (t >= 2450) {
                float cw = w * .11f, gap = w * .015f, x0 = cx - (7 * cw + 6 * gap) / 2;
                for (int i = 0; i < 7; i++) {
                    float flip = i == 6 ? (t - 2500) / 600 : 1, sx = i == 6 ? (float) Math.abs(Math.cos(clamp(flip) * Math.PI * 2)) : 1;
                    float hop = t > 3100 + i * 60 && t < 3420 + i * 60 ? (float) Math.sin((t - 3100 - i * 60) / 320 * Math.PI) * u * 7 : 0;
                    paint(i == 6 && flip < .25f || week[i] == 0 ? 0xFF222222 : week[i], 1);
                    float left = x0 + i * (cw + gap) + cw * (1 - sx) / 2;
                    g.drawRect(left, cy - cw / 2 - hop, left + cw * sx, cy + cw / 2 - hop, p);
                }
                text(title, cx, h * .62f, u * 9, WHITE, 1); text(sub, cx, h * .74f, u * 6, GREY, 1);
            }
        } else if (kind.equals("up")) {
            fill(0xFF000000, Math.min(.95f, t / 150) * (1 - clamp((t - 3300) / 200)));
            if (t < 420) card(old, cy + ((int) (t / 45) % 2 == 1 ? 1 : -1) * u * 2 * (t / 420), 0xFF222222, GREY, 1);
            else if (t < 1200) { card(neu, cy, color, 0xFF000000, .2f + .8f * back((t - 420) / 400)); text("NEW STEP", cx, cy + u * 20, u * 6, WHITE, 1); }
            else {
                float k = back((t - 1200) / 800);
                double top = 1e-9;
                for (int i = 0; i < 3; i++) top = Math.max(top, Math.max(from[i], to[i]));
                double[] v = new double[3];
                for (int i = 0; i < 3; i++) v[i] = (from[i] + (to[i] - from[i]) * k) / top;
                float r = u * 30;
                paint(0xFF333333, 1); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u); g.drawPath(corners(cx, cy, r, null), p);
                paint(color, .35f); g.drawPath(corners(cx, cy, r, v), p);
                paint(color, 1); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(u); g.drawPath(corners(cx, cy, r, v), p);
                float pop = t > 2900 ? 1 + .3f * (float) Math.sin(clamp((t - 2900) / 300) * Math.PI) : 1;
                text(String.valueOf(Math.round(s0 + (s1 - s0) * ease((t - 2000) / 900))), cx, h * .76f, u * 16 * pop, WHITE, 1);
                text(neu, cx, h * .9f, u * 6, color, 1);
            }
            flash(420, WHITE, 420, .85f); burst(420, cx, cy, 80, new int[]{color, 0xFF888888, WHITE}, 60);
            flash(2900, color, 300, .4f); burst(2900, cx, h * .76f, 40, new int[]{color, WHITE}, 40);
        } else if (kind.equals("pb")) {
            fill(0xFF000000, Math.min(.92f, t / 150) * (1 - clamp((t - 1400) / 200)));
            text(title, cx, cy - u * 16, u * 7, WHITE, t / 150);
            text(t < 300 ? old : neu, cx, cy + u * 2, u * 20 * (t < 300 ? 1 : 2 - back((t - 300) / 250)), t < 300 ? WHITE : GOLD, 1);
            text("PERSONAL BEST", cx, cy + u * 22, u * 6, GOLD, (t - 420) / 150);
            flash(300, GOLD, 420, .5f); burst(300, cx, cy, 90, new int[]{GOLD, WHITE}, 60);
        } else if (kind.equals("rate")) {
            flash(0, GOLD, 300, .45f); burst(0, cx, h * .6f, 60, new int[]{GOLD, WHITE}, 30 + n * 14);
        }
    }
}
