package android.graphics;
public class LinearGradient extends Shader {
 public LinearGradient(float x0, float y0, float x1, float y1, int a, int b, TileMode m) { this(x0, y0, x1, y1, new int[]{a, b}, null, m); }
 public LinearGradient(float x0, float y0, float x1, float y1, int[] c, float[] p, TileMode m) { awt = new java.awt.LinearGradientPaint(x0, y0, x1, y1, pos(p, c.length), cols(c)); } }