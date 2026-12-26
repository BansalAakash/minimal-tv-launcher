package com.roomremote.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

import java.util.Random;

/**
 * What the season leaves along the top of a card: snow, flowers, an awning, rainwater or leaves. Drawn once; the season's
 * helper clears it (or makes it appear) by moving only the visible part, which costs no drawing.
 */
final class TileTop extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float corner, edge, dp;    // edge: where the card's own top edge runs through this view
    private final int seed;
    final boolean small;                     // on a corner button
    private int look;
    private boolean dim;
    private float from = 0f, to = 1f;        // the part that shows

    TileTop(Context c, float cornerPx, float edgePx, int seed, boolean small) {
        super(c);
        dp = getResources().getDisplayMetrics().density;
        corner = cornerPx;
        edge = edgePx;
        this.seed = seed;
        this.small = small;
        setLayerType(LAYER_TYPE_HARDWARE, null);
        setFocusable(false);
    }

    void set(int newLook, boolean dimNow) {
        if (look == newLook && dim == dimNow) return;
        look = newLook;
        dim = dimNow;
        invalidate();
    }

    /** Show only this part of the width, as fractions. */
    void show(float a, float b) {
        from = a; to = b;
        boolean any = b - a > 0.01f && !(small && look == Look.SUMMER);
        setVisibility(any ? VISIBLE : INVISIBLE);
        if (any) setClipBounds(a <= 0f && b >= 1f ? null : new Rect((int) (getWidth() * a), 0, (int) (getWidth() * b), getHeight()));
    }

    boolean empty() { return to - from <= 0.01f; }

    private int shade(int col) {             // duller in the dim theme
        if (!dim) return col;
        return (col & 0xFF000000) | (int) ((col >> 16 & 255) * 0.62f) << 16 | (int) ((col >> 8 & 255) * 0.64f) << 8 | (int) ((col & 255) * 0.70f);
    }

    @Override protected void onDraw(Canvas c) {
        Random r = new Random(seed * 7919L + 17L);
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        switch (look) {
            case Look.WINTER: lumps(c, r, 0xFFFFFFFF, 0xFFC9D8E6, small ? 5 * dp : 8 * dp, small ? 5 * dp : 9 * dp); break;
            case Look.SPRING: flowers(c, r); break;
            case Look.SUMMER: awning(c); break;
            case Look.MONSOON: water(c, r); break;
            default: leaves(c, r);
        }
    }

    /** Snow: soft humps on top and an uneven edge hanging over the card. */
    private void lumps(Canvas c, Random r, int top, int bottom, float up, float down) {
        float w = getWidth(), x0 = corner * 0.42f, x1 = w - x0, low = edge + corner * 0.2f;   // tucks around the rounded corners
        int n = Math.max(3, Math.round((x1 - x0) / (up * 3.6f)));
        float step = (x1 - x0) / n, x = x0 + step * 0.5f, y = edge - up * 0.75f;
        Path s = new Path();
        s.moveTo(x0, low);
        s.quadTo(x0 + step * 0.1f, y, x, y);
        for (int i = 1; i < n; i++) {
            float nx = x0 + step * (i + 0.5f), ny = edge - up * (0.6f + r.nextFloat() * 0.4f);
            s.cubicTo(x + step * 0.5f, y, nx - step * 0.5f, ny, nx, ny);
            x = nx; y = ny;
        }
        s.quadTo(x1 - step * 0.1f, y, x1, low);
        for (int i = n; i > 0; i--) {
            float a = x0 + step * i, b = a - step, hang = edge + down * (0.2f + r.nextFloat() * 0.8f);
            s.cubicTo(a - step * 0.25f, hang, b + step * 0.25f, hang, b, i == 1 ? low : edge + down * 0.12f);
        }
        s.close();
        p.setShader(new LinearGradient(0, edge - up, 0, edge + down, shade(top), shade(bottom), Shader.TileMode.CLAMP));
        c.drawPath(s, p);
        p.setShader(null);
    }

    private void flowers(Canvas c, Random r) {
        int[] petals = {0xFFF4A7BD, 0xFFFFFFFF, 0xFFF7D56B, 0xFFC9A5E0};
        float w = getWidth(), gap = 13 * dp;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(2 * dp);
        p.setColor(shade(0xFF5F8A4A));
        Path vine = new Path();
        vine.moveTo(corner * 0.4f, edge + corner * 0.2f);
        vine.quadTo(corner * 0.6f, edge, corner * 1.1f, edge);
        for (float x = corner * 1.1f; x < w - corner * 1.2f; x += gap) vine.quadTo(x + gap * 0.5f, edge + (r.nextFloat() * 8 - 3) * dp, x + gap, edge);
        c.drawPath(vine, p);
        p.setStyle(Paint.Style.FILL);
        for (float x = corner * 0.8f; x < w - corner * 0.6f; x += gap * (0.75f + r.nextFloat() * 0.5f)) {
            float y = edge + (r.nextFloat() * 5 - 2) * dp, s = (small ? 1.7f : 2.3f + r.nextFloat() * 1.1f) * dp;
            c.save();
            c.rotate(r.nextFloat() * 90 - 45, x, y);
            p.setColor(shade(0xFF7BA65E));
            c.drawOval(new RectF(x + s, y - s * 0.7f, x + s * 4f, y + s * 0.7f), p);   // a leaf
            if (r.nextInt(5) > 0) {
                p.setColor(shade(petals[r.nextInt(petals.length)]));
                for (int i = 0; i < 5; i++) { c.drawCircle(x, y - s * 1.15f, s, p); c.rotate(72, x, y); }
                p.setColor(shade(0xFFF0B23C));
                c.drawCircle(x, y, s * 0.7f, p);
            }
            c.restore();
        }
    }

    /** A striped shop awning. */
    private void awning(Canvas c) {
        float w = getWidth(), x0 = 5 * dp, x1 = w - x0, top = edge - 5 * dp, drop = edge + 13 * dp;
        int n = 13;
        float step = (x1 - x0) / n;
        for (int i = 0; i < n; i++) {
            p.setColor(shade(i % 2 == 0 ? 0xFFE0653F : 0xFFFBEFD8));
            float a = x0 + step * i;
            c.drawRect(a, top, a + step + 0.5f, drop, p);
            c.drawArc(new RectF(a, drop - step * 0.4f, a + step, drop + step * 0.4f), 0, 180, true, p);
        }
        p.setShader(new LinearGradient(0, top, 0, drop, 0x33FFFFFF, 0x33401A08, Shader.TileMode.CLAMP));
        c.drawRect(x0, top, x1, drop, p);
        p.setShader(null);
        p.setColor(shade(0xFF8A4A2C));
        c.drawRoundRect(new RectF(x0 - 2 * dp, top - 2 * dp, x1 + 2 * dp, top + dp), dp, dp, p);
    }

    /** Rainwater: a thin sheet along the edge, with drops running down. */
    private void water(Canvas c, Random r) {
        int blue = dim ? 0xB07FA9B8 : 0xD0DDF1F5;
        lumps(c, r, blue, dim ? 0x906C97A8 : 0xB09CC5D2, 2.5f * dp, 3 * dp);
        for (float x = corner; x < getWidth() - corner; x += (14 + r.nextInt(18)) * dp) {
            float len = (4 + r.nextFloat() * (small ? 4 : 11)) * dp, s = (1.3f + r.nextFloat()) * dp, y = edge + len;
            Path d = new Path();
            d.moveTo(x, edge + dp);
            d.quadTo(x + s * 0.4f, y - s, x + s, y);
            d.arcTo(new RectF(x - s, y - s, x + s, y + s), 0, 180);
            d.quadTo(x - s * 0.4f, y - s, x, edge + dp);
            p.setColor(blue);
            c.drawPath(d, p);
        }
    }

    private void leaves(Canvas c, Random r) {
        for (float x = corner * 0.7f; x < getWidth() - corner * 0.7f; x += (small ? 6 : 7) * dp * (0.6f + r.nextFloat())) {
            float s = (small ? 5 : 6 + r.nextFloat() * 3) * dp;
            c.save();
            c.translate(x, edge - (r.nextFloat() * 4 - 1) * dp);
            c.rotate(r.nextFloat() * 70 - 35 + (r.nextBoolean() ? 180 : 0));
            leaf(c, p, s, shade(Falling.LEAVES[r.nextInt(Falling.LEAVES.length)]));
            c.restore();
        }
    }

    /** One leaf of length 2s, centred. */
    static void leaf(Canvas c, Paint p, float s, int color) {
        Path l = new Path();
        l.moveTo(-s, 0);
        l.quadTo(-s * 0.1f, -s * 0.85f, s, 0);
        l.quadTo(-s * 0.1f, s * 0.85f, -s, 0);
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        c.drawPath(l, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(s * 0.09f);
        p.setColor(0x55301808);
        c.drawLine(-s * 1.25f, 0, s * 0.7f, 0, p);
        p.setStyle(Paint.Style.FILL);
    }
}
