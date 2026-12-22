package com.yogi.tracker;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.graphics.Bitmap;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Toast;
import android.view.View;
import android.widget.RemoteViews;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Calendar;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TrackerWidget extends AppWidgetProvider {
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("tracker", Context.MODE_PRIVATE); }
    static String today() { return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()); }

    static final String P = "com.yogi.tracker.";
    static final int[] PICKS = {R.id.p0, R.id.p1, R.id.p2, R.id.p3, R.id.p4, R.id.p5};
    static final int[] CHIPS = {R.id.c0, R.id.c1, R.id.c2, R.id.c3, R.id.c4, R.id.c5}, DAYS = {R.id.d0, R.id.d1, R.id.d2, R.id.d3, R.id.d4, R.id.d5, R.id.d6};

    @Override public void onReceive(final Context c, Intent in) {
        String a = in.getAction();
        if (a == null || !a.startsWith(P)) { super.onReceive(c, in); return; }
        a = a.substring(P.length());
        if (a.equals("SAVE")) {
            final PendingResult done = goAsync();
            new Thread() {
                @Override public void run() {
                    final String msg = Sheets.send(c);
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override public void run() {
                            Toast.makeText(c, msg, Toast.LENGTH_LONG).show();
                            refresh(c);
                            done.finish();
                        }
                    });
                }
            }.start();
            return;
        }
        Fx fx = null;
        boolean tapped = false;
        try {
            JSONObject s = Logic.parse(prefs(c).getString("state", null));
            String k = today();
            Logic.Info before = Logic.info(s, k);
            if (a.equals("SET")) fx = celebrate(s, k, before, Logic.set(s, k));
            else if (a.startsWith("RATE")) {
                int hard = Integer.parseInt(a.substring(4));
                Logic.rate(s, k, hard);
                fx = new Fx("rate");
                fx.n = hard;
            }
            else if (a.equals("UNDO")) Logic.undo(s, k);
            else if (a.equals("MORE")) Logic.rep(s, k, 1);
            else if (a.equals("LESS")) Logic.rep(s, k, -1);
            else if (a.equals("MAXUP")) Logic.max(s, k, 1);
            else if (a.equals("MAXDOWN")) Logic.max(s, k, -1);
            else if (a.equals("UP") && before.ready) {
                fx = new Fx("up");
                for (int n = 0; n < 3; n++) fx.from[n] = Logic.part(s, Logic.LIFTS[n]);
                fx.s0 = Logic.strength(s);
                fx.old = before.move;
                fx.color = color(before.id);
                Logic.up(s, k);
                for (int n = 0; n < 3; n++) fx.to[n] = Logic.part(s, Logic.LIFTS[n]);
                fx.s1 = Logic.strength(s);
                fx.neu = before.next;
            }
            else if (a.equals("CHOOSE")) prefs(c).edit().putBoolean("picker", true).commit();
            else if (a.equals("CLOSE")) prefs(c).edit().putBoolean("picker", false).commit();
            else if (a.equals("SORE")) Logic.sore(s, k);
            else if (a.equals("PAGE")) prefs(c).edit().putBoolean("page", !prefs(c).getBoolean("page", false)).commit();
            else if (a.equals("YES")) Logic.answer(s, k, true);
            else if (a.equals("NO")) Logic.answer(s, k, false);
            else if (a.startsWith("PICK")) {
                prefs(c).edit().putBoolean("picker", false).commit();
                Logic.pick(s, k, Logic.FOCI[Integer.parseInt(a.substring(4))]);
            }
            prefs(c).edit().putString("state", s.toString()).commit();
            tapped = fx == null;
        } catch (Exception e) {
            android.util.Log.e("tracker", "widget action failed", e);
        }
        refresh(c);
        if (fx != null) animate(c, fx);
        else if (tapped) Fx.buzz(c, Fx.pattern("tap"));
    }

    private Fx celebrate(JSONObject s, String k, Logic.Info before, String event) throws Exception {
        if (event == null) return null;
        Logic.Info now = Logic.info(s, k);
        if (event.equals("set") && s.optInt("chain") > 1) event = "combo";
        Fx fx = new Fx(event);
        fx.color = color(now.id);
        fx.n = s.optInt("chain");
        if (event.equals("pb")) {
            fx.title = before.move;
            fx.old = String.valueOf(before.max);
            fx.neu = String.valueOf(before.rep);
        } else if (event.equals("done")) {
            fx.title = word(now.id) + " done";
            fx.sub = Logic.points(s, k) + " points this week";
            Calendar day = Calendar.getInstance();
            day.add(Calendar.DATE, -6);
            SimpleDateFormat key = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            for (int n = 0; n < 7; n++, day.add(Calendar.DATE, 1)) {
                JSONObject e = Logic.entry(s, key.format(day.getTime()));
                fx.week[n] = e == null ? 0 : color(e.optString("f"));
            }
        }
        return fx;
    }

    private static volatile int run;

    /** A widget cannot animate itself, so frames are pushed into an image laid over it. */
    private void animate(Context context, final Fx fx) {
        final Context c = context.getApplicationContext();
        final PendingResult done = goAsync();
        final int mine = ++run;
        new Thread() {
            @Override public void run() {
                try {
                    AppWidgetManager m = AppWidgetManager.getInstance(c);
                    int[] ids = m.getAppWidgetIds(new ComponentName(c, TrackerWidget.class));
                    if (ids.length == 0) return;
                    Bundle o = m.getAppWidgetOptions(ids[0]);
                    float d = c.getResources().getDisplayMetrics().density;
                    // A third of the resolution keeps each frame small, so more of them get through to the launcher.
                    Bitmap frame = Bitmap.createBitmap(Math.max(1, Math.round(o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 320) * d / 3)),
                            Math.max(1, Math.round(o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 440) * d / 3)), Bitmap.Config.ARGB_8888);
                    Fx.buzz(c, Fx.pattern(fx.kind));
                    long start = SystemClock.uptimeMillis();
                    for (long t = 0; t < Fx.ms(fx.kind) && mine == run; t = SystemClock.uptimeMillis() - start) {
                        fx.draw(frame, t);
                        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
                        v.setViewVisibility(R.id.fx, View.VISIBLE);
                        v.setImageViewBitmap(R.id.fx, frame);
                        m.partiallyUpdateAppWidget(ids, v);
                        SystemClock.sleep(Math.max(5, 40 - (SystemClock.uptimeMillis() - start - t)));
                    }
                    if (mine == run) refresh(c);
                } catch (Exception e) {
                    android.util.Log.e("tracker", "widget effect failed", e);
                    refresh(c);
                } finally {
                    done.finish();
                }
            }
        }.start();
    }

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { refresh(c); }
    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle o) { refresh(c); }

    static PendingIntent tap(Context c, String action) {
        Intent i = new Intent(c, TrackerWidget.class).setAction(P + action);
        return PendingIntent.getBroadcast(c, 0, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static PendingIntent open(Context c, String tab, int code) {
        Intent i = new Intent(c, MainActivity.class).putExtra("tab", tab);
        return PendingIntent.getActivity(c, code, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static int color(String f) {
        return f.equals("push") ? 0xFF4DA3FF : f.equals("pull") ? 0xFFFF6B6B : f.equals("legs") ? 0xFF4ADE80
                : f.equals("court") ? 0xFFFFC247 : f.equals("core") ? 0xFFC084FC : 0xFF9E9E9E;
    }
    static int pill(String f) {
        return f.equals("push") ? R.drawable.pill_push : f.equals("pull") ? R.drawable.pill_pull : f.equals("legs") ? R.drawable.pill_legs
                : f.equals("court") ? R.drawable.pill_court : f.equals("core") ? R.drawable.pill_core : R.drawable.pill_rest;
    }
    static int chip(String f) {
        return f.equals("push") ? R.drawable.box_push : f.equals("pull") ? R.drawable.box_pull : f.equals("legs") ? R.drawable.box_legs
                : f.equals("court") ? R.drawable.box_court : f.equals("core") ? R.drawable.box_core : R.drawable.box_rest;
    }
    static void refresh(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (int id : m.getAppWidgetIds(new ComponentName(c, TrackerWidget.class))) {
            Bundle o = m.getAppWidgetOptions(id);
            int width = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250);
            int height = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 180);
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
            try {
                draw(c, v, Logic.parse(prefs(c).getString("state", null)), width, height);
            } catch (Exception e) {
                android.util.Log.e("tracker", "widget draw failed", e);
                v.setContentDescription(R.id.count, "Open the app");
                v.setOnClickPendingIntent(R.id.root, open(c, "today", 1));
            }
            v.setViewVisibility(R.id.fx, View.GONE);
            m.updateAppWidget(id, v);
        }
    }

    static void show(RemoteViews v, int id, boolean on) { v.setViewVisibility(id, on ? View.VISIBLE : View.GONE); }

    static void pic(RemoteViews v, int id, Bitmap b) { v.setImageViewBitmap(id, b); }
    static String word(String f) { return Logic.name(f).substring(2); }

    /** Every visibility and background is set on every pass: the launcher reuses the old views. */
    static void draw(Context c, RemoteViews v, JSONObject s, int width, int height) throws Exception {
        String k = today();
        Logic.Info i = Logic.info(s, k);
        JSONObject ask = Logic.asking(s, k);
        Art a = new Art(c);
        boolean narrow = width < 230, flat = height < 170;
        boolean picker = prefs(c).getBoolean("picker", false) && i.sets == 0 && ask == null;
        boolean page = prefs(c).getBoolean("page", false) && width >= 250 && height >= 280 && ask == null && !picker;
        boolean chips = height >= 330 && !narrow && !page && !picker && ask == null;
        boolean main = ask == null && !page && !picker;
        int side = flat || narrow ? 12 : 20, edge = flat ? 10 : 14;
        v.setViewPadding(R.id.root, (int) (side * a.d), (int) (edge * a.d), (int) (side * a.d), (int) (edge * a.d));
        float inner = width - 2 * side;
        String date = new SimpleDateFormat("EEE d MMM", Locale.US).format(new Date());
        long away = Logic.gap(k, Logic.START);
        String dayNo = away == 1 ? "Starts tomorrow" : away > 1 ? "Starts in " + away + " days" : "Day " + (1 - away);

        // Header: the date on large sizes, the focus on small ones.
        show(v, R.id.head, !flat || picker);
        if (picker) pic(v, R.id.date, a.text("Switch to", 15, Art.INK, true));
        else if (page) pic(v, R.id.date, a.text("Trends \u00B7 " + dayNo, 13, Art.SOFT, false));
        else if (chips) pic(v, R.id.date, a.text(date + " \u00B7 " + i.week + "/6 \u00B7 " + Logic.points(s, k) + " pts", 13, Art.SOFT, false));
        else pic(v, R.id.date, a.tag(i.id, word(i.id), 15, color(i.id)));
        v.setOnClickPendingIntent(R.id.date, open(c, "today", 1));
        show(v, R.id.weigh, !narrow && !picker && ask == null);
        pic(v, R.id.weigh, a.icon("scale", Art.INK));
        v.setOnClickPendingIntent(R.id.weigh, PendingIntent.getActivity(c, 2, new Intent(c, WeighActivity.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        show(v, R.id.view, picker || (!narrow && ask == null));
        pic(v, R.id.view, a.icon(page || picker ? "close" : "next", Art.INK));
        v.setOnClickPendingIntent(R.id.view, picker ? tap(c, "CLOSE") : width >= 250 && height >= 280 ? tap(c, "PAGE") : open(c, "trends", 3));

        show(v, R.id.chips, chips);
        if (chips) {
            for (int n = 0; n < 6; n++) {
                String f = Logic.FOCI[n];
                boolean on = f.equals(i.id), locked = i.sets > 0 && !on;
                pic(v, CHIPS[n], a.shape(f, 6, locked ? Art.LINE : color(f)));
                v.setInt(CHIPS[n], "setBackgroundResource", on ? chip(f) : f.equals(i.due) && !locked ? R.drawable.box_due : R.drawable.box);
                v.setOnClickPendingIntent(CHIPS[n], tap(c, "PICK" + n));
            }
        }

        show(v, R.id.body, main);
        show(v, R.id.page, page);
        show(v, R.id.picker, picker);
        show(v, R.id.ask, ask != null);
        show(v, R.id.buttons, !picker && ask == null);
        boolean full = i.goal > 0 && i.sets >= i.goal;
        String setText = full ? (narrow ? "Save" : "Save day") : i.goal == 0 ? (narrow ? "Train?" : "Train instead?") : i.goal == 1 ? "Done" : "+1 set";
        pic(v, R.id.set, a.text(setText, 15, Art.BLACK, true));
        v.setInt(R.id.set, "setBackgroundResource", pill(i.id));
        v.setOnClickPendingIntent(R.id.set, tap(c, full ? "SAVE" : i.goal == 0 ? "CHOOSE" : "SET"));
        // With the chips showing, this is always undo; without them it opens the list until a set is in.
        boolean change = i.sets == 0 && !chips;
        pic(v, R.id.second, a.icon(change ? "next" : "undo", change || i.sets > 0 ? Art.INK : Art.LINE));
        v.setContentDescription(R.id.second, change ? "Change focus" : "Undo a set");
        v.setOnClickPendingIntent(R.id.second, tap(c, change ? "CHOOSE" : "UNDO"));

        JSONArray row = Logic.row(s, k);
        boolean room = !narrow && width >= 250;
        boolean rating = i.id.equals("court") && i.sets > 0 && !i.done.has("h") && main;
        boolean sore = room && main && i.sets == 0 && !i.id.equals("rest"), save = room && main && !sore && row != null && !full;
        show(v, R.id.sore, sore);
        show(v, R.id.save, save);
        pic(v, R.id.sore, a.text("Sore?", 13, Art.INK, true));
        pic(v, R.id.save, a.text(row != null && row.toString().equals(prefs(c).getString("sent", "")) ? "Saved" : "Save", 13, Art.INK, true));
        v.setOnClickPendingIntent(R.id.sore, tap(c, "SORE"));
        v.setOnClickPendingIntent(R.id.save, tap(c, "SAVE"));
        // After badminton the same three buttons ask how hard it was.
        if (rating) {
            int[] ids = {R.id.set, R.id.sore, R.id.save};
            String[] words = {"Easy", "Solid", "Smashed"};
            for (int n = 0; n < 3; n++) {
                show(v, ids[n], true);
                pic(v, ids[n], a.text(words[n], 13, n == 0 ? Art.BLACK : Art.INK, true));
                v.setOnClickPendingIntent(ids[n], tap(c, "RATE" + (n + 1)));
            }
        }

        if (picker) {
            for (int n = 0; n < 6; n++) {
                String f = Logic.FOCI[n];
                pic(v, PICKS[n], narrow ? a.shape(f, 7, color(f)) : a.tag(f, word(f), 13, color(f)));
                v.setContentDescription(PICKS[n], word(f));
                v.setInt(PICKS[n], "setBackgroundResource", f.equals(i.id) ? chip(f) : f.equals(i.due) ? R.drawable.box_due : R.drawable.box);
                v.setOnClickPendingIntent(PICKS[n], tap(c, "PICK" + n));
            }
            return;
        }
        if (page) {
            pic(v, R.id.page, Charts.trends(a, s, k, inner, height - 2 * edge - 32 - 52));
            v.setOnClickPendingIntent(R.id.page, open(c, "trends", 3));
            return;
        }
        if (ask != null) {
            String to = ask.optString("f");
            show(v, R.id.offCycle, !flat);
            show(v, R.id.why, !flat);
            pic(v, R.id.offCycle, a.tag(to, ask.optBoolean("sore") ? "Sore" : "Off cycle", 13, color(to)));
            pic(v, R.id.question, a.text(word(to) + "?", narrow ? 20 : 30, color(to), true));
            pic(v, R.id.why, a.text(ask.optBoolean("sore") ? "Rest today?" : "Plan: " + word(i.due), 13, Art.SOFT, false));
            pic(v, R.id.yes, a.text("Switch", 15, Art.BLACK, true));
            v.setInt(R.id.yes, "setBackgroundResource", pill(to));
            pic(v, R.id.no, a.icon("close", Art.INK));
            v.setOnClickPendingIntent(R.id.yes, tap(c, "YES"));
            v.setOnClickPendingIntent(R.id.no, tap(c, "NO"));
            return;
        }

        // Title row, only where the header holds the date.
        show(v, R.id.titleRow, chips || flat);
        pic(v, R.id.title, a.tag(i.id, word(i.id), 15, color(i.id)));
        JSONObject last = s.optJSONObject("last");
        boolean since = last != null && last.optString("d").equals(k) && i.sets > 0;
        show(v, R.id.since, since);
        show(v, R.id.next, !since && !flat);
        pic(v, R.id.next, a.text("Next: " + word(i.after), 13, Art.SOFT, false));
        if (since) v.setChronometer(R.id.since, SystemClock.elapsedRealtime() - (System.currentTimeMillis() - last.optLong("at")), "Last set %s", true);

        String count = i.goal == 0 ? "Rest day" : i.goal == 1 ? (i.sets > 0 ? "Done" : "To play") : i.sets + " of " + i.goal + (narrow ? "" : " sets");
        pic(v, R.id.count, a.text(count, narrow || flat || height < 200 ? 22 : 40, Art.INK, false));
        v.setOnClickPendingIntent(R.id.count, open(c, "today", 1));
        boolean stepper = i.lift && !narrow && height >= 170;
        show(v, R.id.moveRow, height >= 140);
        show(v, R.id.stepper, stepper);
        String move = rating ? "How hard was it?" : narrow || flat ? Logic.reps(i) : !i.lift ? i.move + " \u00B7 " + Logic.reps(i) : stepper ? i.move : i.move + " \u00B7 " + Logic.reps(i);
        pic(v, R.id.move, a.text(move, 13, stepper ? Art.INK : Art.SOFT, stepper));
        pic(v, R.id.reps, a.text(Logic.reps(i), 13, Art.INK, true));
        pic(v, R.id.less, a.icon("minus", Art.INK));
        pic(v, R.id.more, a.icon("plus", Art.INK));
        v.setOnClickPendingIntent(R.id.less, tap(c, "LESS"));
        v.setOnClickPendingIntent(R.id.more, tap(c, "MORE"));
        show(v, R.id.bar, height >= 200 && i.goal > 0);
        if (i.goal > 0) pic(v, R.id.bar, a.bar(inner, i.sets, i.goal, i.pre, i.pre + i.main, color(i.id)));

        show(v, R.id.plan, height >= 200 && !i.plan.isEmpty());
        if (!i.plan.isEmpty()) pic(v, R.id.plan, a.text(i.plan, 13, Art.SOFT, false));
        boolean maxRow = i.pk != null && !narrow && height >= 360;
        show(v, R.id.maxRow, maxRow);
        String mine = "My max " + i.max + (i.hang ? " s" : "");
        pic(v, R.id.maxText, i.ready ? a.text(mine, 15, Art.INK, true) : a.pair(mine, i.advice));
        pic(v, R.id.maxDown, a.icon("minus", Art.INK));
        pic(v, R.id.maxUp, a.icon("plus", Art.INK));
        v.setOnClickPendingIntent(R.id.maxDown, tap(c, "MAXDOWN"));
        v.setOnClickPendingIntent(R.id.maxUp, tap(c, "MAXUP"));
        // On its own line only as the move-up button, or on days without a max.
        show(v, R.id.advice, !narrow && height >= 390 && (i.ready || !maxRow));
        pic(v, R.id.advice, a.text(i.advice, 13, i.ready ? Art.BLACK : Art.SOFT, i.ready));
        v.setInt(R.id.advice, "setBackgroundResource", i.ready ? R.drawable.pill_white : 0);
        v.setViewPadding(R.id.advice, i.ready ? (int) (12 * a.d) : 0, (int) (5 * a.d), 0, (int) (5 * a.d));
        v.setOnClickPendingIntent(R.id.advice, i.ready ? tap(c, "UP") : open(c, "today", 1));

        boolean weekRow = height >= 420 && !narrow;
        show(v, R.id.weekRow, weekRow);
        if (weekRow) {
            Calendar day = Calendar.getInstance();
            day.add(Calendar.DATE, -6);
            SimpleDateFormat key = new SimpleDateFormat("yyyy-MM-dd", Locale.US), letter = new SimpleDateFormat("EEEEE", Locale.US);
            for (int n = 0; n < 7; n++, day.add(Calendar.DATE, 1)) {
                JSONObject e = Logic.entry(s, key.format(day.getTime()));
                pic(v, DAYS[n], a.day(letter.format(day.getTime()), e == null ? null : e.optString("f"), n == 6));
            }
        }

        boolean big = height >= 560 && !narrow;
        show(v, R.id.ladder, big);
        // Spare height is shared between the sections; a ladder, when there is room for one, takes it instead.
        show(v, R.id.g0, !big);
        show(v, R.id.g1, !big && (maxRow || (!narrow && height >= 390)));
        show(v, R.id.g2, !big && weekRow);
        show(v, R.id.g3, !big);
        if (big) {
            String[] moves = i.pk == null ? new String[0] : Logic.moves(i.pk);
            // The longer ladders show the steps either side of the current one.
            int from = i.pk != null ? Math.max(0, Math.min(i.level - 2, moves.length - 6)) : 0;
            String[] text = new String[i.pk != null ? Math.min(6, moves.length) : 4];
            int[] colors = new int[text.length];
            if (i.pk != null) {
                for (int r = 0; r < text.length; r++) {
                    int n = from + r;
                    text[r] = (n + 1) + ". " + moves[n] + (n == i.level ? "  \u00B7  now" : n < i.level ? "  \u00B7  done" : "  \u00B7  at " + Logic.gates(i.pk)[n - 1]);
                    colors[r] = n == i.level ? color(i.id) : Art.SOFT;
                }
            } else {
                text[0] = "Coming up";
                colors[0] = Art.INK;
                int here = Logic.at(Logic.slot(s, k), i.id);
                for (int n = 1; n <= 3; n++) { text[n] = word(Logic.CYCLE[(here + n) % Logic.CYCLE.length]); colors[n] = Art.SOFT; }
            }
            pic(v, R.id.ladder, a.lines(inner, text, colors, i.pk != null ? i.level - from : 0));
        }
    }
}
