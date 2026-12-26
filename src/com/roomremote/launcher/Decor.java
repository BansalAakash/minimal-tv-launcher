package com.roomremote.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/** Things that stand on the floor for a while: a flower pot, a clay water pot with mangoes, an umbrella, a leaf pile; or a row of Diwali lamps. Drawn once. */
final class Decor extends View {
    static final int FLOWERPOT = 1, WATERPOT = 2, UMBRELLA = 3, LEAFPILE = 4, DIYAS = 5;   // these four match the seasons in Look; winter has none
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int what;
    private int stage;
    private boolean dim;

    Decor(Context c) {
        super(c);
        setLayerType(LAYER_TYPE_HARDWARE, null);
        setVisibility(View.GONE);
        setFocusable(false);
    }

    /** Stage 0 hides it. */
    void set(int newWhat, int newStage, boolean dimNow) {
        setVisibility(newStage > 0 ? View.VISIBLE : View.GONE);
        if (what == newWhat && stage == newStage && dim == dimNow) return;
        what = newWhat;
        stage = newStage;
        dim = dimNow;
        invalidate();
    }

    private void line(Canvas c, float x0, float y0, float x1, float y1, float w, int color) {
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(w);
        c.drawLine(x0, y0, x1, y1, p);
        p.setStyle(Paint.Style.FILL);
    }

    @Override protected void onDraw(Canvas c) {
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        if (what == DIYAS) { diyas(c); return; }
        c.save();
        c.scale(getWidth() / 100f, getHeight() / 130f);
        p.setColor(0x30101820);
        c.drawOval(new RectF(12f, 114f, 90f, 128f), p);
        if (what == FLOWERPOT) flowerpot(c); else if (what == WATERPOT) waterpot(c); else if (what == UMBRELLA) umbrella(c); else leafpile(c);
        c.restore();
        if (dim) c.drawColor(0x66000000, android.graphics.PorterDuff.Mode.SRC_ATOP);   // only over what was drawn
    }

    private void oval(Canvas c, int col, float l, float t, float r, float b) {
        p.setColor(col);
        c.drawOval(new RectF(l, t, r, b), p);
    }

    /** Tulips that come up over the spring: stage 1 shoots to 4 in full bloom. */
    private void flowerpot(Canvas c) {
        int[] col = {0xFFE4577A, 0xFFF2B53C, 0xFFB277D0};
        for (int i = 0; i < 3; i++) {
            float x = 34 + i * 16, top = 92 - stage * (i == 1 ? 17 : 13), lean = (i - 1) * 7;
            line(c, x, 94, x + lean, top, 3f, 0xFF5C8F47);
            Path leaf = new Path();
            leaf.moveTo(x, 94); leaf.quadTo(x - 12, 84 - stage * 4, x - 9 + lean, 82 - stage * 6); leaf.quadTo(x - 2, 84, x, 94);
            p.setColor(0xFF6FA455);
            c.drawPath(leaf, p);
            if (stage < 2) continue;
            float s = stage == 2 ? 0.55f : stage == 3 ? 0.8f : 1f, fx = x + lean;
            Path t = new Path();
            t.moveTo(fx - 9 * s, top - 14 * s); t.lineTo(fx - 4 * s, top - 9 * s); t.lineTo(fx, top - 17 * s);
            t.lineTo(fx + 4 * s, top - 9 * s); t.lineTo(fx + 9 * s, top - 14 * s);
            t.cubicTo(fx + 12 * s, top + 6 * s, fx - 12 * s, top + 6 * s, fx - 9 * s, top - 14 * s);
            p.setColor(col[i]);
            c.drawPath(t, p);
        }
        Path pot = new Path();
        pot.moveTo(26, 96); pot.lineTo(74, 96); pot.lineTo(67, 122); pot.lineTo(33, 122); pot.close();
        p.setColor(0xFFB9653C);
        c.drawPath(pot, p);
        p.setColor(0xFFCF7A4C);
        c.drawRoundRect(new RectF(22, 89, 78, 99), 3, 3, p);
    }

    /** Everything here is drawn in a 100 x 130 space, standing at y = 122. */
    private void waterpot(Canvas c) {
        p.setColor(0xFF000000);                                                // Android fades a gradient by the last colour's alpha
        p.setShader(new RadialGradient(34, 78, 60, 0xFFD98852, 0xFF8E4726, Shader.TileMode.CLAMP));
        c.drawOval(new RectF(10, 60, 70, 122), p);
        c.drawRect(29, 48, 51, 66, p);
        p.setShader(null);
        oval(c, 0xFFC1703F, 24, 43, 56, 53);
        oval(c, 0xFF5A2C18, 29, 45, 51, 51);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2f);
        p.setColor(0xFFF3DDB4);
        c.drawArc(new RectF(11, 72, 69, 96), 10, 160, false, p);
        c.drawArc(new RectF(11, 78, 69, 102), 10, 160, false, p);
        p.setStyle(Paint.Style.FILL);
        float[][] mangoes = {{62, 102, 84, 122}, {76, 106, 97, 123}, {68, 90, 89, 108}};
        for (float[] m : mangoes) {
            p.setShader(new RadialGradient(m[0] + 7, m[1] + 6, 17, 0xFFFFD75A, 0xFFEB8A2C, Shader.TileMode.CLAMP));
            c.drawOval(new RectF(m[0], m[1], m[2], m[3]), p);
            p.setShader(null);
        }
        line(c, 78, 91, 81, 85, 2f, 0xFF6B4A2C);
        oval(c, 0xFF5F9348, 81, 80, 97, 88);
    }

    private void umbrella(Canvas c) {
        line(c, 50, 30, 50, 112, 3f, 0xFF5B4334);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(3f);
        p.setColor(0xFF5B4334);
        c.drawArc(new RectF(50, 104, 64, 120), 0, 180, false, p);
        p.setStyle(Paint.Style.FILL);
        Path top = new Path();
        top.moveTo(4, 62);
        top.cubicTo(8, 8, 92, 8, 96, 62);
        for (int i = 4; i > 0; i--) { float x = 4 + 23 * i; top.quadTo(x - 11.5f, 50, x - 23, 62); }
        p.setColor(0xFFE0533D);
        c.drawPath(top, p);
        c.save();
        c.clipPath(top);
        oval(c, 0xFFF6C453, 27, 12, 73, 112);
        oval(c, 0xFFE0533D, 41, 12, 59, 112);
        c.restore();
        line(c, 50, 14, 50, 21, 3f, 0xFF5B4334);
    }

    private void leafpile(Canvas c) {
        java.util.Random r = new java.util.Random(5);
        for (int i = 0; i < 90; i++) {
            float a = r.nextFloat() * 2 - 1, high = (1 - a * a) * 34;
            c.save();
            c.translate(51 + a * 42, 120 - r.nextFloat() * high);
            c.rotate(r.nextFloat() * 360);
            TileTop.leaf(c, p, 8, Falling.LEAVES[r.nextInt(Falling.LEAVES.length)]);
            c.restore();
        }
        eyeAt(c, 46, 100);                                                     // someone is in there
        eyeAt(c, 57, 100);
    }

    private void eyeAt(Canvas c, float x, float y) {
        oval(c, 0xFFFFFFFF, x - 4.5f, y - 4.5f, x + 4.5f, y + 4.5f);
        oval(c, 0xFF22201E, x - 2.2f, y - 1.6f, x + 2.4f, y + 3f);
    }

    private void diyas(Canvas c) {
        float w = getWidth(), h = getHeight(), s = h / 60f;
        int n = 9;
        for (int i = 0; i < n; i++) {
            float x = w * (i + 0.5f) / n, y = h * 0.74f;
            p.setShader(new RadialGradient(x, y - 14f * s, 34f * s, 0x99FFC15A, 0x00FFC15A, Shader.TileMode.CLAMP));
            c.drawCircle(x, y - 14f * s, 34f * s, p);
            p.setShader(null);
            Path bowl = new Path();
            bowl.moveTo(x - 17f * s, y - 3f * s);
            bowl.quadTo(x, y + 2f * s, x + 17f * s, y - 3f * s);
            bowl.quadTo(x + 9f * s, y + 13f * s, x, y + 13f * s);
            bowl.quadTo(x - 9f * s, y + 13f * s, x - 17f * s, y - 3f * s);
            p.setColor(0xFFA5512B);
            c.drawPath(bowl, p);
            for (int k = 0; k < 2; k++) {                                      // flame: amber, then its bright heart
                float f = (k == 0 ? 1f : 0.55f) * s;
                Path flame = new Path();
                flame.moveTo(x, y - 24f * f);
                flame.quadTo(x + 8f * f, y - 8f * f, x, y - 1f * s);
                flame.quadTo(x - 8f * f, y - 8f * f, x, y - 24f * f);
                p.setColor(k == 0 ? 0xFFFF9A2E : 0xFFFFF2B8);
                c.drawPath(flame, p);
            }
        }
    }
}
