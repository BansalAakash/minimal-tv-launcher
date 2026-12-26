package com.roomremote.launcher;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.accessibility.AccessibilityEvent;

import java.util.Calendar;
import java.util.TimeZone;

/**
 * Restarts the TV by itself every few days, because the remote's off button only puts it to sleep and memory slowly
 * fills up. An app may not restart Android, but an accessibility service may open the power menu and press a button in
 * it. That needs the screen on for a moment, so it is done by day, and only when the TV has been asleep for a while.
 * It presses OK only once Android has said that "Restart" is the selected button. Needs Android 13.
 */
final class Restart {
    private static final long EVERY = 3 * 24 * 3600 * 1000L, ASLEEP = 30 * 60 * 1000L, RETRY = 6 * 3600 * 1000L;
    private static final int FROM = 11, TO = 17;                 // hours, India time
    private static final int MAX_MOVES = 8;
    private static final String TEST = "room_home_restart";      // adb shell settings put global room_home_restart now

    private final AccessibilityService s;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final SharedPreferences prefs;
    private long asleepSince = -1, lastTry = -RETRY;
    private boolean running;
    private int moves;
    private PowerManager.WakeLock light;

    Restart(AccessibilityService service) {
        s = service;
        prefs = s.getSharedPreferences("restart", Context.MODE_PRIVATE);
        asleepSince = power().isInteractive() ? -1 : SystemClock.elapsedRealtime();
    }

    private PowerManager power() { return (PowerManager) s.getSystemService(Context.POWER_SERVICE); }

    void screen(boolean on) { asleepSince = on ? -1 : SystemClock.elapsedRealtime(); }

    /** Called every couple of minutes. */
    void check() {
        if (running || Build.VERSION.SDK_INT < 33 || power().isInteractive() || asleepSince < 0) return;
        long now = SystemClock.elapsedRealtime();
        boolean test = "now".equals(Settings.Global.getString(s.getContentResolver(), TEST));
        if (test) Settings.Global.putString(s.getContentResolver(), TEST, null);
        else {
            int hour = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).get(Calendar.HOUR_OF_DAY);
            if (now < EVERY || now - asleepSince < ASLEEP || now - lastTry < RETRY || hour < FROM || hour >= TO) return;
        }
        lastTry = now;
        running = true;
        moves = 0;
        HomeWatcher.note("restart: the TV has been on for " + now / 3600000 + " h and is asleep, restarting it");
        light = power().newWakeLock(PowerManager.SCREEN_DIM_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP, "roomhome:restart");
        light.acquire(40000);
        listen(true);
        ui.postDelayed(new Runnable() { public void run() { s.performGlobalAction(AccessibilityService.GLOBAL_ACTION_POWER_DIALOG); } }, 3000);
        ui.postDelayed(nudge, 6000);
        ui.postDelayed(giveUp, 30000);
    }

    /** Which button is selected is only listened to while this runs. */
    private void listen(boolean on) {
        AccessibilityServiceInfo i = s.getServiceInfo();
        if (i == null) return;
        if (on) i.eventTypes |= AccessibilityEvent.TYPE_VIEW_FOCUSED; else i.eventTypes &= ~AccessibilityEvent.TYPE_VIEW_FOCUSED;
        s.setServiceInfo(i);
    }

    private static String label() {
        int id = Resources.getSystem().getIdentifier("global_action_restart", "string", "android");
        return id == 0 ? "Restart" : Resources.getSystem().getString(id);
    }

    /** A button was selected. */
    void focused(AccessibilityEvent e) {
        if (!running || e.getPackageName() == null || !"com.android.systemui".contentEquals(e.getPackageName())) return;
        final String said = (e.getText() + " " + e.getContentDescription()).toLowerCase();
        HomeWatcher.note("restart: selected " + said);
        ui.removeCallbacks(nudge);
        if (said.contains(label().toLowerCase())) {
            running = false;                                     // press once only
            ui.removeCallbacks(giveUp);
            prefs.edit().putLong("at", System.currentTimeMillis()).commit();
            HomeWatcher.note("restart: pressing it");
            ui.postDelayed(new Runnable() { public void run() { s.performGlobalAction(AccessibilityService.GLOBAL_ACTION_DPAD_CENTER); } }, 400);
            ui.postDelayed(new Runnable() { public void run() { end("it did not restart"); } }, 25000);
        } else ui.postDelayed(nudge, 700);
    }

    private final Runnable nudge = new Runnable() {
        public void run() {
            if (!running || ++moves > MAX_MOVES) return;
            s.performGlobalAction(moves <= MAX_MOVES / 2 ? AccessibilityService.GLOBAL_ACTION_DPAD_DOWN : AccessibilityService.GLOBAL_ACTION_DPAD_RIGHT);
            ui.postDelayed(this, 1500);                          // in case nothing answers
        }
    };

    private final Runnable giveUp = new Runnable() { public void run() { end("could not find the button"); } };

    /** It did not work: close the menu and go back to sleep. */
    private void end(String why) {
        HomeWatcher.note("restart: " + why);
        running = false;
        ui.removeCallbacks(nudge);
        listen(false);
        prefs.edit().remove("at").apply();
        s.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK);
        sleepSoon(1500);
    }

    private void sleepSoon(long ms) {
        ui.postDelayed(new Runnable() { public void run() {
            if (light != null && light.isHeld()) light.release();
            s.performGlobalAction(AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN);
        } }, ms);
    }

    /** The TV just started. If that was our doing, it was asleep before, so put it back to sleep. */
    void started() {
        long at = prefs.getLong("at", 0), ago = System.currentTimeMillis() - at;
        if (at == 0) return;
        prefs.edit().remove("at").apply();
        if (ago < 0 || ago > 10 * 60 * 1000) return;
        HomeWatcher.note("restart: done, going back to sleep");
        sleepSoon(15000);
    }
}
