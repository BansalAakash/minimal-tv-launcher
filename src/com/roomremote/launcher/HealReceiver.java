package com.roomremote.launcher;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** The alarm's target: checks that the Home-key watcher is connected and puts it back if not. */
public class HealReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        final PendingResult r = goAsync();                 // stay alive until the check, and a repair if needed, are done
        Heal.ensure(c);
        HomeWatcher.tick();
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() { public void run() { r.finish(); } }, 5000);
    }
}
