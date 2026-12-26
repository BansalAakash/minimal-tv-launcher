package com.roomremote.launcher;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Is it raining, or very hot, outside right now? Asked of open-meteo.com (free, no key) at most every half hour while
 * the launcher is on screen. Only the city's coordinates are sent. Without an answer the calendar alone decides.
 */
final class Weather {
    static final int RAIN = 1, HOT = 2, CALM = 3;
    static int test;                          // one of the above to pretend, 0 for the real weather; `am start --ei sky N`
    private static final long EVERY = 30 * 60000L, STALE = 3 * 3600000L;
    private static long asked = -EVERY, answered = -STALE;
    private static int now;

    private Weather() {}

    /** RAIN, HOT, CALM, or 0 if not known. */
    static int now() {
        if (test > 0) return test;
        return SystemClock.elapsedRealtime() - answered < STALE ? now : 0;
    }

    static void refresh(final double lat, final double lon, final Runnable done) {
        if (SystemClock.elapsedRealtime() - asked < EVERY) return;
        asked = SystemClock.elapsedRealtime();
        new Thread(new Runnable() {
            public void run() {
                HttpURLConnection c = null;
                try {
                    c = (HttpURLConnection) new URL("https://api.open-meteo.com/v1/forecast?latitude=" + lat + "&longitude=" + lon
                            + "&current=temperature_2m,weather_code").openConnection();
                    c.setConnectTimeout(8000);
                    c.setReadTimeout(8000);
                    InputStream in = c.getInputStream();
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    byte[] buf = new byte[2048];
                    for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
                    JSONObject cur = new JSONObject(out.toString("UTF-8")).getJSONObject("current");
                    final int code = cur.getInt("weather_code");
                    final double temp = cur.getDouble("temperature_2m");
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        public void run() {
                            // WMO codes: 51 to 67 drizzle and rain, 80 to 82 showers, 95 and up thunderstorms
                            now = code >= 51 && code <= 67 || code >= 80 && code <= 82 || code >= 95 ? RAIN : temp >= 34 ? HOT : CALM;
                            answered = SystemClock.elapsedRealtime();
                            done.run();
                        }
                    });
                } catch (Exception e) {
                    asked = SystemClock.elapsedRealtime() - EVERY + 5 * 60000L;   // offline: try again in five minutes
                } finally {
                    if (c != null) c.disconnect();
                }
            }
        }).start();
    }
}
