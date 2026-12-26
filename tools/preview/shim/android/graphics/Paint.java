package android.graphics;
public class Paint { public static final int ANTI_ALIAS_FLAG = 1, DITHER_FLAG = 4; public enum Style { FILL, STROKE } public enum Cap { BUTT, ROUND } public enum Join { MITER, ROUND }
 int color = 0xFF000000; float width = 1; Style style = Style.FILL; Cap cap = Cap.BUTT; Shader shader;
 public Paint() {} public Paint(int f) {} public void setColor(int c) { color = c; } public void setStrokeWidth(float w) { width = w; } public void setStyle(Style s) { style = s; }
 public void setStrokeCap(Cap c) { cap = c; } public void setStrokeJoin(Join j) {} public Shader setShader(Shader s) { shader = s; return s; } }