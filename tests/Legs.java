package com.yogi.tracker;
import org.json.JSONObject;
public class Legs { public static void main(String[] a) throws Exception {
  JSONObject z = Logic.parse(null); z.put("pick", new JSONObject().put("d", T.day(0)).put("f", "legs"));
  String k = T.day(0), ks = "", pl = "";
  for (int n = 0; n < 23; n++) { Logic.Info q = Logic.info(z, k); ks += q.key + ","; if (n == 0 || n == 1 || n == 12) pl += "[" + q.plan + " | " + q.move + " | " + Logic.reps(q) + "] "; Logic.set(z, k); }
  System.out.println(ks); System.out.println(pl);
  T.check(Logic.info(z, k).goal == 23 && ks.startsWith("plyo,plyo,plyo,plyo,plyo,plyo,legs,legs,legs,legs,legs,legs,hams,hams,hams,hams,hams,calf,calf,calf,calf,iso,iso"), ks);
  System.out.println("legs ok"); } }
