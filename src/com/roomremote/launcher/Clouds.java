package com.roomremote.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

import java.util.Random;

/** The clouds along the top: a pale, closed sky when it snows, a heavy one when it rains, a few when it is only humid. Drawn once. */
final class Clouds extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private int sky = Season.CLEAR;
    private boolean dark;

    Clouds(Context c) {
        super(c);
        setVisibility(View.GONE);
        setFocusable(false);
    }

    void set(int newSky, boolean darkNow) {
        setVisibility(newSky == Season.CLEAR ? View.GONE : View.VISIBLE);
        if (sky == newSky && dark == darkNow) return;
        sky = newSky;
        dark = darkNow;
        invalidate();
    }

    private void puff(Canvas c, float x, float y, float r, int color, int alpha) {
        int rgb = color & 0x00FFFFFF;
        p.setColor(0xFF000000);
        p.setShader(new RadialGradient(0, 0, r, new int[]{alpha << 24 | rgb, (int) (alpha * 0.75f) << 24 | rgb, rgb}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        c.save();
        c.translate(x, y);
        c.scale(1f, 0.42f);
        c.drawCircle(0, 0, r, p);
        c.restore();
    }

    @Override protected void onDraw(Canvas c) {
        if (sky == Season.CLEAR) return;
        float w = getWidth(), h = getHeight();
        boolean rain = sky == Season.RAIN, snow = sky == Season.SNOW;
        int body = rain ? (dark ? 0xFF1B282D : 0xFF6E8488) : snow ? (dark ? 0xFF262F3A : 0xFFB6C1CB) : (dark ? 0xFF223034 : 0xFFA9BDBE);
        int light = rain ? (dark ? 0xFF2C3D44 : 0xFF93A6A8) : snow ? (dark ? 0xFF36414E : 0xFFD3DBE2) : (dark ? 0xFF2F4045 : 0xFFCBD9D9);
        if (rain || snow) {                                                    // closed: no blue left at the top
            p.setColor(0xFF000000);
            p.setShader(new LinearGradient(0, 0, 0, h * 0.42f, 0xE0000000 | body & 0xFFFFFF, body & 0xFFFFFF, Shader.TileMode.CLAMP));
            c.drawRect(0, 0, w, h * 0.42f, p);
        }
        Random r = new Random(23);
        int n = rain || snow ? 16 : 7;
        for (int i = 0; i < n; i++) {                                          // each has a shaded belly and a lighter top
            float x = w * (i + r.nextFloat()) / n, y = h * (0.02f + 0.15f * r.nextFloat()), s = w * (0.09f + 0.08f * r.nextFloat());
            puff(c, x, y + s * 0.10f, s, body, rain ? 190 : 150);
            puff(c, x - s * 0.12f, y - s * 0.08f, s * 0.72f, light, rain ? 90 : 120);
        }
        p.setShader(null);
    }
}
