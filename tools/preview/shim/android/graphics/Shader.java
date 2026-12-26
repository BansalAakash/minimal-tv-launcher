package android.graphics;
public class Shader { public enum TileMode { CLAMP, REPEAT } java.awt.Paint awt;
 static java.awt.Color col(int c) { return new java.awt.Color(c, true); }
 static java.awt.Color[] cols(int[] c) { java.awt.Color[] o = new java.awt.Color[c.length]; for (int i = 0; i < c.length; i++) o[i] = col(c[i]); return o; }
 static float[] pos(float[] p, int n) { if (p != null) return p; float[] o = new float[n]; for (int i = 0; i < n; i++) o[i] = i / (float) (n - 1); return o; } }