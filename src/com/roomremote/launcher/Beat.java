package com.roomremote.launcher;

import android.view.animation.AnimationUtils;

/**
 * Keeps everything that moves to about 30 steps a second, all on the same frames, so this slow TV has every other
 * frame free and the remote stays quick. Animators in one frame see the same time, so they agree without talking.
 */
final class Beat {
    private long last = -1;

    void reset() { last = -1; }

    /** True if this frame should be skipped. */
    boolean skip() {
        long beat = AnimationUtils.currentAnimationTimeMillis() / 33;
        if (beat == last) return true;
        last = beat;
        return false;
    }
}
