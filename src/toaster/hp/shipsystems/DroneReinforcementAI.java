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
public class DroneReinforcementAI extends DroneOverdriveAI {
    /**
     * Gets the maximum range of this ship's system.
     *
     * @param ship  The ship this system is on.
     * @return      The maximum range of the system.
     */
    public static float getSystemRange(ShipAPI ship) {
        return DroneReinforcementScript.getMaxRange(ship);
    }

    /**
     * Calculates a score for the utility of the system on a given ship.
     *
     * @param ship  The ship this system is on.
     * @param other The friendly ship this should check.
     * @return      How worthwhile it is for the target to use their system
     */
    public static float getPotentialTargetScore(ShipAPI ship, ShipAPI other) {
        if (!DroneReinforcementScript.isValidTarget(ship, other)) return 0f;

        float otherScore = other.getDeployCost();
        otherScore *= 3f * (2f - other.getHullLevel());

        ShipwideAIFlags otherFlags = other.getAIFlags();
        if (otherFlags.hasFlag(AIFlags.NEEDS_HELP)) otherScore *= 2.0f;
        if (otherFlags.hasFlag(AIFlags.BACKING_OFF)) otherScore *= 2.0f;
        if (otherFlags.hasFlag(AIFlags.HAS_INCOMING_DAMAGE)) otherScore *= 2.0f;
        if (otherFlags.hasFlag(AIFlags.IN_CRITICAL_DPS_DANGER)) otherScore *= 3.0f;
        return otherScore;
    }
}
