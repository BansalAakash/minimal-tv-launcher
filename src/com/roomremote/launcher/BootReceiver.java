package com.roomremote.launcher;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** After a restart or an app update, make sure the Home-key watcher is on. */
public class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        final PendingResult r = goAsync();                 // as in HealReceiver
        Heal.ensure(c);
        Heal.schedule(c);
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() { public void run() { r.finish(); } }, 5000);
    }
}
