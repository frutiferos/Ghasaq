package io.github.frutiferos.prayertimes;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.TypedValue;
import android.widget.RemoteViews;

public class PrayerWidget extends AppWidgetProvider {
    private static final String TICK = "io.github.frutiferos.prayertimes.TICK";

    static boolean is24(Context c) {
        return c.getSharedPreferences("settings", 0).getBoolean("h24", true);
    }

    static String city(Context c) {
        return c.getSharedPreferences("settings", 0).getString("city", Times.DEFAULT_CITY);
    }

    @Override public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        if (!AppWidgetManager.ACTION_APPWIDGET_DELETED.equals(i.getAction())) refresh(c);
    }

    @Override public void onDisabled(Context c) {
        ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).cancel(tick(c));
    }

    private static PendingIntent tick(Context c) {
        return PendingIntent.getBroadcast(c, 0, new Intent(c, PrayerWidget.class).setAction(TICK),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void refresh(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] black = m.getAppWidgetIds(new ComponentName(c, PrayerWidget.class));
        int[] clear = m.getAppWidgetIds(new ComponentName(c, ClearWidget.class));
        if (black.length + clear.length == 0) return;
        long now = System.currentTimeMillis();
        // RTC, not RTC_WAKEUP: never wakes a sleeping phone, runs as soon as it is awake.
        ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE))
                .setExact(AlarmManager.RTC, (now / 60000 + 1) * 60000 + 50, tick(c));
        Times.setCity(city(c));
        Times.State s = Times.state(now / 60000);
        String top = s.name + " " + Times.clock(s.time, is24(c));
        PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        boolean land = c.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        for (int n = 0; n < black.length + clear.length; n++) {
            boolean isClear = n >= black.length;
            int id = isClear ? clear[n - black.length] : black[n];
            Bundle o = m.getAppWidgetOptions(id);
            int w = o.getInt(land ? AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH : AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH);
            int h = o.getInt(land ? AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT : AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT);
            if (w <= 0) w = 110;
            if (h <= 0) h = 50;
            // Fixed character counts keep the text size steady as the words change.
            float small = Math.min(w * .92f / 9.6f, h * .26f), big = Math.min(w * .92f / 3.1f, h * .52f);
            small = Math.min(small, big * .6f);
            RemoteViews v = new RemoteViews(c.getPackageName(), isClear ? R.layout.widget_clear : R.layout.widget);
            v.setTextViewText(R.id.top, top);
            v.setTextViewText(R.id.big, s.big);
            v.setTextViewTextSize(R.id.top, TypedValue.COMPLEX_UNIT_DIP, small);
            v.setTextViewTextSize(R.id.big, TypedValue.COMPLEX_UNIT_DIP, big);
            if (isClear) {
                // Only the text reacts to taps, not the see-through area around it.
                v.setOnClickPendingIntent(R.id.top, open);
                v.setOnClickPendingIntent(R.id.big, open);
            } else {
                v.setOnClickPendingIntent(R.id.root, open);
            }
            m.updateAppWidget(id, v);
        }
    }
}
