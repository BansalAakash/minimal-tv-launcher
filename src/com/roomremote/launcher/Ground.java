package com.roomremote.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

import java.util.Random;

/** The floor of the room: snow, meadow, sand, wet grass or fallen leaves, warmed by the lamp when it is lit. Drawn once per change. */
final class Ground extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final float lampX, dp;
    private int look = -1;
    private boolean dim, lit;

    Ground(Context c, float lampX) {
        super(c);
        this.lampX = lampX;
        dp = getResources().getDisplayMetrics().density;
        setLayerType(LAYER_TYPE_HARDWARE, null);
        setFocusable(false);
    }

    void set(int newLook, boolean dimNow, boolean lampLit) {
        if (look == newLook && dim == dimNow && lit == lampLit) return;
        look = newLook;
        dim = dimNow;
        lit = lampLit;
        invalidate();
    }

    @Override protected void onDraw(Canvas c) {
        if (look < 0) return;
        float w = getWidth(), h = getHeight();
        Path back = new Path();
        back.moveTo(0, h * 0.62f);
        back.cubicTo(w * 0.18f, h * 0.62f, w * 0.30f, h * 0.30f, w * 0.50f, h * 0.34f);
        back.cubicTo(w * 0.70f, h * 0.38f, w * 0.80f, h * 0.02f, w, h * 0.06f);
        back.lineTo(w, h); back.lineTo(0, h); back.close();
        p.setShader(new LinearGradient(0, 0, 0, h, Look.of(look, dim, Look.HILL), Look.of(look, dim, Look.HILL2), Shader.TileMode.CLAMP));
        c.drawPath(back, p);
        Path front = new Path();
        front.moveTo(0, h * 0.46f);
        front.cubicTo(w * 0.12f, h * 0.44f, w * 0.24f, h * 0.60f, w * 0.40f, h * 0.70f);
        front.cubicTo(w * 0.60f, h * 0.82f, w * 0.78f, h * 0.46f, w, h * 0.58f);
        front.lineTo(w, h); front.lineTo(0, h); front.close();
        p.setShader(new LinearGradient(0, h * 0.4f, 0, h, Look.of(look, dim, Look.FLOOR), Look.of(look, dim, Look.FLOOR2), Shader.TileMode.CLAMP));
        c.drawPath(front, p);
        p.setShader(null);
        c.save();
        c.clipPath(front);
        Random r = new Random(11);
        if (look == Look.SPRING) {
            int[] petals = {0xFFF4A7BD, 0xFFFFFFFF, 0xFFF7D56B};
            for (int i = 0; i < 46; i++) {
                float x = r.nextFloat() * w, y = h * (0.62f + r.nextFloat() * 0.36f), s = (1f + r.nextFloat()) * dp;
                p.setColor(fade(petals[i % 3]));
                for (int k = 0; k < 5; k++) c.drawCircle(x + s * 1.1f * (float) Math.cos(k * 1.257f), y + s * 1.1f * (float) Math.sin(k * 1.257f), s, p);
                p.setColor(fade(0xFFE79A2B));
                c.drawCircle(x, y, s * 0.6f, p);
            }
        } else if (look == Look.MONSOON) {
            float[][] pools = {{0.52f, 0.90f, 0.46f}};   // one long stream, for the paper boat
            for (float[] q : pools) {
                RectF o = new RectF(w * (q[0] - q[2]), h * (q[1] - 0.10f), w * (q[0] + q[2]), h * (q[1] + 0.10f));
                p.setShader(new LinearGradient(0, o.top, 0, o.bottom, dim ? 0xFF52707A : 0xFFC4DDE2, dim ? 0xFF2C454D : 0xFF86ABB4, Shader.TileMode.CLAMP));
                c.drawOval(o, p);
                p.setShader(null);
            }
        } else if (look == Look.AUTUMN) {
            for (int i = 0; i < 60; i++) {
                c.save();
                c.translate(r.nextFloat() * w, h * (0.6f + r.nextFloat() * 0.38f));
                c.scale(1f, 0.6f);
                c.rotate(r.nextFloat() * 360);
                TileTop.leaf(c, p, (4 + r.nextFloat() * 3) * dp, fade(Falling.LEAVES[r.nextInt(Falling.LEAVES.length)]));
                c.restore();
            }
        }
        p.setColor(0xFF000000);                                                // Android fades a gradient by the last colour's alpha
        if (lit && !dim) {                                                     // the pool of lamplight on the floor
            p.setShader(new RadialGradient(0, 0, h, 0xD0FFDFA0, 0x00FFDFA0, Shader.TileMode.CLAMP));
            c.translate(lampX, h * 0.8f);
            c.scale(4.5f, 0.8f);
            c.drawCircle(0, 0, h, p);
            p.setShader(null);
        }
        c.restore();
    }

    private int fade(int col) {
        if (!dim) return col;
        return 0xFF000000 | (int) ((col >> 16 & 255) * 0.5f) << 16 | (int) ((col >> 8 & 255) * 0.5f) << 8 | (int) ((col & 255) * 0.55f);
    }
}
