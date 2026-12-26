package com.roomremote.launcher;

import android.animation.ValueAnimator;
import android.content.Context;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Draws the seasons on a computer with the launcher's own drawing code, no TV needed. The layout (card positions, text)
 * is a stand-in for MainActivity's. Usage: preview.sh out.png yyyymmdd sky(1 rain, 2 hot, 3 calm) night|day dim|light visitor ms
 */
public final class Preview {
    public static void main(String[] a) throws Exception {
        for (int i = 0; i + 6 < a.length; i += 7) one(a[i], Integer.parseInt(a[i + 1]), Integer.parseInt(a[i + 2]), a[i + 3].equals("night"), a[i + 4].equals("dim"), Integer.parseInt(a[i + 5]), Long.parseLong(a[i + 6]));
    }

    static void one(String out, int day, int sky, boolean night, boolean dim, int visitor, long ms) throws Exception {
        ValueAnimator.live.clear();
        ValueAnimator.seek(0);
        Season.test = day;
        Weather.test = sky;
        int look = Season.look(), W = 1920, H = 1080, d = 2;
        Context c = new Context();
        BufferedImage img = new BufferedImage(W, H, 1);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Backdrop b = new Backdrop(c);
        b.setDim(dim); b.setLamp(120, H - 380 + 70, H - 16); b.setLampLit(night);
        b.at(0, 0, W, H).render(g);
        new DotGrid(c, 44, 1.4f, dim ? 0x16FAF9F5 : 0x1A141413).at(0, 0, W, H).render(g);
        int above = Season.sky();                          // the sun as at noon, by MainActivity.updateSky's rules
        if (!night && above != Season.RAIN) { SunView su = new SunView(c); su.setSun(above == Season.CLEAR ? 0xFFFFEDB0 : 0xFFEAEBE1, above == Season.CLEAR ? 0.9f : above == Season.SNOW ? 0.5f : 0.72f, above != Season.CLEAR); su.at(W / 2 - 300, 162 - 300, 600, 600).render(g); }
        Clouds cl = new Clouds(c); cl.set(above, dim); cl.at(0, 0, W, H).render(g);
        Falling f = new Falling(c); f.at(0, 0, W, H);
        if (look != Look.MONSOON || Season.raining()) f.start(look); else f.stop();
        Ground gr = new Ground(c, 120); gr.set(look, dim, night); gr.at(0, H - 58 * d, W, 58 * d);
        Visitors v = new Visitors(c); v.at(0, 0, W, H); v.play(visitor > 0 ? visitor : Visitors.pick(night, false));
        Decor de = new Decor(c), di = new Decor(c);
        boolean diwali = Season.special() == Season.DIWALI;
        de.set(look, diwali ? 0 : look == Look.WINTER ? 0 : 4, dim); de.at(W - 46 * d - 77 * d, H - 112 * d, 77 * d, 100 * d);
        di.set(Decor.DIYAS, diwali && night && !Season.raining() ? 1 : 0, dim); di.at(140 * d, H - 60 * d, W - 180 * d, 60 * d);
        LampView l = new LampView(c); l.setOn(!dim); l.at(28, H - 16 - 380, 184, 380);
        List<TileTop> tops = new ArrayList<>(), jobs = new ArrayList<>();
        Helper h = new Helper(c); h.at(0, 0, 84, 84);
        for (int i = 0; i < 6; i++) {
            TileTop t = new TileTop(c, 36, 20, i + 4, false);
            t.at(342 + i % 3 * 432, 317 + i / 3 * 292 - 20, 376, 68);
            t.set(look, dim);
            boolean full = !Helper.brings(look) || i % 4 == 0;
            t.show(0, full ? 1 : 0);
            if (full != Helper.brings(look) && (i == 4 || i == 5)) jobs.add(t);
            tops.add(t);
        }
        h.start(look, night, jobs, 3500);
        ValueAnimator.seek(ms / 2);
        ValueAnimator.seek(ms);
        f.render(g); gr.render(g); v.render(g); de.render(g); di.render(g);
        if (night) l.render(g);
        for (TileTop t : tops) {
            g.setColor(new Color(Look.of(look, dim, Look.FACE), true)); g.fillRoundRect(t.x, t.y + 20, 376, 236, 72, 72);
            g.setColor(new Color(Look.of(look, dim, Look.BORDER), true)); g.setStroke(new BasicStroke(2)); g.drawRoundRect(t.x, t.y + 20, 376, 236, 72, 72);
            t.render(g);
        }
        for (int i = 0; i < 3; i++) {
            int x = 1468 + i * 124;
            g.setColor(new Color(Look.of(look, dim, Look.FACE), true)); g.fillRoundRect(x, 60, 92, 92, 48, 48);
            TileTop t = new TileTop(c, 24, 12, i + 1, true); t.at(x, 48, 92, 40); t.set(look, dim); t.show(0, 1); t.render(g);
        }
        g.setColor(dim ? new Color(0xFAF9F5) : new Color(0x141413)); g.setFont(new Font("Serif", 0, 72)); g.drawString(Season.greeting(night) != null ? Season.greeting(night) : "Good " + (night ? "evening" : "morning"), 96, 128);
        g.setColor(new Color(Look.of(look, dim, Look.MUTED), true)); g.setFont(new Font("Monospaced", 0, 27)); g.drawString("" + day, 96, 190);
        h.render(g);
        BufferedImage s = new BufferedImage(960, 540, 1);
        Graphics2D q = s.createGraphics();
        q.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        q.drawImage(img, 0, 0, 960, 540, null);
        javax.imageio.ImageIO.write(s, "png", new java.io.File(out));
    }
}
