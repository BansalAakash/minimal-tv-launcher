package com.roomremote.launcher;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;

/**
 * Keeps the Home-key watcher switched on and actually connected. Android drops an accessibility service from its
 * list when the app is force-stopped, and marks it "crashed" (listed but not connected) if it dies; either way it
 * has to be switched off and on again. This does that (needs WRITE_SECURE_SETTINGS, granted once over adb), at app
 * start, after a restart or update, and every couple of minutes from an alarm, even when the launcher is not on screen.
 */
final class Heal {
    private Heal() {}

    /** True if Android has our service connected right now (not just listed as enabled). */
    static boolean bound(Context c) {
        try {
            AccessibilityManager am = (AccessibilityManager) c.getSystemService(Context.ACCESSIBILITY_SERVICE);
            for (AccessibilityServiceInfo i : am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)) {
                if (i.getId() != null && i.getId().startsWith(c.getPackageName() + "/")) return true;
            }
        } catch (Throwable ignored) { /* treat as not connected */ }
        return false;
    }

    private static final Handler ui = new Handler(Looper.getMainLooper());
    private static final long PAUSE = 1500, REPLY = 2500;
    private static long busyUntil;

    /** Check the watcher and repair it if needed. Safe to call from anywhere, as often as you like. */
    static void ensure(Context any) {
        final Context c = any.getApplicationContext();
        if (SystemClock.elapsedRealtime() < busyUntil) return;                 // one check or repair at a time
        try {
            String cur = Settings.Secure.getString(c.getContentResolver(), "enabled_accessibility_services");
            boolean listed = cur != null && cur.contains(c.getPackageName() + "/");
            if (!listed) { repair(c, "not in the enabled list, adding it back", false); return; }
            if (!bound(c)) { repair(c, "listed as enabled but not connected, reconnecting", true); return; }
            // Android can also call it connected while it hears nothing, so say something and see if it is heard.
            busyUntil = SystemClock.elapsedRealtime() + REPLY;
            final long asked = SystemClock.elapsedRealtime();
            AccessibilityEvent e = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_ANNOUNCEMENT);
            e.setPackageName(c.getPackageName());
            e.setClassName(HomeWatcher.PING);
            ((AccessibilityManager) c.getSystemService(Context.ACCESSIBILITY_SERVICE)).sendAccessibilityEvent(e);
            ui.postDelayed(new Runnable() {
                public void run() { if (HomeWatcher.heard < asked) repair(c, "connected but not hearing anything, reconnecting", true); }
            }, REPLY - 100);
        } catch (Exception e) { HomeWatcher.logTo(c, "heal: check failed " + e); }
    }

    /** Switch it off and on again, leaving any other services alone. */
    private static void repair(final Context c, String why, boolean offFirst) {
        try {
            HomeWatcher.logTo(c, "heal: " + why);
            busyUntil = SystemClock.elapsedRealtime() + PAUSE + 4000;          // and give it time to connect
            // Android needs to see it off for a moment; off and on at once goes unnoticed and leaves it marked as crashed.
            if (offFirst) Settings.Secure.putString(c.getContentResolver(), "enabled_accessibility_services", others(c));
            ui.postDelayed(new Runnable() { public void run() { on(c); } }, offFirst ? PAUSE : 0);
        } catch (Exception ignored) { /* permission not granted: nothing to do */ }
    }

    private static void on(Context c) {
        try {
            String me = c.getPackageName() + "/" + HomeWatcher.class.getName(), others = others(c);
            Settings.Secure.putString(c.getContentResolver(), "enabled_accessibility_services", others.isEmpty() ? me : others + ":" + me);
            Settings.Secure.putInt(c.getContentResolver(), "accessibility_enabled", 1);
        } catch (Exception ignored) { /* as above */ }
    }

    private static String others(Context c) {
        String cur = Settings.Secure.getString(c.getContentResolver(), "enabled_accessibility_services"), out = "";
        if (cur != null) for (String s : cur.split(":")) if (!s.isEmpty() && !s.startsWith(c.getPackageName() + "/")) out += (out.isEmpty() ? "" : ":") + s;
        return out;
    }

    /** A repeating alarm that re-runs ensure() every two minutes, whether or not the app is running. */
    static void schedule(Context c) {
        try {
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            PendingIntent pi = PendingIntent.getBroadcast(c, 1, new Intent(c, HealReceiver.class), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            am.setInexactRepeating(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() + 60000L, 120000L, pi);
        } catch (Throwable ignored) { /* best effort */ }
    }
}
