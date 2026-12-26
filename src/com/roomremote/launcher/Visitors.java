package com.roomremote.launcher;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;

import java.util.Random;

/**
 * Someone passes through the room when you come home: a different visitor each day, and its own one on special days.
 * Each is one small picture, drawn once and then only moved by the GPU, for a few seconds. They pass behind the cards.
 */
final class Visitors extends FrameLayout {
    static final int BALLOON = 1, PLANE = 2, BIRDS = 3, BUTTERFLY = 4, STAR = 5, LANTERN = 6, UFO = 7, PENGUIN = 8,
            SLEIGH = 9, KITE = 10, TRICOLOUR_KITE = 11, HEART = 12, FIREWORKS = 13, HOLI = 14, BOAT = 15;
    private static final int[][] DAY = {   // in the order of the seasons in Look
        {PENGUIN, BIRDS}, {BUTTERFLY, BIRDS, BALLOON, PLANE}, {KITE, BALLOON, BUTTERFLY, PLANE}, {BOAT, BIRDS, PLANE}, {BIRDS, PLANE, BALLOON, KITE}};
    private static final int[][] NIGHT = {
        {PENGUIN, LANTERN, UFO}, {STAR, LANTERN, UFO}, {STAR, LANTERN, UFO}, {BOAT, UFO, LANTERN}, {STAR, LANTERN, UFO}};
    private static final int[][] BURSTS = {   // colours of the fireworks and of the Holi powder
        {0xFFFFC857, 0xFFFF6B6B, 0xFF7BD3EA, 0xFFC3A6FF, 0xFF9BE28A}, {0xFFE8408A, 0xFFF7B32B, 0xFF35B56A, 0xFF3F8CE8, 0xFF9B4FD0}};

    private final float dp;
    private final Pic[] pics = new Pic[5];     // most visitors use one; bursts use them all
    private ValueAnimator anim;
    private final Beat beat = new Beat();

    Visitors(Context c) {
        super(c);
        dp = getResources().getDisplayMetrics().density;
        setClipChildren(false);
        setVisibility(View.GONE);
        for (int i = 0; i < pics.length; i++) {
            pics[i] = new Pic(c);
            addView(pics[i], new FrameLayout.LayoutParams((int) (100 * dp), (int) (100 * dp)));
        }
    }

    /** The visitor for today; `again` picks at random instead, for later visits on the same day. */
    static int pick(boolean night, boolean again) {
        if (Season.raining()) return BOAT;                                     // nothing flies in the rain
        switch (Season.special()) {                                            // some things belong to the day, some to the night
            case Season.CHRISTMAS: if (night) return SLEIGH; break;
            case Season.FIREWORKS: case Season.DIWALI: if (night) return FIREWORKS; break;
            case Season.KITES: return night ? LANTERN : KITE;
            case Season.TRICOLOUR: if (!night) return TRICOLOUR_KITE; break;
            case Season.HEARTS: return HEART;
            case Season.HOLI: if (!night) return HOLI; break;
        }
        int[] who = (night ? NIGHT : DAY)[Season.look()];
        return who[again ? new Random().nextInt(who.length) : Math.floorMod(Mood.day(), who.length)];
    }

    void play(final int kind) {
        stop();
        final boolean many = kind == FIREWORKS || kind == HOLI;
        for (int i = 0; i < pics.length; i++) {
            pics[i].reset(kind, many ? BURSTS[kind == HOLI ? 1 : 0][i] : 0);
            pics[i].setVisibility(i == 0 || many ? View.VISIBLE : View.GONE);
        }
        final float seconds = kind == STAR ? 1.3f : kind == BALLOON || kind == LANTERN || kind == HEART ? 13f
                : kind == KITE || kind == TRICOLOUR_KITE ? 12f : kind == PLANE || kind == PENGUIN ? 6f : 8f;
        move(kind, 0f);
        setVisibility(View.VISIBLE);
        anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setStartDelay(1200);
        anim.setDuration((long) (seconds * 1000));
        anim.setInterpolator(new LinearInterpolator());
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(ValueAnimator a) {
                float t = (Float) a.getAnimatedValue();
                if (t >= 1f) setVisibility(View.GONE); else if (!beat.skip()) move(kind, t);
            }
        });
        anim.start();
    }

    void stop() {
        if (anim != null) { anim.removeAllUpdateListeners(); anim.cancel(); anim = null; }
        setVisibility(View.GONE);
    }

    private static float sin(float v) { return (float) Math.sin(v); }

    /** Where everything is at time t (0..1). x and y are the centre of the picture. */
    private void move(int kind, float t) {
        android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
        float w = dm.widthPixels, h = dm.heightPixels, m = 60 * dp;
        float across = -m + (w + 2 * m) * t, x = across, y = h * 0.84f, rot = 0f;
        Pic v = pics[0];
        switch (kind) {
            case BALLOON: case HEART: case LANTERN:                            // rises up the free column on the right
                x = w * 0.91f + 9 * dp * sin(t * 9f);
                y = h + m - (h + 2 * m) * t;
                rot = 3f * sin(t * 9f + 1f);
                break;
            case PLANE: {                                                      // glides under the cards, with one loop
                float loop = Math.max(0f, Math.min(1f, (t - 0.42f) / 0.2f)), a = loop * 6.2832f, r = 26 * dp;
                float line = t < 0.42f ? t : t < 0.62f ? 0.42f + (t - 0.42f) * 0.5f : 0.52f + (t - 0.62f) * 0.48f / 0.38f;
                x = -m + (w + 2 * m) * line + r * sin(a);
                y = h * 0.86f - r * (1f - (float) Math.cos(a)) + 5 * dp * sin(t * 14f);
                rot = -(float) Math.toDegrees(a) + 5f * (float) Math.cos(t * 14f);
                break;
            }
            case BIRDS:
                x = w - across;
                y = h * 0.245f + 6 * dp * sin(t * 12f);
                v.setScaleY(0.82f + 0.18f * sin(t * 60f));                     // wings
                break;
            case BUTTERFLY:
                y = h * 0.84f + 16 * dp * sin(t * 21f);
                rot = 12f + 10f * (float) Math.cos(t * 21f);
                v.setScaleX(0.35f + 0.65f * Math.abs(sin(t * 75f)));           // wings
                break;
            case STAR:
                x = w * (1.02f - 0.5f * t);
                y = h * (0.02f + 0.24f * t);
                rot = 180f - (float) Math.toDegrees(Math.atan2(h * 0.24f, w * 0.5f));
                v.setAlpha(Math.min(1f, Math.min(t, 1f - t) * 5f));
                break;
            case UFO: {                                                        // stops for a look around, then off it goes
                float line = t < 0.35f ? 0.55f * (1f - (1f - t / 0.35f) * (1f - t / 0.35f)) : t < 0.75f ? 0.55f : 0.55f + 0.45f * (t - 0.75f) * (t - 0.75f) / 0.0625f;
                x = -m + (w + 2 * m) * line;
                y = h * 0.235f + 4 * dp * sin(t * 30f);
                rot = t > 0.35f && t < 0.75f ? 7f * sin((t - 0.35f) * 31.4f) : 0f;
                break;
            }
            case PENGUIN:                                                      // on its belly along the snow
                x = -m + (w + 2 * m) * (1f - (1f - t) * (1f - t) * 0.6f - 0.4f * (1f - t));
                y = h * 0.905f - 5 * dp * Math.abs(sin(t * 16f));
                rot = 5f * sin(t * 16f);
                break;
            case BOAT:                                                         // a paper boat down the stream
                y = h * 0.945f + 2 * dp * sin(t * 26f);
                rot = 6f * sin(t * 26f + 1f);
                break;
            case SLEIGH:
                y = h * (0.26f - 0.12f * t) + 5 * dp * sin(t * 20f);
                rot = -4f + 4f * (float) Math.cos(t * 20f);
                break;
            case KITE: case TRICOLOUR_KITE: {
                float in = Math.min(1f, t * 4f), out = Math.max(0f, (t - 0.85f) / 0.15f);
                x = w * 0.91f + 22 * dp * sin(t * 15f);
                y = h * (1.15f - 0.68f * (1f - (1f - in) * (1f - in)) - 0.7f * out * out) + 12 * dp * sin(t * 24f);
                rot = 14f * (float) Math.cos(t * 15f);
                break;
            }
            case FIREWORKS: case HOLI: {
                float[] px = {0.91f, 0.10f, 0.50f, 0.90f, 0.33f}, py = {0.40f, 0.40f, 0.21f, 0.72f, 0.85f};   // powder is thrown from the ground
                if (kind == FIREWORKS) {                                       // these stay up in the sky
                    px = new float[]{0.91f, 0.09f, 0.53f, 0.91f, 0.67f};
                    py = new float[]{0.30f, 0.38f, 0.18f, 0.57f, 0.18f};
                }
                for (int i = 0; i < pics.length; i++) {
                    float u = t * 2.1f - i * 0.17f;                            // each goes off twice, one after another
                    u = u < 0f || u > 1.95f ? 0f : u % 1f;
                    float grow = 1f - (1f - u) * (1f - u) * (1f - u);
                    pics[i].setScaleX(0.1f + 1.5f * grow);
                    pics[i].setScaleY(0.1f + 1.5f * grow);
                    pics[i].setAlpha(u <= 0f ? 0f : Math.min(1f, (1f - u) * 1.6f));
                    pics[i].setTranslationX(w * px[i] - 50 * dp);
                    pics[i].setTranslationY(h * py[i] - 50 * dp + 14 * dp * u * u);
                }
                return;
            }
        }
        v.setTranslationX(x - 50 * dp);
        v.setTranslationY(y - 50 * dp);
        v.setRotation(rot);
    }

    /** One picture, drawn in a 100 x 100 space. */
    private static final class Pic extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int kind, color;

        Pic(Context c) {
            super(c);
            setLayerType(LAYER_TYPE_HARDWARE, null);
            setFocusable(false);
        }

        void reset(int newKind, int newColor) {
            kind = newKind; color = newColor;
            setAlpha(1f); setScaleX(1f); setScaleY(1f); setRotation(0f);
            invalidate();
        }

        private void shape(Canvas c, int col, float... xy) {
            Path a = new Path();
            a.moveTo(xy[0], xy[1]);
            for (int i = 2; i < xy.length; i += 2) a.lineTo(xy[i], xy[i + 1]);
            a.close();
            p.setColor(col);
            c.drawPath(a, p);
        }

        private void oval(Canvas c, int col, float l, float t, float r, float b) {
            p.setColor(col);
            c.drawOval(new RectF(l, t, r, b), p);
        }

        private void stroke(float w, int col) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeWidth(w);
            p.setColor(col);
        }

        @Override protected void onDraw(Canvas c) {
            c.scale(getWidth() / 100f, getHeight() / 100f);
            p.setShader(null);
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFF000000);                                            // Android fades a gradient by the last colour's alpha
            switch (kind) {
                case BALLOON: balloon(c); break;
                case HEART: heart(c); break;
                case LANTERN:
                    p.setShader(new RadialGradient(50, 52, 48, 0x88FFB347, 0x00FFB347, Shader.TileMode.CLAMP));
                    c.drawCircle(50, 52, 48, p);
                    p.setShader(new LinearGradient(0, 26, 0, 74, 0xFFF08A3C, 0xFFFFE3A0, Shader.TileMode.CLAMP));
                    c.drawRoundRect(new RectF(35, 26, 65, 74), 11, 11, p);
                    p.setShader(null);
                    oval(c, 0xFFB5562A, 38, 71, 62, 77);
                    break;
                case PLANE:
                    shape(c, 0xFFFFFFFF, 80, 50, 22, 34, 38, 52);
                    shape(c, 0xFFC3CEDA, 80, 50, 38, 52, 36, 68);
                    shape(c, 0xFFE9EFF5, 80, 50, 42, 54, 30, 60);
                    break;
                case BIRDS:
                    stroke(3f, 0xFF2B3038);
                    for (float[] b : new float[][]{{28, 50, 1f}, {48, 38, 0.8f}, {52, 62, 0.8f}, {72, 28, 0.65f}, {76, 70, 0.65f}}) {
                        Path wing = new Path();
                        wing.moveTo(b[0] - 11 * b[2], b[1] - 5 * b[2]);
                        wing.quadTo(b[0] - 4 * b[2], b[1] - 7 * b[2], b[0], b[1]);
                        wing.quadTo(b[0] + 4 * b[2], b[1] - 7 * b[2], b[0] + 11 * b[2], b[1] - 5 * b[2]);
                        c.drawPath(wing, p);
                    }
                    break;
                case BUTTERFLY:
                    for (int side = -1; side <= 1; side += 2) {
                        c.save();
                        c.scale(side, 1f, 50, 50);
                        c.rotate(-24, 50, 50);
                        oval(c, 0xFFE8833A, 50, 28, 76, 50);
                        oval(c, 0xFFF6C453, 56, 33, 70, 45);
                        c.rotate(48, 50, 50);
                        oval(c, 0xFFD2603A, 50, 49, 70, 67);
                        c.restore();
                    }
                    p.setColor(0xFF2A2320);
                    c.drawRoundRect(new RectF(48, 36, 52, 66), 2, 2, p);
                    stroke(1.2f, 0xFF2A2320);
                    c.drawLine(50, 37, 45, 28, p);
                    c.drawLine(50, 37, 55, 28, p);
                    break;
                case STAR:
                    p.setShader(new LinearGradient(8, 0, 88, 0, 0x00FFFFFF, 0xFFFFFFFF, Shader.TileMode.CLAMP));
                    c.drawPath(tail(), p);
                    p.setShader(new RadialGradient(88, 50, 10, new int[]{0xFFFFFFFF, 0x99DDEBFF, 0x00DDEBFF}, null, Shader.TileMode.CLAMP));
                    c.drawCircle(88, 50, 10, p);
                    break;
                case UFO:
                    p.setShader(new LinearGradient(0, 56, 0, 96, 0x889BF6C8, 0x009BF6C8, Shader.TileMode.CLAMP));
                    shape(c, 0xFFFFFFFF, 42, 56, 58, 56, 72, 96, 28, 96);
                    p.setShader(null);
                    oval(c, 0xCCBFE6F2, 35, 28, 65, 60);
                    oval(c, 0xFF67C587, 44, 34, 56, 48);                       // the pilot
                    oval(c, 0xFF14201A, 46, 39, 49, 43);
                    oval(c, 0xFF14201A, 51, 39, 54, 43);
                    oval(c, 0xFF8C97A6, 18, 44, 82, 62);
                    oval(c, 0xFFB9C3CF, 22, 44, 78, 55);
                    for (int i = 0; i < 5; i++) oval(c, i % 2 == 0 ? 0xFFFFD166 : 0xFFFF7A6B, 27 + i * 10.5f, 53, 31 + i * 10.5f, 57);
                    break;
                case PENGUIN:
                    oval(c, 0xFF4A5D75, 14, 38, 74, 66);
                    oval(c, 0xFFF5F8FB, 20, 50, 74, 67);
                    oval(c, 0xFF4A5D75, 60, 28, 88, 56);
                    oval(c, 0xFFF5F8FB, 71, 35, 87, 53);
                    oval(c, 0xFF14181D, 76, 38, 80, 43);
                    shape(c, 0xFFF0A02E, 85, 43, 96, 47, 85, 50);
                    shape(c, 0xFFF0A02E, 18, 50, 4, 46, 6, 56, 18, 58);
                    shape(c, 0xFF4A5D75, 48, 44, 30, 30, 36, 48);              // a flipper in the air
                    stroke(5f, 0xFFC8453B);
                    c.drawLine(62, 36, 64, 58, p);                             // scarf
                    c.drawLine(62, 38, 50, 30, p);
                    break;
                case BOAT:
                    shape(c, 0xFFE4EBF1, 50, 26, 68, 56, 32, 56);
                    shape(c, 0xFFC5D0DA, 50, 26, 50, 56, 32, 56);
                    shape(c, 0xFFFFFFFF, 14, 48, 86, 48, 68, 70, 32, 70);
                    shape(c, 0xFFD3DDE6, 50, 56, 86, 48, 68, 70, 32, 70);
                    oval(c, 0x66DDF0F5, 20, 67, 80, 74);
                    break;
                case SLEIGH: sleigh(c); break;
                case KITE: kite(c, 0xFFE4572E, 0xFFF3C04B, 0xFF2E8FB5, 0xFFD6447F); break;
                case TRICOLOUR_KITE: kite(c, 0xFFFF9933, 0xFFFF9933, 0xFF138808, 0xFF138808); break;
                case FIREWORKS:
                    for (int i = 0; i < 16; i++) {
                        float out = i % 2 == 0 ? 46 : 34;
                        stroke(1.6f, color);
                        c.drawLine(50, 50 - out * 0.45f, 50, 50 - out * 0.86f, p);
                        p.setStyle(Paint.Style.FILL);
                        p.setColor(i % 2 == 0 ? 0xFFFFF6DC : color);
                        c.drawCircle(50, 50 - out, 2f, p);
                        c.rotate(22.5f, 50, 50);
                    }
                    break;
                case HOLI: {
                    Random r = new Random(color);
                    int rgb = color & 0x00FFFFFF;
                    for (int i = 0; i < 12; i++) {                             // a cloud of powder
                        float a = r.nextFloat() * 6.28f, d = r.nextFloat() * 26f, s = 10 + r.nextFloat() * 14f;
                        float x = 50 + d * (float) Math.cos(a), y = 50 + d * (float) Math.sin(a);
                        p.setShader(new RadialGradient(x, y, s, 0xA0000000 | rgb, rgb, Shader.TileMode.CLAMP));
                        c.drawCircle(x, y, s, p);
                    }
                    p.setShader(null);
                    p.setColor(0xD0000000 | rgb);
                    for (int i = 0; i < 26; i++) {
                        float a = r.nextFloat() * 6.28f, d = 22 + r.nextFloat() * 26f;
                        c.drawCircle(50 + d * (float) Math.cos(a), 50 + d * (float) Math.sin(a), 0.6f + r.nextFloat() * 1.2f, p);
                    }
                    break;
                }
            }
        }

        private static Path tail() {
            Path t = new Path();
            t.moveTo(8, 50); t.lineTo(88, 48); t.lineTo(88, 52); t.close();
            return t;
        }

        private void balloon(Canvas c) {
            Path skin = new Path();
            skin.addOval(new RectF(24, 6, 76, 60), Path.Direction.CW);
            Path neck = new Path();
            neck.moveTo(28, 46); neck.lineTo(43, 70); neck.lineTo(57, 70); neck.lineTo(72, 46); neck.close();
            skin.op(neck, Path.Op.UNION);
            c.save();
            c.clipPath(skin);
            c.drawColor(0xFFD97757);
            oval(c, 0xFFF2D6A2, 32, 0, 68, 74);
            oval(c, 0xFFD97757, 42, 0, 58, 74);
            p.setShader(new LinearGradient(24, 0, 76, 0, 0x28FFFFFF, 0x38301008, Shader.TileMode.CLAMP));
            c.drawRect(24, 0, 76, 74, p);
            p.setShader(null);
            c.restore();
            stroke(1f, 0xFF5B4334);
            c.drawLine(43, 70, 45, 82, p);
            c.drawLine(57, 70, 55, 82, p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFF7A5638);
            c.drawRoundRect(new RectF(43, 81, 57, 93), 2, 2, p);
        }

        private void heart(Canvas c) {
            stroke(1.2f, 0x99FFFFFF);
            Path string = new Path();
            string.moveTo(50, 66); string.cubicTo(44, 76, 56, 84, 50, 98);
            c.drawPath(string, p);
            p.setStyle(Paint.Style.FILL);
            Path a = new Path();
            a.moveTo(50, 68);
            a.cubicTo(10, 42, 22, 8, 50, 26);
            a.cubicTo(78, 8, 90, 42, 50, 68);
            p.setColor(0xFF000000);
            p.setShader(new RadialGradient(38, 28, 46, 0xFFFF8FA0, 0xFFD23A50, Shader.TileMode.CLAMP));
            c.drawPath(a, p);
            p.setShader(null);
        }

        private void kite(Canvas c, int a, int b, int d, int e) {
            stroke(0.9f, 0xAAFFFFFF);
            Path string = new Path();
            string.moveTo(50, 40); string.quadTo(54, 74, 44, 100);
            c.drawPath(string, p);
            p.setStyle(Paint.Style.FILL);
            shape(c, 0xFFF4F1EA, 50, 6, 80, 38, 50, 72, 20, 38);
            shape(c, a, 50, 6, 50, 27, 31, 27);                                // top, both sides
            shape(c, b, 50, 6, 69, 27, 50, 27);
            shape(c, d, 50, 72, 31, 50, 50, 50);                               // bottom, both sides
            shape(c, e, 50, 72, 50, 50, 69, 50);
            shape(c, d, 50, 70, 42, 84, 58, 84);                               // its little tail
            stroke(1.1f, 0xFF6B513B);
            c.drawLine(50, 6, 50, 72, p);
            Path bow = new Path();
            bow.moveTo(20, 38); bow.quadTo(50, 22, 80, 38);
            c.drawPath(bow, p);
            if (kind == TRICOLOUR_KITE) { stroke(1.3f, 0xFF1A3C8C); c.drawCircle(50, 39, 6, p); }
        }

        private void sleigh(Canvas c) {
            int ink = 0xFF3A2A22;
            for (int i = 0; i < 2; i++) {                                      // two reindeer, the front one with a red nose
                float x = 60 + i * 20, y = 46 - i * 4;
                oval(c, 0xFF7A5230, x - 9, y - 4, x + 8, y + 6);
                stroke(1.8f, 0xFF7A5230);
                c.drawLine(x - 6, y + 4, x - 10, y + 14, p);
                c.drawLine(x + 5, y + 4, x + 11, y + 12, p);
                stroke(3.4f, 0xFF7A5230);
                c.drawLine(x + 6, y - 1, x + 10, y - 9, p);
                stroke(1.2f, ink);
                c.drawLine(x + 9, y - 11, x + 6, y - 19, p);
                c.drawLine(x + 7.5f, y - 15, x + 11, y - 19, p);
                p.setStyle(Paint.Style.FILL);
                oval(c, 0xFF7A5230, x + 7, y - 13, x + 15, y - 7);
                p.setColor(i == 1 ? 0xFFFF4B3E : ink);
                c.drawCircle(x + 15, y - 10, i == 1 ? 2f : 1.1f, p);
            }
            stroke(0.9f, 0xFFE8C46A);
            c.drawLine(36, 50, 86, 41, p);                                     // reins
            p.setStyle(Paint.Style.FILL);
            oval(c, 0xFF8A6A3E, 4, 32, 22, 54);                                // sack
            oval(c, 0xFFC8453B, 19, 36, 35, 56);                               // Santa
            oval(c, 0xFFF1C9A5, 23, 26, 33, 37);
            oval(c, 0xFFFFFFFF, 24, 32, 35, 41);
            shape(c, 0xFFC8453B, 22, 29, 33, 28, 19, 19);
            oval(c, 0xFFFFFFFF, 16, 17, 21, 22);
            Path sled = new Path();
            sled.moveTo(2, 44); sled.quadTo(6, 54, 18, 52); sled.lineTo(34, 52); sled.quadTo(42, 50, 42, 42);
            sled.quadTo(46, 64, 32, 64); sled.lineTo(12, 64); sled.quadTo(2, 62, 2, 44);
            p.setColor(0xFFA9322B);
            c.drawPath(sled, p);
            stroke(1.8f, 0xFFE8C46A);
            c.drawLine(5, 70, 40, 70, p);
            c.drawLine(40, 70, 46, 65, p);
            c.drawLine(12, 64, 12, 70, p);
            c.drawLine(32, 64, 32, 70, p);
        }
    }
}
