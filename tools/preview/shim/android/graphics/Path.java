package android.graphics;
import java.awt.geom.*;
public class Path { public enum Direction { CW } public enum Op { UNION } Path2D.Float p = new Path2D.Float();
 public void moveTo(float x, float y) { p.moveTo(x, y); } public void lineTo(float x, float y) { p.lineTo(x, y); } public void quadTo(float a, float b, float x, float y) { p.quadTo(a, b, x, y); }
 public void cubicTo(float a, float b, float c, float d, float x, float y) { p.curveTo(a, b, c, d, x, y); } public void close() { p.closePath(); }
 public void addOval(RectF r, Direction d) { p.append(new Ellipse2D.Float(r.left, r.top, r.right - r.left, r.bottom - r.top), false); }
 public void arcTo(RectF r, float s, float a) { p.append(new Arc2D.Float(r.left, r.top, r.right - r.left, r.bottom - r.top, -s, -a, Arc2D.OPEN), true); }
 public boolean op(Path o, Op k) { Area a = new Area(p); a.add(new Area(o.p)); p = new Path2D.Float(a); return true; } }