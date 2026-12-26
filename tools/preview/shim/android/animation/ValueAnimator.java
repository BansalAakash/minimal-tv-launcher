package android.animation; public class ValueAnimator { public interface AnimatorUpdateListener { void onAnimationUpdate(ValueAnimator a); }
 public static java.util.List<ValueAnimator> live = new java.util.ArrayList<>(); float a, b, v; long dur, delay; AnimatorUpdateListener l;
 public static ValueAnimator ofFloat(float... f) { ValueAnimator x = new ValueAnimator(); x.a = f[0]; x.b = f[1]; return x; }
 public void setStartDelay(long d) { delay = d; } public ValueAnimator setDuration(long d) { dur = d; return this; } public void setInterpolator(Object o) {} public void addUpdateListener(AnimatorUpdateListener x) { l = x; }
 public void removeAllUpdateListeners() { l = null; } public void cancel() { live.remove(this); } public void start() { live.add(this); } public Object getAnimatedValue() { return v; }
 /** Move every running animation to this many milliseconds after its start. */
 public static void seek(long ms) { for (ValueAnimator x : new java.util.ArrayList<>(live)) if (ms >= x.delay && x.l != null) { x.v = x.a + (x.b - x.a) * Math.min(1f, (ms - x.delay) / (float) x.dur); x.l.onAnimationUpdate(x); } } }