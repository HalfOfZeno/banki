package com.yogi.tracker;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TreeMap;
import java.util.TimeZone;

/** The same rules as assets/app.js, for the widget. No Android imports, so it can be tested on a PC. */
public class Logic {
    static final String START = "2026-12-17";
    static final String[] CYCLE = {"push", "pull", "legs", "push", "pull", "court", "rest"};
    /** Every focus that can be chosen, in chip order. */
    static final String[] FOCI = {"push", "pull", "legs", "rest", "court", "core"};
    /** Work that follows the main sets of a day, in order. */
    static String[] extras(String f) { return f.equals("legs") ? new String[]{"hams", "calf", "iso"} : f.equals("pull") ? new String[]{"rear"} : f.equals("court") ? new String[]{"core"} : new String[0]; }
    static int extraSets(String x) { return x.equals("hams") ? 5 : x.equals("plyo") ? 6 : x.equals("core") ? 4 : x.equals("calf") ? 4 : x.equals("rear") ? 3 : 2; }
    static final String[][] CORE = {{"Front plank", "30-45 s hold"}, {"Side plank", "30 s each side"}, {"Hollow hold", "20-30 s hold"}};
    /** Work that comes before the main sets, in order. */
    static final String[][] ISO = {{"Wall sit", "45 s"}, {"Split squat hold", "30 s each leg"}};
    static String[] pre(String f) { return f.equals("legs") ? new String[]{"plyo"} : new String[0]; }
    static final String[][] PLYO = {{"Jump squat", "8 reps"}, {"Jumping lunge", "6 reps/leg"}, {"Tuck jump", "5 reps"}};
    static String word(String k) {
        switch (k) { case "plyo": return "Jumps"; case "iso": return "Holds"; case "base": return "Push-ups"; case "push": return "Push-ups"; case "pike": return "Pikes"; case "pull": return "Pull-ups"; case "legs": return "Squats"; case "hams": return "Hams"; case "calf": return "Calves"; case "rear": return "Rear delts"; case "rdl": return "RDL"; default: return "Core"; }
    }
    static final String[] LIFTS = {"push", "pull", "legs"};

    static String name(String f) {
        switch (f) {
            case "push": return "▲ Push";
            case "pull": return "▼ Pull";
            case "legs": return "■ Legs";
            case "court": return "● Badminton";
            case "core": return "◆ Core";
            default: return "▬ Rest";
        }
    }
    static int target(String f) {
        switch (f) { case "push": return 12; case "pull": return 10; case "legs": return 6; case "court": return 1; case "core": return 4; default: return 0; }
    }
    /** Main sets for a day: fewer where each set is long (hangs, wall push-ups, the first squat), more where each set is only a few hard reps. */
    static int mainSets(JSONObject s, String f) {
        int n = target(f);
        int[] g = gates(f);
        if (g.length == 0 || s == null) return n;
        int gate = g[Math.min(g.length - 1, s.optJSONObject("level").optInt(f, 0))];
        return gate >= 25 ? n - (f.equals("legs") ? 0 : 1) : gate <= 6 ? n + 2 : n;
    }
    static String[] moves(String f) {
        switch (f) {
            case "push": return new String[]{"Wall push-up", "High incline push-up", "Knee push-up", "Low incline push-up", "Push-up", "Diamond push-up", "Decline push-up", "High decline push-up", "Pseudo planche push-up", "Archer push-up", "Incline one-arm push-up", "One-arm negative", "One-arm push-up"};
            case "pull": return new String[]{"Active hang", "Scapular pull", "Jumping pull-up", "Negative pull-up", "Chin-up", "Pull-up", "L-sit pull-up", "Chest-to-bar", "Archer pull-up", "One-arm negative", "Assisted one-arm pull-up", "One-arm pull-up"};
            case "legs": return new String[]{"Squat", "Pause squat", "Split squat", "Bulgarian squat", "Step-down", "Box pistol", "Assisted pistol", "Shrimp squat", "Pistol squat", "Weighted pistol"};
            case "calf": return new String[]{"Calf raise", "Single-leg calf raise", "Single-leg calf raise, 3 s lowering", "Single-leg calf raise off a step"};
            case "rear": return new String[]{"Prone T raise", "Prone Y raise", "Prone Y-T-W", "Prone Y-T-W, 3 s hold"};
            case "hams": return new String[]{"Glute bridge", "Single-leg bridge", "Bridge walkout", "Towel curl, lowering", "Towel slide curl", "One-leg curl, lowering", "One-leg slide curl"};
            case "pike": return new String[]{"Pike push-up", "Feet-elevated pike push-up", "Wall handstand negative", "Partial handstand push-up", "Wall handstand push-up"};
            default: return new String[0];
        }
    }
    static int[] gates(String f) {
        switch (f) {
            case "push": return new int[]{25, 20, 20, 15, 20, 15, 15, 15, 12, 10, 10, 5, 10};
            case "pull": return new int[]{30, 12, 10, 5, 8, 10, 8, 8, 6, 3, 5, 5};
            case "calf": return new int[]{25, 20, 15, 15};
            case "rear": return new int[]{20, 20, 15, 10};
            case "legs": return new int[]{25, 20, 20, 15, 12, 10, 10, 10, 10, 12};
            case "hams": return new int[]{25, 15, 10, 8, 12, 6, 10};
            case "pike": return new int[]{15, 12, 8, 8, 5};
            default: return new int[0];
        }
    }
    /** Steps held for seconds rather than counted. */
    static boolean hold(String f, int level) { return f.equals("pull") && level == 0; }

    /** Where each step of the first, shorter ladders sits in the longer ones. */
    static final int[][] MOVED = {{1, 2, 4, 6, 5, 9}, {0, 2, 4, 6, 8, 9}, {0, 2, 3, 6, 8}};

    /** Where the eleven-step ladders sit in the current ones. */
    static final int[][] THIRD = {{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 11}, {0, 1, 2, 3, 5, 6, 7, 8, 9, 10, 11}, {0, 1, 2, 3, 4, 5, 6, 7, 8}};

    static void migrate(JSONObject o) throws JSONException {
        if (o.optInt("lv") >= 3) return;
        int from = o.optInt("lv");
        JSONObject level = o.optJSONObject("level"), max = o.optJSONObject("max");
        for (int n = 0; n < LIFTS.length; n++) {
            String f = LIFTS[n];
            int[] to2 = from < 2 ? MOVED[n] : null, to3 = THIRD[n];
            if (level != null) level.put(f, step(to3, step(to2, level.optInt(f, 0))));
            JSONObject m = max == null ? null : max.optJSONObject(f);
            if (m == null) continue;
            JSONObject to = new JSONObject();
            for (int l = 0; l < 20; l++) if (m.has(String.valueOf(l))) to.put(String.valueOf(step(to3, step(to2, l))), m.get(String.valueOf(l)));
            max.put(f, to);
        }
        o.remove("score");
        o.remove("base");
        o.remove("rep");
        o.put("lv", 3);
    }

    /** Levels past the end of a map keep their place. */
    static int step(int[] map, int l) { return map == null || l >= map.length ? l : map[l]; }

    /** Pike sets replace some push-up sets once the plain push-up step is reached. */
    static boolean pikeOpen(JSONObject s) { return s.optJSONObject("level").optInt("push", 0) >= 4; }

    static int pullStep(int l) { return l < 2 ? 0 : l <= 3 ? 1 : l - 2; }

    static JSONObject parse(String s) throws JSONException {
        JSONObject o = s == null ? new JSONObject() : new JSONObject(s);
        if (s == null) o.put("lv", 3);
        migrate(o);
        if (!o.has("log")) o.put("log", new JSONArray());
        if (!o.has("weigh")) o.put("weigh", new JSONArray());
        if (!o.has("level")) o.put("level", new JSONObject("{\"push\":2,\"pull\":0,\"legs\":0}"));
        if (!o.has("max")) o.put("max", new JSONObject("{\"push\":{\"2\":10},\"pull\":{\"0\":30},\"legs\":{\"0\":20}}"));
        if (!o.has("rest")) o.put("rest", 90);
        if (!o.getJSONObject("level").has("hams")) o.getJSONObject("level").put("hams", 0);
        if (!o.getJSONObject("max").has("hams")) o.getJSONObject("max").put("hams", new JSONObject("{\"0\":15}"));
        if (!o.getJSONObject("level").has("pike")) o.getJSONObject("level").put("pike", 0);
        if (!o.getJSONObject("max").has("pike")) o.getJSONObject("max").put("pike", new JSONObject("{\"0\":5}"));
        // The strength formula changed, so earlier scores are not comparable.
        if (o.optInt("sv") < 2) { o.remove("base"); o.remove("score"); o.put("sv", 2); }
        if (!o.getJSONObject("level").has("calf")) o.getJSONObject("level").put("calf", 0);
        if (!o.getJSONObject("max").has("calf")) o.getJSONObject("max").put("calf", new JSONObject("{\"0\":20}"));
        if (!o.getJSONObject("level").has("rear")) o.getJSONObject("level").put("rear", 0);
        if (!o.getJSONObject("max").has("rear")) o.getJSONObject("max").put("rear", new JSONObject("{\"0\":15}"));
        // The pull ladder lost its dead hang and flexed-arm hang steps.
        if (o.optInt("sv") < 3) {
            JSONObject lv = o.getJSONObject("level"), mx = o.getJSONObject("max");
            lv.put("pull", pullStep(lv.optInt("pull", 0)));
            JSONObject old = mx.optJSONObject("pull"), neu = new JSONObject();
            for (int l = 0; l < 20; l++) if (old != null && old.has(String.valueOf(l))) neu.put(String.valueOf(pullStep(l)), old.get(String.valueOf(l)));
            mx.put("pull", neu);
            o.put("sv", 3);
        }
        if (!o.has("walk")) o.put("walk", new JSONArray());
        if (!o.has("jump")) o.put("jump", new JSONArray());
        if (!o.has("base")) o.put("base", strength(o));
        return o;
    }

    static long gap(String a, String b) {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        try { Date x = f.parse(a), y = f.parse(b); return Math.round((y.getTime() - x.getTime()) / 864e5); }
        catch (ParseException e) { throw new IllegalArgumentException(e); }
    }
    static JSONObject entry(JSONObject s, String d) {
        JSONArray log = s.optJSONArray("log");
        for (int i = 0; i < log.length(); i++) if (log.optJSONObject(i).optString("d").equals(d)) return log.optJSONObject(i);
        return null;
    }

    /** Where the plan stands on day k: each logged day moves it past the next slot with that focus. */
    static int slot(JSONObject s, String k) {
        JSONArray log = s.optJSONArray("log");
        TreeMap<String, String> past = new TreeMap<String, String>();
        for (int i = 0; i < log.length(); i++) {
            JSONObject e = log.optJSONObject(i);
            if (e.optString("d").compareTo(k) < 0) past.put(e.optString("d"), e.optString("f"));
        }
        if (past.isEmpty()) return 0;
        int p = 0;
        for (String f : past.values()) p = (at(p, f) + 1) % CYCLE.length;
        for (long g = gap(past.lastKey(), k) - 1; g > 0 && CYCLE[p].equals("rest"); g--) p = (p + 1) % CYCLE.length;
        return p;
    }
    /** The first slot from p onwards holding f, or the slot before p when the cycle has none. */
    static int at(int p, String f) {
        for (int n = 0; n < CYCLE.length; n++) if (CYCLE[(p + n) % CYCLE.length].equals(f)) return (p + n) % CYCLE.length;
        return (p + CYCLE.length - 1) % CYCLE.length;
    }
    static String planned(JSONObject s, String k) { return CYCLE[slot(s, k)]; }

    static boolean deload(String d) { long g = gap(START, d); return g >= 0 && (g / 7 + 1) % 6 == 0; }
    static int goal(int sets, String d) { return deload(d) && sets > 1 ? (sets + 1) / 2 : sets; }
    /** One day as ordered blocks of sets: key and count. Jumps first, then the main lift (pikes take its last sets), then add-ons. */
    static java.util.List<Object[]> blocks(JSONObject s, String f, String d) {
        java.util.ArrayList<Object[]> b = new java.util.ArrayList<Object[]>();
        for (String x : pre(f)) b.add(new Object[]{x, goal(extraSets(x), d)});
        int main = goal(mainSets(s, f), d), g4 = goal(4, d);
        int base = goal(4, d), p3 = goal(3, d);
        if (f.equals("push") && s != null && s.optJSONObject("level").optInt("push", 0) == 5 && main - base - p3 >= 1) { b.add(new Object[]{"push", main - base - p3}); b.add(new Object[]{"base", base}); b.add(new Object[]{"pike", p3}); }
        else if (f.equals("push") && s != null && pikeOpen(s) && main > g4) { b.add(new Object[]{"push", main - g4}); b.add(new Object[]{"pike", g4}); }
        else b.add(new Object[]{f, main});
        for (String x : extras(f)) b.add(new Object[]{x, goal(extraSets(x), d)});
        return b;
    }
    static int total(JSONObject s, String f, String d) {
        int n = 0;
        for (Object[] b : blocks(s, f, d)) n += (Integer) b[1];
        return n;
    }
    /** A past day keeps the set count it was logged against, so moving up a step never rewrites history. */
    static int goalOf(JSONObject s, JSONObject e) { return e.has("g") ? e.optInt("g") : total(s, e.optString("f"), e.optString("d")); }
    static int mainOf(JSONObject s, JSONObject e) { return e.has("m") ? e.optInt("m") : goal(mainSets(s, e.optString("f")), e.optString("d")); }

    /** What the widget shows for day k. id is the day's focus; key is the work the next set belongs to. */
    static class Info {
        String k, id, key, pk, move, plan; // pk: whose max and ladder to show; plan: what is left, in order
        int pre, ix, burst; // burst: 1 finisher set, 2 extra set past the plan
        int level, max, target, rep, sets, goal, main, week;
        String due, advice, next, after;
        boolean ready;
        boolean hang, lift;
        JSONObject done;
    }

    static Info info(JSONObject s, String k) {
        Info i = new Info();
        i.k = k;
        i.done = entry(s, k);
        JSONObject pick = s.optJSONObject("pick");
        i.id = i.done != null ? i.done.optString("f") : pick != null && pick.optString("d").equals(k) ? pick.optString("f") : planned(s, k);
        i.sets = i.done == null ? 0 : i.done.optInt("s");
        i.main = goal(mainSets(s, i.id), k);
        i.goal = total(s, i.id, k);
        for (String x : pre(i.id)) i.pre += goal(extraSets(x), k);
        java.util.List<Object[]> bl = blocks(s, i.id, k);
        i.key = (String) bl.get(bl.size() - 1)[0];
        StringBuilder plan = new StringBuilder();
        int at = 0, left = 0;
        for (Object[] b : bl) {
            int n = (Integer) b[1];
            if (i.sets < at + n) {
                if (left == 0) { i.key = (String) b[0]; i.ix = i.sets - at; if (n > 1 && i.ix == n - 1 && moves(i.key.equals("base") ? "push" : i.key).length > 0 && !deload(k)) i.burst = 1; }
                plan.append(plan.length() > 0 ? " \u2192 " : "").append(word((String) b[0])).append(' ').append(at + n - Math.max(i.sets, at));
                left++;
            }
            at += n;
        }
        i.plan = left > 1 ? plan.toString() : "";
        // Past the plan, extra sets are burst sets on the day's main lift.
        if (i.goal > 0 && i.sets >= i.goal && moves(i.id).length > 0 && !deload(k)) { i.key = i.id; i.ix = 0; i.burst = 2; }
        String lk = i.key.equals("base") ? "push" : i.key;
        i.lift = moves(lk).length > 0;
        i.pk = i.lift ? lk : moves(i.id).length > 0 ? i.id : null;
        String on = i.pk == null ? i.key : i.pk;
        i.level = s.optJSONObject("level").optInt(on, 0);
        if (i.key.equals("base")) i.level = Math.max(0, i.level - 1);
        i.move = i.lift ? moves(lk)[i.level] : i.key.equals("plyo") ? PLYO[i.ix % 3][0] : i.key.equals("iso") ? ISO[i.ix % 2][0] : i.key.equals("court") ? "Shadows or a game" : i.key.equals("core") ? CORE[i.ix % 3][0]
                : i.key.equals("rdl") ? "Single-leg deadlift" : "Recover";
        JSONObject m = s.optJSONObject("max").optJSONObject(on);
        i.max = m == null ? 5 : m.optInt(String.valueOf(i.level), 5);
        i.hang = hold(on, i.level);
        i.target = i.hang ? Math.max(5, i.max - 5) : Math.max(1, i.max - 2);
        JSONObject r = s.optJSONObject("rep");
        i.rep = r != null && r.optString("d").equals(k) && r.optString("f").equals(i.key) && r.optInt("b") == i.burst ? r.optInt("n") : i.burst > 0 ? i.max : i.target;
        JSONArray log = s.optJSONArray("log");
        for (int n = 0; n < log.length(); n++) {
            JSONObject e = log.optJSONObject(n);
            long ago = gap(e.optString("d"), k);
            String f = e.optString("f");
            if (e.optInt("s") > 0 && ago >= 0 && ago < 7 && !f.equals("rest") && !f.equals("core")) i.week++;
        }
        int slot = slot(s, k);
        i.due = CYCLE[slot];
        i.after = CYCLE[(at(slot, i.id) + 1) % CYCLE.length];
        if (i.key.equals("base")) i.pk = null;
        if (i.pk != null) {
            String[] m2 = moves(i.pk);
            i.next = i.level + 1 < m2.length ? m2[i.level + 1] : null;
            int gate = gates(i.pk)[i.level];
            i.ready = i.next != null && i.max >= gate;
            JSONObject t = s.optJSONObject("tested");
            boolean retest = gap(t == null ? START : t.optString(i.pk, START), k) >= (i.pk.equals("pull") ? 7 : 14);
            i.advice = i.ready ? "Move up to " + i.next : retest ? "Retest your max today" : i.next == null ? "Top level. Add reps" : (gate - i.max) + (i.hang ? " s" : " reps") + " to " + i.next;
        } else i.advice = i.key.equals("base") ? "Plain push-ups for chest balance" : i.key.equals("court") ? "Keep the racquet light" : i.key.equals("core") ? "Stop before your hips sag"
                : i.key.equals("rdl") ? "Flat back, lower slowly" : "Recovery is when you build";
        if (i.burst > 0) i.advice = i.burst == 2 ? "Burst set: all out, +15 pts" : "Finisher: to failure, +5 pts";
        if (i.id.equals("legs") && i.sets == 0 && jumpDue(s, k)) i.advice = "Jump test due: log it in the app";
        return i;
    }

    static boolean jumpDue(JSONObject s, String k) {
        JSONArray all = s.optJSONArray("jump");
        for (int n = 0; all != null && n < all.length(); n++) { long ago = gap(all.optJSONObject(n).optString("d"), k); if (ago >= 0 && ago < 14) return false; }
        return true;
    }

    /** Points over the last seven days. They reward turning up; Strength ignores them. */
    static int points(JSONObject s, String k) {
        int sum = 0;
        JSONArray log = s.optJSONArray("log"), walk = s.optJSONArray("walk");
        for (int n = 0; n < log.length(); n++) {
            JSONObject e = log.optJSONObject(n);
            String d = e.optString("d"), f = e.optString("f");
            long ago = gap(d, k);
            if (ago < 0 || ago >= 7) continue;
            int sets = e.optInt("s");
            int core = f.equals("core") ? sets : f.equals("court") ? Math.max(0, sets - (e.has("m") ? e.optInt("m") : 1)) : 0;
            JSONArray bs = e.optJSONArray("b");
            for (int q = 0; bs != null && q < bs.length(); q++) sum += bs.optInt(q);
            sum += 10 * sets + 5 * core + (sets > 0 && sets >= goalOf(s, e) ? 20 : 0);
        }
        for (int n = 0; walk != null && n < walk.length(); n++) {
            JSONObject e = walk.optJSONObject(n);
            long ago = gap(e.optString("d"), k);
            if (ago >= 0 && ago < 7) sum += Math.min(50, (int) Math.round(10 * e.optDouble("km")));
        }
        return sum;
    }

    /** How hard badminton felt: 1 easy, 2 solid, 3 smashed it. */
    static void rate(JSONObject s, String k, int hard) throws JSONException {
        JSONObject e = entry(s, k);
        if (e != null) e.put("h", hard);
    }

    static void record(JSONObject s, String k) throws JSONException {
        JSONArray old = s.optJSONArray("score"), out = new JSONArray();
        for (int n = 0; old != null && n < old.length(); n++)
            if (!old.getJSONObject(n).optString("d").equals(k) && n >= old.length() - 59) out.put(old.get(n));
        s.put("score", out.put(new JSONObject().put("d", k).put("v", strength(s))));
    }

    /** Reps as shown: squats past the first step are per leg. */
    static String reps(Info i) {
        if (i.key.equals("plyo")) return PLYO[i.ix % 3][1];
        if (i.key.equals("iso")) return ISO[i.ix % 2][1];
        if (i.key.equals("core")) return CORE[i.ix % 3][1];
        if (!i.lift) return i.key.equals("court") ? "30-45 min" : i.key.equals("core") ? "30-45 s holds" : i.key.equals("rdl") ? "10 per leg" : "No sets today";
        boolean each = i.key.equals("legs") ? i.level > 1 : i.key.equals("hams") ? (i.level == 1 || i.level >= 5) : i.key.equals("calf") && i.level >= 1;
        return i.rep + (i.hang ? " s" : " reps") + (each ? "/leg" : "");
    }

    static void putMax(JSONObject s, Info i, int v) throws JSONException {
        JSONObject all = s.getJSONObject("max");
        if (!all.has(i.pk)) all.put(i.pk, new JSONObject());
        all.getJSONObject(i.pk).put(String.valueOf(i.level), v);
        if (!s.has("tested")) s.put("tested", new JSONObject());
        s.getJSONObject("tested").put(i.pk, i.k);
        record(s, i.k);
    }

    static void max(JSONObject s, String k, int sign) throws JSONException {
        Info i = info(s, k);
        if (i.pk == null) return;
        putMax(s, i, Math.max(1, Math.min(200, i.max + sign * (i.hang ? 5 : 1))));
        s.remove("rep");
    }

    static void up(JSONObject s, String k) throws JSONException {
        Info i = info(s, k);
        if (!i.ready) return;
        s.getJSONObject("level").put(i.pk, i.level + 1);
        record(s, k);
        s.remove("rep");
    }

    /** The focus waiting for a yes, or null. */
    static JSONObject asking(JSONObject s, String k) {
        JSONObject a = s.optJSONObject("ask");
        return a != null && a.optString("d").equals(k) && entry(s, k) == null ? a : null;
    }

    static void cycle(JSONObject s, String k) throws JSONException {
        Info i = info(s, k);
        if (i.done != null) return;
        int from = -1;
        String cur = s.optString("cur");
        String[] free = new String[FOCI.length - 1];
        for (int n = 0, m = 0; n < FOCI.length; n++) if (!FOCI[n].equals(i.id)) free[m++] = FOCI[n];
        for (int n = 0; n < free.length; n++) if (free[n].equals(cur)) from = n;
        pick(s, k, free[(from + 1) % free.length]);
    }

    /** Back to the planned focus is instant; anything else asks first. */
    static void pick(JSONObject s, String k, String f) throws JSONException {
        Info i = info(s, k);
        if (i.done != null || f.equals(i.id)) return;
        s.put("cur", f);
        if (f.equals(i.due)) { s.put("pick", new JSONObject().put("d", k).put("f", f)); s.remove("ask"); }
        else s.put("ask", new JSONObject().put("d", k).put("f", f));
    }

    static void sore(JSONObject s, String k) throws JSONException {
        Info i = info(s, k);
        if (i.done == null && !i.id.equals("rest")) s.put("ask", new JSONObject().put("d", k).put("f", "rest").put("sore", true));
    }

    static void answer(JSONObject s, String k, boolean yes) throws JSONException {
        JSONObject a = asking(s, k);
        if (yes && a != null) s.put("pick", new JSONObject().put("d", k).put("f", a.optString("f")));
        s.remove("ask");
    }

    /** One row for the Log tab, in the sheet's column order. Null when there is nothing to send. */
    static JSONArray row(JSONObject s, String k) throws JSONException {
        Info i = info(s, k);
        JSONObject w = null;
        JSONArray all = s.getJSONArray("weigh");
        for (int n = 0; n < all.length(); n++) if (all.getJSONObject(n).optString("d").equals(k)) w = all.getJSONObject(n);
        if (i.sets == 0 && w == null) return null;
        StringBuilder reps = new StringBuilder();
        int total = 0;
        JSONArray r = i.done == null ? null : i.done.optJSONArray("r");
        for (int n = 0; r != null && n < r.length(); n++) if (r.getInt(n) > 0) { reps.append(reps.length() > 0 ? " \u00B7 " : "").append(r.getInt(n)); total += r.getInt(n); }
        boolean lifted = i.sets > 0 && moves(i.id).length > 0;
        int level = s.getJSONObject("level").optInt(i.id, 0);
        JSONObject m = s.getJSONObject("max").optJSONObject(i.id);
        JSONArray row = new JSONArray().put(k).put(i.sets > 0 ? name(i.id).substring(2) : "Rest").put(lifted ? moves(i.id)[level] : "").put(i.sets)
                .put(reps.toString()).put(total > 0 ? (Object) total : "").put(lifted ? (Object) (m == null ? 5 : m.optInt(String.valueOf(level), 5)) : "").put(strength(s));
        row.put(w == null ? "" : w.get("kg")).put(w == null || w.isNull("fat") ? "" : w.get("fat"));
        int bursts = 0, bonus = 0;
        JSONArray q = i.done == null ? null : i.done.optJSONArray("q"), b = i.done == null ? null : i.done.optJSONArray("b");
        for (int n = 0; q != null && n < q.length(); n++) if (q.optString(n).endsWith("*") || q.optString(n).endsWith("+")) bursts++;
        for (int n = 0; b != null && n < b.length(); n++) bonus += b.optInt(n);
        row.put(i.sets > 0 ? (Object) bursts : "").put(i.sets > 0 ? (Object) bonus : "");
        return row;
    }

    /** Progress up one ladder, 0 to 100. A locked pike ladder counts as nothing. */
    static double ladder(JSONObject s, String f) {
        if (f.equals("pike") && !pikeOpen(s)) return 0;
        int l = s.optJSONObject("level").optInt(f, 0);
        JSONObject m = s.optJSONObject("max").optJSONObject(f);
        int max = m == null ? 5 : m.optInt(String.valueOf(l), 5);
        return (l + Math.min(1.0, (double) max / gates(f)[l])) / gates(f).length * 100;
    }

    /** The ladders behind each score, and the share of each. */
    static String[] ladders(String f) { return f.equals("push") ? new String[]{"push", "pike"} : f.equals("legs") ? new String[]{"legs", "hams"} : new String[]{f}; }
    static double share(String f) { return f.equals("push") ? 0.6 : f.equals("pike") ? 0.4 : f.equals("legs") || f.equals("hams") ? 0.5 : 1; }

    static double part(JSONObject s, String f) {
        double sum = 0;
        for (String x : ladders(f)) sum += share(x) * ladder(s, x);
        return sum;
    }

    /** The cheapest way to the next whole point, such as "8 push reps to 13". */
    static String milestone(JSONObject s) {
        double sum = 0;
        for (String f : LIFTS) sum += part(s, f);
        int now = (int) Math.round(sum / 3);
        double need = (now + 0.5) * 3 - sum;
        String best = null;
        int least = Integer.MAX_VALUE;
        for (String lift : LIFTS) for (String f : ladders(lift)) {
            if (f.equals("pike") && !pikeOpen(s)) continue;
            int l = s.optJSONObject("level").optInt(f, 0);
            JSONObject m = s.optJSONObject("max").optJSONObject(f);
            int max = m == null ? 5 : m.optInt(String.valueOf(l), 5), gate = gates(f)[l];
            int more = (int) Math.ceil(need / (share(f) * 100.0 / gates(f).length / gate) - 1e-9);
            if (more < 1) more = 1;
            if (max + more <= gate && more < least) {
                least = more;
                String word = f.equals("hams") ? "hamstring" : f;
                best = more + " " + word + (hold(f, l) ? " s" : more == 1 ? " rep" : " reps") + " to " + (now + 1);
            }
        }
        return best == null ? "Move up a step to gain points" : best;
    }

    /** Sessions done against six a week over the last 28 days, or -1 before there is anything to judge. */
    static int consistency(JSONObject s, String k) {
        long days = gap(START, k) + (entry(s, k) == null ? 0 : 1);
        if (days < 1) return -1;
        days = Math.min(28, days);
        double done = 0;
        JSONArray log = s.optJSONArray("log");
        for (int n = 0; n < log.length(); n++) {
            JSONObject e = log.optJSONObject(n);
            long ago = gap(e.optString("d"), k);
            String f = e.optString("f");
            if (ago < 0 || ago >= 28 || gap(START, e.optString("d")) < 0 || f.equals("rest") || f.equals("core")) continue;
            int goal = f.equals("court") ? (e.has("m") ? e.optInt("m") : 1) : goalOf(s, e);
            done += Math.min(1.0, (double) e.optInt("s") / goal);
        }
        return (int) Math.min(100, Math.round(done / Math.max(1.0, days * 6 / 7.0) * 100));
    }

    static int strength(JSONObject s) {
        double sum = 0;
        for (String f : LIFTS) sum += part(s, f);
        return (int) Math.round(sum / 3);
    }

    /** Logs one set. Returns what to celebrate: "set", "pb", "done", or null when there is nothing to log. */
    static String set(JSONObject s, String k) throws JSONException {
        Info i = info(s, k);
        if (i.goal == 0) return null;
        JSONObject e = i.done;
        if (e == null) {
            e = new JSONObject().put("d", k).put("f", i.id).put("s", 0).put("r", new JSONArray()).put("plyo", 0);
            s.getJSONArray("log").put(e);
        }
        e.put("s", e.optInt("s") + 1).put("g", i.goal).put("m", i.main);
        e.getJSONArray("r").put(i.lift ? i.rep : 0);
        boolean best = i.lift && !i.key.equals("base") && i.rep > i.max;
        if (best) putMax(s, i, i.rep);
        // Burst: finishers go to failure, extras are all out. Both pay bonus points.
        int over = i.burst > 0 && i.lift ? Math.min(20, Math.max(0, (int) Math.round((i.rep - i.target) / (i.hang ? 5.0 : 1.0)))) : 0;
        int bonus = i.burst > 0 ? (i.burst == 2 ? 15 : 5) + 2 * over + (best ? 25 : 0) : 0;
        if (!e.has("b")) e.put("b", new JSONArray());
        if (!e.has("q")) e.put("q", new JSONArray());
        e.getJSONArray("b").put(bonus);
        e.getJSONArray("q").put(i.key + (i.burst == 2 ? "+" : i.burst == 1 ? "*" : ""));
        record(s, k);
        // A combo only grows while each set follows the last one within the window.
        JSONObject last = s.optJSONObject("last");
        long now = System.currentTimeMillis();
        boolean linked = last != null && last.optString("d").equals(k) && now - last.optLong("at") <= s.optInt("window", 5) * 60000L;
        s.put("chain", linked ? s.optInt("chain") + 1 : 1);
        s.put("last", new JSONObject().put("d", k).put("at", now));
        return e.optInt("s") == i.goal ? "done" : best ? "pb" : "set";
    }

    static void undo(JSONObject s, String k) throws JSONException {
        JSONObject e = entry(s, k);
        if (e == null || e.optInt("s") == 0) return;
        e.put("s", e.optInt("s") - 1);
        s.put("chain", Math.max(0, s.optInt("chain") - 1));
        JSONArray r = e.optJSONArray("r"), keep = new JSONArray();
        for (int n = 0; r != null && n < r.length() - 1; n++) keep.put(r.get(n));
        e.put("r", keep);
        for (String name : new String[]{"b", "q"}) {
            JSONArray a = e.optJSONArray(name), k2 = new JSONArray();
            for (int n = 0; a != null && n < a.length() - 1; n++) k2.put(a.get(n));
            if (a != null) e.put(name, k2);
        }
        if (e.optInt("s") == 0 && e.optInt("plyo") == 0) {
            JSONArray log = s.getJSONArray("log"), left = new JSONArray();
            for (int n = 0; n < log.length(); n++) if (!log.getJSONObject(n).optString("d").equals(k)) left.put(log.get(n));
            s.put("log", left);
        }
    }

    static void rep(JSONObject s, String k, int sign) throws JSONException {
        Info i = info(s, k);
        if (!i.lift) return;
        int n = Math.max(1, Math.min(200, i.rep + sign * (i.hang ? 5 : 1)));
        s.put("rep", new JSONObject().put("d", k).put("f", i.key).put("b", i.burst).put("n", n));
    }
}
