package android.graphics;
import java.awt.*; import java.awt.geom.*;
public class Canvas { public Graphics2D g; java.util.ArrayDeque<Object[]> st = new java.util.ArrayDeque<>(); int w, h;
 public Canvas(Bitmap b) { this(b.img.createGraphics(), b.img.getWidth(), b.img.getHeight()); }
 public Canvas(Graphics2D g, int w, int h) { this.g = g; this.w = w; this.h = h; g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE); g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR); }
 public int save() { st.push(new Object[]{g.getTransform(), g.getClip()}); return 0; }
 public void restore() { Object[] o = st.pop(); g.setTransform((AffineTransform) o[0]); g.setClip((Shape) o[1]); }
 public void scale(float x, float y) { g.scale(x, y); } public void scale(float x, float y, float a, float b) { g.translate(a, b); g.scale(x, y); g.translate(-a, -b); }
 public void translate(float x, float y) { g.translate(x, y); } public void rotate(float d) { g.rotate(Math.toRadians(d)); } public void rotate(float d, float x, float y) { g.rotate(Math.toRadians(d), x, y); }
 public boolean clipPath(Path p) { g.clip(p.p); return true; } public boolean clipRect(float l, float t, float r, float b) { g.clip(new Rectangle2D.Float(l, t, r - l, b - t)); return true; }
 void draw(Shape s, Paint p) { Composite was = g.getComposite(); if (p.shader != null) g.setComposite(AlphaComposite.getInstance(3, (p.color >>> 24) / 255f));   /* as Android does */ g.setPaint(p.shader != null ? p.shader.awt : new java.awt.Color(p.color, true));
  if (p.style == Paint.Style.STROKE) { g.setStroke(new BasicStroke(p.width, p.cap == Paint.Cap.ROUND ? 1 : 0, 1)); g.draw(s); } else g.fill(s); g.setComposite(was); }
 public void drawPath(Path a, Paint p) { draw(a.p, p); } public void drawLine(float a, float b, float c, float d, Paint p) { Paint.Style s = p.style; p.style = Paint.Style.STROKE; draw(new Line2D.Float(a, b, c, d), p); p.style = s; }
 public void drawCircle(float x, float y, float r, Paint p) { draw(new Ellipse2D.Float(x - r, y - r, 2 * r, 2 * r), p); } public void drawOval(RectF r, Paint p) { drawOval(r.left, r.top, r.right, r.bottom, p); }
 public void drawOval(float l, float t, float r, float b, Paint p) { draw(new Ellipse2D.Float(l, t, r - l, b - t), p); } public void drawRect(float l, float t, float r, float b, Paint p) { draw(new Rectangle2D.Float(l, t, r - l, b - t), p); }
 public void drawArc(RectF r, float s, float a, boolean pie, Paint p) { draw(new Arc2D.Float(r.left, r.top, r.right - r.left, r.bottom - r.top, -s, -a, pie ? Arc2D.PIE : Arc2D.OPEN), p); }
 public void drawRoundRect(RectF r, float x, float y, Paint p) { drawRoundRect(r.left, r.top, r.right, r.bottom, x, y, p); }
 public void drawRoundRect(float l, float t, float r, float b, float x, float y, Paint p) { draw(new RoundRectangle2D.Float(l, t, r - l, b - t, 2 * x, 2 * y), p); }
 public void drawColor(int c) { AffineTransform t = g.getTransform(); g.setTransform(new AffineTransform()); g.setPaint(new java.awt.Color(c, true)); g.fillRect(0, 0, w, h); g.setTransform(t); }
 public void drawColor(int c, PorterDuff.Mode m) { Composite o = g.getComposite(); g.setComposite(AlphaComposite.SrcAtop); drawColor(c); g.setComposite(o); } }