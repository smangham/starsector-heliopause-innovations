package org.magiclib_fork.util;

import com.fs.starfarer.api.util.IntervalUtil;

/**
 * Version of IntervalUtil where the interval grows or shrinks each time as $I_{n+1} = $I_{0} * $f_{scaling}^{n}$.
 */
public class MagicScalingIntervalUtil extends IntervalUtil {
    protected float intervalScale = 1;
    /// How to multiply the interval range when it elapses. <1 causes it to shrink, >1 causes it to grow.
    protected int intervalNumber = 0;
    /// How many intervals have passed since we started

    public MagicScalingIntervalUtil(float minInterval, float maxInterval, float intervalScale) {
        super(minInterval, maxInterval);
        this.intervalScale = intervalScale;
    }

    /**
     * Before we go onto the next interval, we scale the size of it.
     */
    public void nextInterval() {
        setInterval(getMinInterval() * intervalScale, getMaxInterval() * intervalScale);
        super.nextInterval();
    }

}
