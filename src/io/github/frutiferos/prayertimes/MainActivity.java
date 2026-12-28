package io.github.frutiferos.prayertimes;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class MainActivity extends Activity {
    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    @Override protected void onCreate(Bundle b) { super.onCreate(b); }

    @Override protected void onResume() {
        super.onResume();
        draw();
        PrayerWidget.refresh(this);
    }

    private TextView text(String s, float size) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(Color.WHITE);
        t.setSingleLine(true);
        return t;
    }

    private TextView choice(String s, final boolean value) {
        boolean on = PrayerWidget.is24(this) == value;
        TextView t = text(s, 14);
        t.setTextColor(on ? Color.BLACK : Color.WHITE);
        t.setGravity(Gravity.CENTER);
        t.setMinHeight(dp(44));
        t.setMinWidth(dp(60));
        t.setPadding(dp(12), 0, dp(12), 0);
        GradientDrawable g = new GradientDrawable();
        g.setColor(on ? Color.WHITE : Color.BLACK);
        g.setStroke(dp(1), on ? Color.WHITE : 0xFF666666);
        g.setCornerRadius(dp(8));
        t.setBackground(g);
        t.setSelected(on);
        t.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                getSharedPreferences("settings", 0).edit().putBoolean("h24", value).commit();
                draw();
                PrayerWidget.refresh(MainActivity.this);
            }
        });
        return t;
    }

    private void pickCity() {
        new AlertDialog.Builder(this).setTitle("City").setSingleChoiceItems(Times.CITIES,
                Times.cityIndex(PrayerWidget.city(this)), new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface d, int i) {
                getSharedPreferences("settings", 0).edit().putString("city", Times.CITIES[i]).commit();
                d.dismiss();
                draw();
                PrayerWidget.refresh(MainActivity.this);
            }
        }).show();
    }

    private void draw() {
        Times.setCity(PrayerWidget.city(this));
        boolean land = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        long now = System.currentTimeMillis();
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(20), dp(24), dp(20));

        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        SimpleDateFormat f = new SimpleDateFormat("EEE d MMM", Locale.US);
        f.setTimeZone(TimeZone.getTimeZone("Asia/Riyadh"));
        head.addView(text(f.format(new Date(now)), 20), new LinearLayout.LayoutParams(0, -2, 1));
        head.addView(choice("24h", true));
        LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(-2, -2);
        gap.leftMargin = dp(6);
        head.addView(choice("AM/PM", false), gap);
        root.addView(head, new LinearLayout.LayoutParams(-1, -2));

        TextView city = text(PrayerWidget.city(this) + "  \u25BE", 16);
        city.setGravity(Gravity.CENTER_VERTICAL);
        city.setMinHeight(dp(44));
        city.setContentDescription("City: " + PrayerWidget.city(this) + ". Tap to change");
        city.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { pickCity(); }
        });
        root.addView(city, new LinearLayout.LayoutParams(-2, -2));

        LinearLayout body = new LinearLayout(this);
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(-1, 0, 1);
        bl.topMargin = dp(4);
        root.addView(body, bl);
        long[] t = Times.of(Times.day(now / 60000));
        int cols = land ? 2 : 1;
        for (int c = 0; c < cols; c++) {
            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(0, -1, 1);
            if (c > 0) cl.leftMargin = dp(40);
            body.addView(col, cl);
            for (int i = c * 8 / cols; i < (c + 1) * 8 / cols; i++) {
                View line = new View(this);
                line.setBackgroundColor(0xFF333333);
                col.addView(line, new LinearLayout.LayoutParams(-1, 1));
                LinearLayout row = new LinearLayout(this);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setMinimumHeight(dp(46));
                row.addView(text(Times.NAMES[i], 20), new LinearLayout.LayoutParams(0, -2, 1));
                row.addView(text(Times.clock(t[i], PrayerWidget.is24(this)), 20));
                col.addView(row, new LinearLayout.LayoutParams(-1, -2, 1));
            }
        }
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(Color.BLACK);
        sv.setFillViewport(true);
        sv.addView(root);
        setContentView(sv);
    }
}
