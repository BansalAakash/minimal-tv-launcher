package com.roomremote.launcher;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.LinearInterpolator;

import java.util.List;

/**
 * The season's little worker, who hops onto a few cards and tidies them: a penguin sweeps the snow off, a bee (a
 * firefly at night) brings flowers, a monkey pulls out awnings, a frog splashes the rainwater away, a squirrel sweeps up the leaves.
 * One small picture, drawn once per season and moved by the GPU.
 */
final class Helper extends View {
    private static final float HOP = 0.9f, WORK = 2.6f;   // seconds per card
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float dp;
    private final int[] a = new int[2];
    private int look = -1;
    private boolean night;
    private ValueAnimator anim;
    private final Beat beat = new Beat();
    private List<TileTop> jobs;

    Helper(Context c) {
        super(c);
        dp = getResources().getDisplayMetrics().density;
        setLayerType(LAYER_TYPE_HARDWARE, null);
        setVisibility(View.GONE);
        setFocusable(false);
    }

    /** Do these bring something to the card (flowers, shade), or take it away? */
    static boolean brings(int look) { return look == Look.SPRING || look == Look.SUMMER; }

    void start(int newLook, boolean nightNow, List<TileTop> tiles, long delay) {
        stop();
        if (tiles.isEmpty()) return;
        jobs = tiles;
        if (look != newLook || night != nightNow) { look = newLook; night = nightNow; invalidate(); }
        final float total = tiles.size() * (HOP + WORK) + HOP;
        anim = ValueAnimator.ofFloat(0f, total);
        anim.setStartDelay(delay);
        anim.setDuration((long) (total * 1000));
        anim.setInterpolator(new LinearInterpolator());
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(ValueAnimator v) {
                float t = (Float) v.getAnimatedValue();
                if (t >= total) { setVisibility(View.GONE); return; }
                if (beat.skip()) return;
                move(t);
                setVisibility(View.VISIBLE);
            }
        });
        anim.start();
    }

    void stop() {
        if (anim != null) { anim.removeAllUpdateListeners(); anim.cancel(); anim = null; }
        setVisibility(View.GONE);
    }

    /** Feet position on card i, u (0..1) along its top edge; before the first and after the last it is off screen. */
    private float[] spot(int i, float u) {
        android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
        if (i < 0) return new float[]{-40 * dp, dm.heightPixels * 0.35f};
        if (i >= jobs.size()) return new float[]{dm.widthPixels + 40 * dp, dm.heightPixels * 0.6f};
        TileTop t = jobs.get(i);
        t.getLocationOnScreen(a);
        return new float[]{a[0] + t.getWidth() * (0.06f + 0.88f * u), a[1] + 10 * dp};
    }

    private void move(float t) {
        int i = (int) (t / (HOP + WORK));
        float in = t - i * (HOP + WORK), x, y, rot;
        boolean flies = look == Look.SPRING;
        if (in < HOP) {                                                        // over to the next card
            float u = in / HOP;
            float[] s = spot(i - 1, 1f), e = spot(i, 0f);
            x = s[0] + (e[0] - s[0]) * u;
            y = s[1] + (e[1] - s[1]) * u - (flies ? 14 : 46) * dp * 4f * u * (1f - u);
            rot = flies ? 8f : 14f * (float) Math.cos(u * 3.14f) * -1f;
            setScaleX(e[0] < s[0] ? -1f : 1f);
        } else {                                                               // along the top of it, working
            float u = (in - HOP) / WORK;
            float[] s = spot(i, u);
            x = s[0];
            y = s[1];
            float beat = u * WORK * 9f;
            if (look == Look.MONSOON) { y -= 13 * dp * Math.abs((float) Math.sin(beat * 0.6f)); rot = 0f; }
            else if (flies) { y -= 7 * dp + 5 * dp * (float) Math.sin(beat); rot = 6f; }
            else { y -= 1.5f * dp * Math.abs((float) Math.sin(beat)); rot = 5f * (float) Math.sin(beat); }
            setScaleX(1f);
            float front = Math.min(1f, 0.06f + 0.88f * u + 0.07f);             // the broom is a little ahead
            if (u > 0.98f) front = 1f;
            TileTop job = jobs.get(i);
            if (brings(look)) job.show(0f, front); else job.show(front, 1f);
        }
        setPivotX(getWidth() / 2f);
        setPivotY(getHeight() * 0.96f);
        setTranslationX(x - getWidth() / 2f);
        setTranslationY(y - getHeight() * 0.96f);
        setRotation(rot);
    }

    private void oval(Canvas c, int col, float l, float t, float r, float b) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(col);
        c.drawOval(new RectF(l, t, r, b), p);
    }

    private void line(Canvas c, int col, float w, float... q) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setStrokeWidth(w);
        p.setColor(col);
        Path l = new Path();
        l.moveTo(q[0], q[1]);
        if (q.length == 6) l.quadTo(q[2], q[3], q[4], q[5]); else l.lineTo(q[2], q[3]);
        c.drawPath(l, p);
        p.setStyle(Paint.Style.FILL);
    }

    private void shape(Canvas c, int col, float... q) {
        Path s = new Path();
        s.moveTo(q[0], q[1]);
        for (int i = 2; i < q.length; i += 2) s.lineTo(q[i], q[i + 1]);
        s.close();
        p.setStyle(Paint.Style.FILL);
        p.setColor(col);
        c.drawPath(s, p);
    }

    private void eye(Canvas c, float x, float y, float s) {
        oval(c, 0xFF14181D, x - s, y - s, x + s, y + s);
        oval(c, 0xFFFFFFFF, x, y - s * 0.7f, x + s * 0.6f, y - s * 0.1f);
    }

    private void broom(Canvas c, float x, float y) {
        line(c, 0xFF8A6238, 3f, x, y, 84, 82);
        shape(c, 0xFFE2B552, 79, 78, 88, 77, 98, 95, 78, 96);
        line(c, 0xFFC8453B, 2.5f, 79, 80, 89, 78);
    }

    /** All in a 100 x 100 space, facing right, feet at y = 96. */
    @Override protected void onDraw(Canvas c) {
        c.scale(getWidth() / 100f, getHeight() / 100f);
        switch (look) {
            case Look.WINTER:                                                  // penguin with a broom and a scarf
                oval(c, 0xFFF0A02E, 26, 89, 46, 97);
                oval(c, 0xFFF0A02E, 46, 89, 66, 97);
                oval(c, 0xFF4A5D75, 20, 34, 68, 94);
                oval(c, 0xFFF5F8FB, 32, 46, 66, 92);
                oval(c, 0xFF4A5D75, 24, 12, 66, 52);
                oval(c, 0xFFF5F8FB, 40, 22, 65, 49);
                eye(c, 53, 32, 3.4f);
                shape(c, 0xFFF0A02E, 60, 35, 76, 39, 60, 43);
                line(c, 0xFFC8453B, 7f, 30, 50, 46, 57, 62, 50);
                line(c, 0xFFC8453B, 6f, 33, 52, 25, 66);
                broom(c, 56, 48);
                line(c, 0xFF4A5D75, 8f, 40, 60, 54, 68, 68, 62);
                break;
            case Look.SPRING:                                                  // bee with a flower; after dark, a firefly
                if (night) {
                    p.setStyle(Paint.Style.FILL);
                    p.setColor(0xFF000000);
                    p.setShader(new android.graphics.RadialGradient(26, 68, 26, new int[]{0xFFFFF3A0, 0x99E9F56A, 0x00E9F56A}, null, android.graphics.Shader.TileMode.CLAMP));
                    c.drawCircle(26, 68, 26, p);
                    p.setShader(null);
                    oval(c, 0x99DDE8EE, 30, 26, 56, 60);
                    oval(c, 0xFF5A4636, 30, 52, 76, 80);
                    oval(c, 0xFFF6F08A, 18, 56, 42, 80);
                    oval(c, 0xFF7A4B3A, 62, 50, 86, 76);
                    oval(c, 0xFFFFFFFF, 71, 55, 81, 65);
                    eye(c, 77, 60, 2.6f);
                    line(c, 0xFF7A4B3A, 2f, 74, 51, 78, 41, 85, 41);
                    break;
                }
                oval(c, 0xB8E8F4FA, 22, 22, 50, 58);
                oval(c, 0xB8E8F4FA, 38, 16, 64, 56);
                Path body = new Path();
                body.addOval(new RectF(18, 46, 74, 86), Path.Direction.CW);
                c.save();
                c.clipPath(body);
                c.drawColor(0xFFF6C23E);
                p.setColor(0xFF2E2620);
                c.drawRect(28, 40, 36, 90, p);
                c.drawRect(44, 40, 52, 90, p);
                c.restore();
                oval(c, 0xFF2E2620, 60, 48, 86, 76);
                oval(c, 0xFFFFFFFF, 72, 55, 81, 65);
                eye(c, 77.5f, 60, 2.6f);
                line(c, 0xFF2E2620, 2f, 74, 50, 78, 40, 84, 40);
                for (int i = 0; i < 5; i++) { oval(c, 0xFFF4A7BD, 77, 74, 85, 82); c.rotate(72, 81, 84); }
                oval(c, 0xFFF0B23C, 78, 81, 84, 87);
                break;
            case Look.SUMMER:                                                  // monkey in sunglasses
                line(c, 0xFF7A5230, 5f, 26, 82, 2, 84, 8, 50);
                line(c, 0xFF7A5230, 8f, 36, 80, 34, 93);
                line(c, 0xFF7A5230, 8f, 54, 80, 58, 93);
                oval(c, 0xFF7A5230, 24, 46, 66, 90);
                oval(c, 0xFFE3BC90, 36, 54, 63, 86);
                oval(c, 0xFFE3BC90, 16, 22, 32, 40);
                oval(c, 0xFF7A5230, 22, 10, 68, 54);
                oval(c, 0xFFE3BC90, 34, 20, 68, 52);
                if (night) {                                                   // no need for them after dark
                    eye(c, 46, 32, 3.4f);
                    eye(c, 60, 32, 3.4f);
                } else {
                    p.setColor(0xFF1B1D22);
                    c.drawRoundRect(new RectF(38, 26, 51, 36), 4, 4, p);
                    c.drawRoundRect(new RectF(54, 26, 67, 36), 4, 4, p);
                    line(c, 0xFF1B1D22, 2f, 26, 28, 66, 29);
                }
                line(c, 0xFF6B3F26, 2f, 46, 43, 54, 48, 62, 42);
                line(c, 0xFF7A5230, 7f, 54, 60, 72, 66, 84, 84);
                line(c, 0xFF7A5230, 7f, 40, 60, 58, 78, 80, 86);
                break;
            case Look.MONSOON:                                                 // frog under a leaf umbrella
                line(c, 0xFF4F7F3A, 3f, 62, 74, 60, 40, 48, 12);
                p.setColor(0xFF6FA84E);
                Path leaf = new Path();
                leaf.moveTo(4, 30); leaf.quadTo(40, -14, 92, 24); leaf.quadTo(50, 14, 4, 30);
                c.drawPath(leaf, p);
                oval(c, 0xFF4E9A46, 8, 74, 44, 97);
                oval(c, 0xFF5FB054, 16, 54, 78, 95);
                oval(c, 0xFFE4F0C4, 36, 70, 76, 94);
                oval(c, 0xFF5FB054, 36, 44, 56, 64);
                oval(c, 0xFF5FB054, 58, 44, 78, 64);
                oval(c, 0xFFFFFFFF, 40, 47, 54, 61);
                oval(c, 0xFFFFFFFF, 61, 47, 75, 61);
                eye(c, 49, 54, 3.4f);
                eye(c, 70, 54, 3.4f);
                line(c, 0xFF2F6B33, 2.2f, 46, 70, 60, 79, 76, 68);
                line(c, 0xFF4E9A46, 6f, 66, 84, 72, 94);
                break;
            default:                                                           // squirrel with a broom
                Path tail = new Path();
                tail.moveTo(34, 92); tail.cubicTo(-14, 90, -4, 22, 24, 26); tail.cubicTo(44, 30, 22, 50, 28, 62); tail.cubicTo(30, 74, 40, 80, 34, 92);
                p.setColor(0xFFC46A32);
                c.drawPath(tail, p);
                oval(c, 0xFFA95526, 30, 88, 60, 97);
                oval(c, 0xFFB95F2B, 28, 48, 64, 95);
                oval(c, 0xFFF3DDBB, 42, 56, 63, 91);
                shape(c, 0xFFB95F2B, 38, 26, 42, 8, 52, 22);
                oval(c, 0xFFB95F2B, 34, 18, 74, 54);
                oval(c, 0xFFF3DDBB, 54, 36, 74, 53);
                eye(c, 58, 33, 3.4f);
                oval(c, 0xFF3A241A, 70, 37, 77, 43);
                broom(c, 56, 54);
                line(c, 0xFFA95526, 7f, 44, 62, 56, 72, 68, 65);
        }
    }
}
