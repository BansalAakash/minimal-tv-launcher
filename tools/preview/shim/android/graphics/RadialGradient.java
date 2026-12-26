package android.graphics;
public class RadialGradient extends Shader {
 public RadialGradient(float x, float y, float r, int a, int b, TileMode m) { this(x, y, r, new int[]{a, b}, null, m); }
 public RadialGradient(float x, float y, float r, int[] c, float[] p, TileMode m) { awt = new java.awt.RadialGradientPaint(x, y, r, pos(p, c.length), cols(c)); } }