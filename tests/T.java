package com.yogi.tracker;
import org.json.JSONObject;
public class T {
    public static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
    public static String day(int n) { java.util.Calendar c = java.util.Calendar.getInstance(); c.set(2026, 11, 17 + n); return new java.text.SimpleDateFormat("yyyy-MM-dd").format(c.getTime()); }
    public static void main(String[] a) throws Exception {
        String k = day(0);
        JSONObject s = Logic.parse(null);
        check(Logic.row(s, k) == null, "empty row");
        Logic.cycle(s, k); check(Logic.asking(s, k).optString("f").equals("pull"), "cycle asks"); Logic.answer(s, k, false);
        check(Logic.set(s, k).equals("set") && s.optInt("chain") == 1, "first");
        Logic.set(s, k); check(s.optInt("chain") == 2, "linked");
        s.getJSONObject("last").put("at", System.currentTimeMillis() - 6 * 60000); Logic.set(s, k); check(s.optInt("chain") == 1, "lapsed");
        Logic.undo(s, k); check(s.optInt("chain") == 0, "undo");
        // A whole cycle, every planned day done in full.
        s = Logic.parse(null);
        String seen = "";
        for (int d = 0; d < 14; d++) {
            Logic.Info i = Logic.info(s, day(d));
            seen += i.id + " ";
            int done = 0; String keys = "";
            for (int n = 0; n < i.goal; n++) { keys += Logic.info(s, day(d)).key + ","; String ev = Logic.set(s, day(d)); if ("done".equals(ev)) done++; }
            check(i.goal == 0 || done == 1, "done once " + i.id);
            if (d < 3) System.out.println(i.id + " " + i.goal + " " + keys);
        }
        check(seen.startsWith("push pull legs push pull court rest push pull legs push pull court rest"), seen);
        System.out.println("consistency " + Logic.consistency(s, day(13)) + " points " + Logic.points(s, day(13)));
        check(Logic.consistency(s, day(13)) == 100, "consistency");
        // Pikes swap in at the push-up step: same total, last four main sets.
        s = Logic.parse(null); s.getJSONObject("level").put("push", 4);
        String keys = ""; int goal = Logic.info(s, k).goal;
        for (int n = 0; n < goal; n++) { keys += Logic.info(s, k).key + ","; Logic.set(s, k); }
        System.out.println(keys);
        check(keys.equals("push,push,push,push,push,push,push,push,pike,pike,pike,pike,"), keys);
        { JSONObject b = Logic.parse(null); int pts0 = Logic.points(b, k);
          for (int n = 0; n < 11; n++) Logic.set(b, k);
          check(Logic.info(b, k).burst == 1, "finisher flagged"); check(Logic.info(b, k).rep == 10, "finisher defaults to max");
          Logic.set(b, k); check(Logic.points(b, k) - pts0 == 120 + 9 + 20, "points " + (Logic.points(b, k) - pts0));
          check(Logic.info(b, k).burst == 2 && Logic.info(b, k).key.equals("push"), "extra set is burst");
          Logic.set(b, k); check(Logic.points(b, k) - pts0 == 149 + 10 + 19, "burst points " + (Logic.points(b, k) - pts0));
          Logic.undo(b, k); check(Logic.points(b, k) - pts0 == 149, "undo removes bonus");
          JSONObject u = Logic.parse("{\"lv\":3,\"sv\":2,\"log\":[],\"weigh\":[],\"level\":{\"push\":2,\"pull\":4,\"legs\":0},\"max\":{\"push\":{\"2\":10},\"pull\":{\"4\":8,\"1\":30},\"legs\":{\"0\":20}}}");
          check(u.getJSONObject("level").getInt("pull") == 2 && u.getJSONObject("max").getJSONObject("pull").getInt("2") == 8 && u.getJSONObject("max").getJSONObject("pull").getInt("0") == 30, "pull remap " + u.getJSONObject("max"));
          JSONObject pl = Logic.parse(null); pl.put("pick", new JSONObject().put("d", k).put("f", "pull")); String ps = "";
          for (int n = 0; n < 12; n++) { ps += Logic.info(pl, k).key + ","; Logic.set(pl, k); }
          check(ps.equals("pull,pull,pull,pull,pull,pull,pull,pull,pull,rear,rear,rear,"), ps); System.out.println("burst ok"); }
        { JSONObject z = Logic.parse(null); z.getJSONObject("level").put("push", 5); String ks = ""; String kk = k;
          for (int n = 0; n < 12; n++) { ks += Logic.info(z, kk).key + ","; Logic.set(z, kk); }
          check(ks.equals("push,push,push,push,push,base,base,base,base,pike,pike,pike,"), ks);
          JSONObject y = Logic.parse(null); y.put("pick", new JSONObject().put("d", kk).put("f", "court")); String cs = "";
          for (int n = 0; n < 5; n++) { cs += Logic.info(y, kk).key + ","; Logic.set(y, kk); }
          check(cs.equals("court,core,core,core,core,"), cs); System.out.println("balance ok"); }
        System.out.println("strength " + Logic.strength(s) + " / " + Logic.milestone(s));
        System.out.println(Logic.row(s, day(0)));
        s = Logic.parse(null); check(Logic.info(s, k).key.equals("push"), "locked");
        System.out.println("strength " + Logic.strength(s) + " / " + Logic.milestone(s)); System.out.println("rules ok");
    }
}
