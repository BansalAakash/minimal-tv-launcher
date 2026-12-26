package com.roomremote.launcher;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.util.Random;

/**
 * What is in the air while the home screen is showing: snow, petals, rain, leaves, or golden specks in the heat. A
 * handful of tiny pictures (two shared bitmaps) that only ever move; nothing is redrawn, at about 30 steps a second.
 * It stops as soon as another app opens.
 */
final class Falling extends FrameLayout {
    static final int[] LEAVES = {0xFFD9772F, 0xFFC2502E, 0xFFE3AC3F, 0xFF9A5B2E, 0xFFB98A2F};
    private static final int COUNT = 30;
    private static final float FADE = 2.5f;           // seconds to fade in

    private static final class Bit extends ImageView {
        float x, y, speed, sway, phase, alpha, spin, tumble;
        Bit(Context c) { super(c); }
        @Override public boolean hasOverlappingRendering() { return false; }   // opacity without an offscreen pass
    }

    private final Bit[] bits = new Bit[COUNT];
    private final float dp;
    private int look = -1;
    private ValueAnimator anim;
    private long since;
    private final Beat beat = new Beat();

    Falling(Context c) {
        super(c);
        dp = getResources().getDisplayMetrics().density;
        setVisibility(View.GONE);
        setFocusable(false);
        for (int i = 0; i < COUNT; i++) {
            bits[i] = new Bit(c);
            addView(bits[i], new FrameLayout.LayoutParams(1, 1));
        }
    }

    private void prepare(int newLook) {
        if (look == newLook) return;
        look = newLook;
        Bitmap a, b;
        switch (look) {
            case Look.WINTER: a = soft(0xFFFFFF); b = star(); break;
            case Look.SPRING: a = petal(0xFFF6B3C6); b = petal(0xFFFFE9EF); break;
            case Look.SUMMER: a = soft(0xFFD98A); b = a; break;
            case Look.MONSOON: a = drop(); b = a; break;
            default: a = leaf(LEAVES[0]); b = leaf(LEAVES[2]);
        }
        Random r = new Random(4);
        for (int i = 0; i < COUNT; i++) {
            Bit f = bits[i];
            boolean second = look == Look.WINTER ? i % 6 == 0 : i % 2 == 0;
            float near = r.nextFloat();                                        // near ones are bigger, faster and brighter
            f.setImageBitmap(second ? b : a);
            f.x = (i + r.nextFloat()) / COUNT;
            f.y = r.nextFloat();
            f.phase = r.nextFloat() * 6.28f;
            f.alpha = 0.45f + 0.5f * near;
            f.sway = (6 + 12 * r.nextFloat()) * dp;
            f.speed = (28 + 34 * near) * dp;
            f.spin = f.tumble = 0f;
            float w, h;
            if (look == Look.WINTER) {
                w = h = second ? 11 + 6 * near : 4 + 7 * near;
                if (second) f.spin = r.nextBoolean() ? 18f : -18f;
            } else if (look == Look.MONSOON) {
                w = 2; h = 16 + 12 * near;
                f.speed = (420 + 160 * near) * dp;
                f.sway = 0;
                f.alpha *= 0.75f;
            } else if (look == Look.SUMMER) {
                w = h = 3 + 4 * near;
                f.speed = -(6 + 8 * near) * dp;                                // these drift up
            } else {
                w = h = look == Look.SPRING ? 8 + 4 * near : 12 + 6 * near;
                f.spin = (r.nextBoolean() ? 1 : -1) * (30 + 50 * r.nextFloat());
                f.tumble = 1.5f + r.nextFloat();
                f.sway *= 1.8f;
                f.setVisibility(i < 22 ? View.VISIBLE : View.GONE);
            }
            if (f.tumble == 0f) f.setVisibility(View.VISIBLE);
            f.setScaleY(1f);
            f.setRotation(0f);
            f.setLayoutParams(new FrameLayout.LayoutParams((int) (w * dp), (int) (h * dp)));
        }
    }

    private static Bitmap make(int w, int h) { return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); }

    private static Bitmap soft(int rgb) {
        Bitmap b = make(24, 24);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new RadialGradient(12, 12, 12, new int[]{0xFF000000 | rgb, 0xE6000000 | rgb, rgb}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        new Canvas(b).drawCircle(12, 12, 12, p);
        return b;
    }

    private static Bitmap star() {
        Bitmap b = make(36, 36);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(0xFFFFFFFF);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(2.5f);
        for (int i = 0; i < 6; i++) {
            c.drawLine(18, 18, 18, 2.5f, p);
            c.drawLine(18, 9.5f, 13.5f, 5f, p);
            c.drawLine(18, 9.5f, 22.5f, 5f, p);
            c.rotate(60f, 18, 18);
        }
        return b;
    }

    private static Bitmap drop() {
        Bitmap b = make(4, 56);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0, 0, 0, 56, 0x00DCEFF5, 0xFFDCEFF5, Shader.TileMode.CLAMP));
        new Canvas(b).drawRoundRect(0, 0, 4, 56, 2, 2, p);
        return b;
    }

    private static Bitmap petal(int color) {
        Bitmap b = make(24, 24);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        new Canvas(b).drawOval(2, 6, 22, 18, p);
        return b;
    }

    private static Bitmap leaf(int color) {
        Bitmap b = make(40, 40);
        Canvas c = new Canvas(b);
        c.translate(20, 20);
        TileTop.leaf(c, new Paint(Paint.ANTI_ALIAS_FLAG), 15, color);
        return b;
    }

    void start(int newLook) {
        if (anim != null && look == newLook) return;                           // already falling
        stop();
        prepare(newLook);
        setVisibility(View.VISIBLE);
        beat.reset();
        since = AnimationUtils.currentAnimationTimeMillis();
        step(0);
        anim = ValueAnimator.ofFloat(0f, 1f);                                  // only a heartbeat; the clock gives the time
        anim.setDuration(1000);
        anim.setRepeatCount(ValueAnimator.INFINITE);
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(ValueAnimator a) {
                if (!beat.skip()) step((AnimationUtils.currentAnimationTimeMillis() - since) / 1000.0);
            }
        });
        anim.start();
    }

    void stop() {
        if (anim != null) { anim.removeAllUpdateListeners(); anim.cancel(); anim = null; }
        setVisibility(View.GONE);
    }

    /** t in seconds, as a double: it may be left on for hours, and a float would start to stutter. */
    private void step(double t) {
        android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
        float w = dm.widthPixels, span = dm.heightPixels + 40 * dp, fade = (float) Math.min(1, t / FADE);
        for (Bit f : bits) {
            float y = (float) ((f.y * span + f.speed * t) % span);
            f.setTranslationX(f.x * w + f.sway * (float) Math.sin(t * 0.8 + f.phase));
            f.setTranslationY((y < 0 ? y + span : y) - 20 * dp);
            if (f.spin != 0f) f.setRotation((float) (f.spin * t % 360));
            if (f.tumble != 0f) f.setScaleY(0.35f + 0.65f * Math.abs((float) Math.cos(t * f.tumble + f.phase)));
            f.setAlpha(f.alpha * fade);
        }
    }
}
