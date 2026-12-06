package toaster.hp.shipsystems;

import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipwideAIFlags.AIFlags;
import com.fs.starfarer.api.util.IntervalUtil;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Checks friendly ships to see if they would benefit from use of this system
 */
@SuppressWarnings("unused")
public class DroneOverdriveAI implements ShipSystemAIScript {
    public static final float TARGET_SCORE_MINIMUM = 5f;
    /// The minimum 'adjusted' DP of target to use the system on.

	protected ShipAPI ship;  /// The ship this system is mounted on.
	protected CombatEngineAPI engine;  /// The combat engine
    protected ShipwideAIFlags flags;  /// The AI flags for the ship this system is on.
    protected ShipSystemAPI system;  /// The spec for this system.
	
	private IntervalUtil tracker = new IntervalUtil(0.5f, 1f);  /// The interval between AI evaluations.
    private float sinceLast = 0f;  /// Time since the system last ran

    /**
     * Initialises the system AI with the values for this ship.
     * (Why isn't this in the constructor?)
     *
     * @param ship The ship this system is mounted on.
     * @param system The system spec.
     * @param flags The ship's AI flags.
     * @param engine The combat engine.
     */
	public void init(ShipAPI ship, ShipSystemAPI system, ShipwideAIFlags flags, CombatEngineAPI engine) {
		this.ship = ship;
		this.flags = flags;
		this.engine = engine;
		this.system = system;
	}

    /**
     * Called every frame and periodically tries to find a target.
     *
     * @param amount                The amount of time since the last frame.
     * @param missileDangerDir      The direction, if any, of inbound missiles.
     * @param collisionDangerDir    The direction, if any of potential collision.
     * @param target                The ship's current target.
     */
	public void advance(float amount, Vector2f missileDangerDir, Vector2f collisionDangerDir, ShipAPI target) {
		tracker.advance(amount);
		sinceLast += amount;
		
		if (tracker.intervalElapsed()) {
			if (system.getCooldownRemaining() > 0) return;
			if (system.isOutOfAmmo()) return;
			if (system.isActive()) return;

            // --------------------------------
            // Evaluate possible targets
            // --------------------------------
            ShipAPI systemTarget = null;
            float targetScore, bestScore = -1f;

            for (ShipAPI other: CombatUtils.getShipsWithinRange(ship.getLocation(), getSystemRange(ship))) {
               targetScore = getPotentialTargetScore(ship, other);
                if (targetScore > bestScore) {
                    bestScore = targetScore;
                    systemTarget = target;
                }
            }
			if (bestScore >= TARGET_SCORE_MINIMUM) {
                ship.getAIFlags().setFlag(AIFlags.TARGET_FOR_SHIP_SYSTEM, 1f, systemTarget);
				ship.useSystem();
				sinceLast = 0f;
			}
		}
	}

    /**
     * Gets the maximum range of this ship's system.
     *
     * @param ship  The ship this system is on.
     * @return      The maximum range of the system.
     */
    public static float getSystemRange(ShipAPI ship) {
        return DroneOverdriveScript.getMaxRange(ship);
    }

    /**
     * Calculates a score for the utility of the system on a given ship.
     *
     * @param ship  The ship this system is on.
     * @param other The friendly ship this should check.
     * @return      How worthwhile it is for the target to use their system
     */
    public static float getPotentialTargetScore(ShipAPI ship, ShipAPI other) {
        if (!DroneOverdriveScript.isValidTarget(ship, other)) return -1;

        ShipwideAIFlags otherFlags = other.getAIFlags();
        // Check for friendly ships that are in position to capitalise on this
        float otherScore = other.getDeployCost();
        if (otherFlags.hasFlag(AIFlags.MAINTAINING_STRIKE_RANGE)) otherScore *= 1.5f;
        if (otherFlags.hasFlag(AIFlags.BACKING_OFF)) otherScore *= 0.5f;
        if (otherFlags.hasFlag(AIFlags.AUTO_FIRING_AT_PHASE_SHIP)) return 0f;

        if (other.getShipTarget() != null) {
            ShipAPI otherTarget = other.getShipTarget();
            if (other.getFluxTracker().getFluxLevel() > 0.8f) otherScore *= 1.5f;

            ShipwideAIFlags otherTargetFlags = otherTarget.getAIFlags();
            if (otherTargetFlags.hasFlag(AIFlags.SAFE_VENT)) return 0f;
            if (otherTargetFlags.hasFlag(AIFlags.NEEDS_HELP)) otherScore *= 1.5f;
            if (otherTargetFlags.hasFlag(AIFlags.RUN_QUICKLY)) otherScore *= 1.5f;
        }
        return otherScore;
    }
}
