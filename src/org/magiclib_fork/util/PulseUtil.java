package org.magiclib_fork.util;


import com.fs.starfarer.api.util.FaderUtil;
import org.lazywizard.lazylib.MathUtils;
import org.magiclib.util.MagicAnim;

/**
 * A modified FaderUtil that repeatedly cycles up and down until it hits the time limit.
 */
public class PulseUtil {
    protected boolean stopPulsing = false;
    protected float elapsed;
    protected float period;
    protected int cycleMax;
    protected int cycle;

    protected float brightness;
    protected float minBrightness;
    protected float minBrightnessTarget = 0;
    protected float minBrightnessTargetTime = 0;
    protected float periodPerCycleMult = 1;

    /**
     * Creates a regular FaderUtil, but automatically sets it to bounce up and down.
     *
     * @param period            The period of a cycle (i.e. to peak and back).
     * @param cycles            How long the cycler should run before it starts fading out permanently.
     */
    public PulseUtil(float period, int cycles) {
        this.period = period;
        this.cycleMax = cycles - 1;
    }

    /**
     * Advances the pulse.
     *
     * @param amount    How much time, in seconds, has passed since the last call.
     */
    public void advance(float amount) {
        if(stopPulsing) return;

        this.elapsed += amount;

        if (this.elapsed <= this.minBrightnessTargetTime) {
            this.minBrightness = this.minBrightnessTarget * this.minBrightnessTargetTime / this.elapsed;
        } else {
            this.minBrightness = this.minBrightnessTarget;
        }

        this.brightness = MagicAnim.smoothReturnNormalizeRange(
                MagicAnim.cycle(this.elapsed, 0, this.period),0, this.period
        );

        if (this.cycle != (int) (this.elapsed / this.period)) {
            this.cycle = (int) (this.elapsed / this.period);
            this.period *= periodPerCycleMult;
            if (this.cycle == this.cycleMax) stopPulsing = true;
        }
    }

    public float getElapsed() { return this.elapsed; }
    public int getCycle() { return this.cycle; }

    public void setMinBrightnessGrowth(float minBrightnessTarget, float targetTime) {
        this.minBrightnessTarget = minBrightnessTarget;
        this.minBrightnessTargetTime = targetTime;
    }

    public float getPeriodPerCycleMult() { return this.periodPerCycleMult; }
    public void setPeriodPerCycleMult(float value) { this.periodPerCycleMult = value; }

    /**
     * Scales the brightness by the current cycle.
     *
     * @return  Brightness adjusted for current cycle.
     */
    public float getBrightness() {
        return MathUtils.clamp(
                this.brightness, this.minBrightness, 1
        );
    }
}
