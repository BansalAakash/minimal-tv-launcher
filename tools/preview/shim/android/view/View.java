package android.view; import android.graphics.*; import java.awt.Graphics2D; import java.awt.image.BufferedImage; import java.util.*;
public class View { public static final int VISIBLE = 0, INVISIBLE = 4, GONE = 8, LAYER_TYPE_HARDWARE = 2; public List<View> kids = new ArrayList<>(); public int x, y, w, h; int vis; float tx, ty, sx = 1, sy = 1, rot, al = 1, px = Float.NaN, py; Rect clip;
 public View(android.content.Context c) {} public android.content.res.Resources getResources() { return new android.content.res.Resources(); }
 public void setLayerType(int t, Object p) {} public void setFocusable(boolean b) {} public void invalidate() {} public boolean hasOverlappingRendering() { return true; }
 public int getWidth() { return w; } public int getHeight() { return h; } public void setVisibility(int v) { vis = v; } public int getVisibility() { return vis; }
 public void setTranslationX(float v) { tx = v; } public void setTranslationY(float v) { ty = v; } public void setScaleX(float v) { sx = v; } public void setScaleY(float v) { sy = v; } public void setRotation(float v) { rot = v; } public void setAlpha(float v) { al = v; }
 public void setPivotX(float v) { px = v; } public void setPivotY(float v) { py = v; } public void setClipBounds(Rect r) { clip = r; } public void getLocationOnScreen(int[] a) { a[0] = x; a[1] = y; }
 public void setLayoutParams(ViewGroup.LayoutParams p) { w = p.width < 0 ? 1920 : p.width; h = p.height < 0 ? 1080 : p.height; } public void addView(View v, ViewGroup.LayoutParams p) { v.setLayoutParams(p); kids.add(v); }
 public View at(int l, int t, int ww, int hh) { x = l; y = t; w = ww; h = hh; return this; } protected void onDraw(Canvas c) {}
 public void render(Graphics2D g) { if (vis != VISIBLE || al <= 0 || w <= 0 || h <= 0) return; Graphics2D q = (Graphics2D) g.create(); q.translate(x + tx, y + ty); float ax = Float.isNaN(px) ? w / 2f : px, ay = Float.isNaN(px) ? h / 2f : py;
  q.translate(ax, ay); q.rotate(Math.toRadians(rot)); q.scale(sx, sy); q.translate(-ax, -ay); q.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  if (al < 1) q.setComposite(java.awt.AlphaComposite.getInstance(3, Math.min(1, al))); if (clip != null) q.clipRect(clip.left, clip.top, clip.right - clip.left, clip.bottom - clip.top);
  if (kids.isEmpty()) { BufferedImage b = new BufferedImage(w, h, 2); Graphics2D bg = b.createGraphics(); onDraw(new Canvas(bg, w, h)); q.drawImage(b, 0, 0, null); }
  for (View k : kids) k.render(q); } }