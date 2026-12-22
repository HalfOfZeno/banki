package com.yogi.tracker; import org.json.*;
public class Mig { public static void main(String[] a) throws Exception { JSONArray x=new JSONArray(a[0]); for(int i=0;i<x.length();i++){JSONObject d=Logic.parse(x.getString(i));System.out.println(d.get("level")+" "+d.get("max"));} } }
