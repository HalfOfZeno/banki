package com.yogi.tracker;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** A small box over the home screen for weight and body fat, without opening the app. */
public class WeighActivity extends Activity {
    private float d;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        d = getResources().getDisplayMetrics().density;
        int accent = 0xFF4DA3FF;
        try {
            JSONObject s = Logic.parse(TrackerWidget.prefs(this).getString("state", null));
            accent = TrackerWidget.color(Logic.info(s, TrackerWidget.today()).id);
        } catch (Exception e) {
            android.util.Log.e("tracker", "no accent", e);
        }
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(px(24), px(22), px(24), px(20));
        box.setBackground(shape(0xFF000000, 28, 0xFF3D3D3D));
        TextView title = label("Weigh in", 22, 0xFFFFFFFF);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        box.addView(title);
        box.addView(label(new SimpleDateFormat("EEE d MMM", Locale.US).format(new Date()), 13, 0xFF9E9E9E));
        final EditText kg = field(box, "Weight", "kg"), fat = field(box, "Body fat (optional)", "%");
        LinearLayout row = new LinearLayout(this);
        TextView cancel = button("Cancel", 0xFFFFFFFF, shape(0xFF000000, 99, 0xFF3D3D3D));
        TextView save = button("Save", 0xFF000000, shape(accent, 99, accent));
        row.addView(cancel, new LinearLayout.LayoutParams(0, px(46), 1));
        LinearLayout.LayoutParams right = new LinearLayout.LayoutParams(0, px(46), 1);
        right.leftMargin = px(10);
        row.addView(save, right);
        LinearLayout.LayoutParams below = new LinearLayout.LayoutParams(-1, -2);
        below.topMargin = px(22);
        box.addView(row, below);
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (store(kg.getText().toString(), fat.getText().toString())) finish();
            }
        });
        setContentView(box);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(getResources().getDisplayMetrics().widthPixels - px(40), -2);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        kg.requestFocus();
    }

    private int px(int dp) { return Math.round(dp * d); }

    private GradientDrawable shape(int fill, int radius, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(px(radius));
        g.setStroke(px(1), stroke);
        return g;
    }

    private TextView label(String text, int size, int color) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private TextView button(String text, int color, GradientDrawable back) {
        TextView t = label(text, 15, color);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        t.setBackground(back);
        return t;
    }

    private EditText field(LinearLayout box, String name, String unit) {
        TextView t = label(name + ", " + unit, 13, 0xFF9E9E9E);
        LinearLayout.LayoutParams above = new LinearLayout.LayoutParams(-1, -2);
        above.topMargin = px(16);
        above.bottomMargin = px(6);
        box.addView(t, above);
        EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        e.setTextSize(22);
        e.setTextColor(0xFFFFFFFF);
        e.setSingleLine(true);
        e.setBackground(shape(0xFF141414, 14, 0xFF2A2A2A));
        e.setPadding(px(14), px(10), px(14), px(10));
        box.addView(e, new LinearLayout.LayoutParams(-1, -2));
        return e;
    }

    private static double number(String s) {
        try { return Double.parseDouble(s.trim().replace(',', '.')); } catch (NumberFormatException e) { return 0; }
    }

    private boolean store(String kgText, String fatText) {
        double kg = number(kgText), fat = number(fatText);
        if (!(kg >= 30 && kg <= 250)) { Toast.makeText(this, "Enter a weight in kg", Toast.LENGTH_LONG).show(); return false; }
        try {
            JSONObject s = Logic.parse(TrackerWidget.prefs(this).getString("state", null));
            String k = TrackerWidget.today();
            JSONArray old = s.getJSONArray("weigh"), out = new JSONArray();
            for (int n = 0; n < old.length(); n++) if (!old.getJSONObject(n).optString("d").equals(k)) out.put(old.get(n));
            out.put(new JSONObject().put("d", k).put("kg", kg).put("fat", fat >= 3 && fat <= 70 ? (Object) fat : JSONObject.NULL));
            s.put("weigh", out);
            TrackerWidget.prefs(this).edit().putString("state", s.toString()).commit();
            TrackerWidget.refresh(this);
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
            return true;
        } catch (Exception e) {
            Toast.makeText(this, "Could not save that", Toast.LENGTH_LONG).show();
            return false;
        }
    }
}
