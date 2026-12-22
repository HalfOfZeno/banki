package com.yogi.tracker;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.DisplayMetrics;

/** Text and icons as pictures, so weight and size stay as designed whatever the phone's font setting does. */
class Art {
    static final int INK = 0xFFFFFFFF, SOFT = 0xFF9E9E9E, LINE = 0xFF3D3D3D, TRACK = 0xFF2A2A2A, BLACK = 0xFF000000;
    final float d, sp;
    final int dpi;

    Art(Context c) {
        DisplayMetrics m = c.getResources().getDisplayMetrics();
        d = m.density;
        sp = Math.min(m.scaledDensity, m.density * 1.15f);
        dpi = m.densityDpi;
    }

    Bitmap bitmap(float w, float h) {
        Bitmap b = Bitmap.createBitmap(Math.max(1, Math.round(w)), Math.max(1, Math.round(h)), Bitmap.Config.ARGB_8888);
        b.setDensity(dpi);
        return b;
    }

    Paint paint(float size, int color, boolean medium) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        p.setTextSize(size * sp);
        p.setColor(color);
        p.setTypeface(Typeface.create(medium ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        return p;
    }

    Bitmap text(String s, float size, int color, boolean medium) {
        Paint p = paint(size, color, medium);
        Paint.FontMetrics f = p.getFontMetrics();
        Bitmap b = bitmap(p.measureText(s) + 2, f.descent - f.ascent);
        new Canvas(b).drawText(s, 0, -f.ascent, p);
        return b;
    }

    /** A focus shape, followed by a word. */
    Bitmap tag(String focus, String word, float size, int color) {
        Paint p = paint(size, color, true);
        Paint.FontMetrics f = p.getFontMetrics();
        float r = size * sp * .36f, gap = 6 * d, h = f.descent - f.ascent;
        Bitmap b = bitmap(2 * r + gap + p.measureText(word) + 2, h);
        Canvas c = new Canvas(b);
        Charts.shape(c, focus, r, h / 2, r, new Paint(Paint.ANTI_ALIAS_FLAG), color);
        c.drawText(word, 2 * r + gap, -f.ascent, p);
        return b;
    }

    Bitmap shape(String focus, float radius, int color) {
        float r = radius * d;
        Bitmap b = bitmap(2 * r + 2, 2 * r + 2);
        Charts.shape(new Canvas(b), focus, r + 1, r + 1, r, new Paint(Paint.ANTI_ALIAS_FLAG), color);
        return b;
    }

    /** minus, plus, close, next, undo, scale: thin strokes on a 20 dp square. */
    Bitmap icon(String name, int color) {
        Bitmap b = bitmap(20 * d, 20 * d);
        Canvas c = new Canvas(b);
        c.scale(d, d);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.6f);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(color);
        Path path = new Path();
        if (name.equals("minus")) { path.moveTo(4, 10); path.lineTo(16, 10); }
        else if (name.equals("plus")) { path.moveTo(4, 10); path.lineTo(16, 10); path.moveTo(10, 4); path.lineTo(10, 16); }
        else if (name.equals("close")) { path.moveTo(5, 5); path.lineTo(15, 15); path.moveTo(15, 5); path.lineTo(5, 15); }
        else if (name.equals("next")) { path.moveTo(8, 5); path.lineTo(13, 10); path.lineTo(8, 15); }
        else if (name.equals("undo")) {
            path.moveTo(8, 4.5f); path.lineTo(4, 8.5f); path.lineTo(8, 12.5f);
            path.moveTo(4, 8.5f); path.lineTo(12, 8.5f);
            path.arcTo(new RectF(8, 8.5f, 16, 16.5f), 270, 90);
            path.lineTo(16, 16);
        } else {
            path.moveTo(10, 4); path.lineTo(10, 16); path.moveTo(6, 16); path.lineTo(14, 16); path.moveTo(4, 5.5f); path.lineTo(16, 5.5f);
            path.moveTo(1.5f, 11); path.lineTo(4, 5.5f); path.lineTo(6.5f, 11); path.arcTo(new RectF(1.5f, 8.5f, 6.5f, 13.5f), 0, 180);
            path.moveTo(13.5f, 11); path.lineTo(16, 5.5f); path.lineTo(18.5f, 11); path.arcTo(new RectF(13.5f, 8.5f, 18.5f, 13.5f), 0, 180);
        }
        c.drawPath(path, p);
        return b;
    }

    /** One rounded segment for each set, across the whole width (dp). */
    Bitmap bar(float width, int sets, int goal, int from, int to, int color) {
        Bitmap b = bitmap(width * d, 6 * d);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float gap = 4 * d, w = (b.getWidth() - gap * (goal - 1)) / Math.max(1, goal), h = b.getHeight();
        for (int n = 0; n < goal; n++) {
            // The add-on sets (core, hamstrings) fill in a paler shade.
            p.setColor(n < sets ? (n >= from && n < to ? color : color & 0x00FFFFFF | 0x99000000) : TRACK);
            c.drawRoundRect(new RectF(n * (w + gap), 0, n * (w + gap) + w, h), h / 2, h / 2, p);
        }
        return b;
    }

    /** A weekday letter over the shape trained that day, or a dot. */
    Bitmap day(String letter, String focus, boolean today) {
        Paint p = paint(13, today ? INK : SOFT, today);
        p.setTextAlign(Paint.Align.CENTER);
        Bitmap b = bitmap(24 * d, 30 * d);
        Canvas c = new Canvas(b);
        c.drawText(letter, b.getWidth() / 2f, -p.getFontMetrics().ascent, p);
        Paint q = new Paint(Paint.ANTI_ALIAS_FLAG);
        if (focus != null) Charts.shape(c, focus, b.getWidth() / 2f, 24 * d, 5 * d, q, TrackerWidget.color(focus));
        else { q.setColor(LINE); c.drawCircle(b.getWidth() / 2f, 24 * d, 2 * d, q); }
        return b;
    }

    /** A strong line over a quiet one. */
    Bitmap pair(String top, String under) {
        Paint p = paint(15, INK, true), q = paint(13, SOFT, false);
        float first = p.getFontMetrics().descent - p.getFontMetrics().ascent, second = q.getFontMetrics().descent - q.getFontMetrics().ascent;
        Bitmap b = bitmap(Math.max(p.measureText(top), q.measureText(under)) + 2, first + 2 * d + second);
        Canvas c = new Canvas(b);
        c.drawText(top, 0, -p.getFontMetrics().ascent, p);
        c.drawText(under, 0, first + 2 * d - q.getFontMetrics().ascent, q);
        return b;
    }

    /** Lines of text, one under another. */
    Bitmap lines(float width, String[] text, int[] colors, int bold) {
        float row = 24 * d;
        Bitmap b = bitmap(width * d, row * text.length);
        Canvas c = new Canvas(b);
        for (int n = 0; n < text.length; n++) c.drawText(text[n], 0, row * n + 17 * d, paint(13, colors[n], n == bold));
        return b;
    }
}
