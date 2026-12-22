package toaster.hp.shipsystems;

import com.fs.starfarer.UIColors;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipSystemAPI.SystemState;
import com.fs.starfarer.api.combat.ShipwideAIFlags.AIFlags;
import com.fs.starfarer.api.combat.WeaponAPI.WeaponType;
import com.fs.starfarer.api.impl.campaign.skills.CombatEndurance;
import com.fs.starfarer.api.impl.combat.BaseShipSystemScript;
import com.fs.starfarer.api.util.FaderUtil;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.api.util.WeightedRandomPicker;
import com.fs.starfarer.ui.impl.V;
import org.apache.log4j.Logger;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;
import org.magiclib.util.MagicMisc;
import org.magiclib.util.MagicRender;
import org.magiclib_fork.combat.MagicPointSampler;
import toaster.hp.campaign.ids.HPTags;
import toaster.hp.campaign.ids.ShipSystems;
import toaster.hp.campaign.ids.Weapons;

import java.awt.*;

/**
 *
 */
@SuppressWarnings("unused")
public class DroneReinforcementScript extends DroneOverdriveScript {
    private static final Logger log = Global.getLogger(DroneReinforcementScript.class);

    protected static String ID = ShipSystems.DRONE_REINFORCEMENT;
    /// Used to store the comms array slot on the ship so we don't keep looking it up.
    protected static String ACTIVE_DATA_KEY_ROOT = "$" + ID + "_ACTIVE_DATA_";

    // --------------------------------
    // Static values for sounds
    // --------------------------------
    protected static final String SHIP_USE_SOUND = "energy_lash_fire";
    /// Sound that plays when a ship fires the system
    protected static final String TARGET_HIT_SOUND = "ui_acquired_hullmod";
    /// Sound that plays on the ship being affected
    protected static final String TARGET_LOOP_SOUND = "construction_swarm_loop";
    ///  Sound that loops on the ship being affected.

    // --------------------------------
    // Static values for target buffs
    // --------------------------------
    protected static final float BONUS_ACCELERATION_MULT = 3.0f;
    protected static final float BONUS_TURN_ACCELERATION_MULT = 3.0f;
    protected static final float BONUS_TURN_RATE_MULT = 2.0f;
    protected static final float BONUS_HULL_DAMAGE_TAKEN_MULT = 0.66f;
    protected static final float BONUS_ARMOUR_DAMAGE_TAKEN_MULT = 0.66f;
    protected static final float BONUS_HULL_REGEN_PER_SEC = 3.0f;
    protected static final float BONUS_HULL_REGEN_MAX = 0.5f;

    // --------------------------------
    // Static values for target visuals
    // --------------------------------
    protected static final Color JITTER_COLOUR = UIColors.TASKLINE_GREEN;
    protected static final float ZAP_CHANCE_PER_SECOND_PER_HULLSIZE_MAX = 0.65f;
    protected static final String ZAP_SPRITE = "graphics/fx/particlealpha32sq.png";
    /// Checked per frame, what are the odds a hit particle should spawn? Bigger ships spawn more.

    // --------------------------------
    // Static values for displayed text
    // --------------------------------
    public static final String FLOATING_TEXT = Global.getSettings().getString(ID, "hit_text");  /// The text shown over the system's target.

    /**
     *
     * @param other  The ship to get the data for.
     * @return      The key to find in the engine customdata.
     */
    protected String getActiveDataKey(ShipAPI other) {
        return ACTIVE_DATA_KEY_ROOT + other.getId();
    }

    /**
     * Stores the data for the reinforcement effect.
     */
    public class DroneReinforcementData {
        public DroneReinforcementData(ShipAPI target, ShipSystemAPI system) {
            this.target = target;
            this.faderUtil = new FaderUtil(
                    0,
                    system.getChargeUpDur()+system.getChargeActiveDur(),
                    system.getChargeDownDur(),
                    false, true
            );
            faderUtil.fadeIn();
        }
        public FaderUtil faderUtil;
        public ShipAPI target = null;
        public State lastState = State.IDLE;
    }

    /**
     * Called every frame to update the target data to apply to the targeted ship.
     *
     * @param stats         The stats of the ship the system is on.
     * @param id            The id of this system, for modifiers.
     * @param state         The state of the system (IN/OUT/ACTIVE/IDLE/COOLDOWN).
     * @param effectLevel   The effect level, from 0-1 when IN, 1 when ACTIVE, then 1-0 when OUT.
     */
    @Override
    public void apply(MutableShipStatsAPI stats, final String id, State state, float effectLevel) {
        ShipAPI ship, target = null;
        if (stats.getEntity() instanceof ShipAPI) {
            ship = (ShipAPI) stats.getEntity();
        } else {
            return;
        }

        // Get the things we'll need repeatedly
        ShipSystemAPI system = ship.getSystem();
        DroneReinforcementData data = null;
        CombatEngineAPI engine = Global.getCombatEngine();

        if (engine.getCustomData().containsKey(getActiveDataKey(ship))) {
            // We already have data for this ship, so progress on to the everyframe stuff
            data = (DroneReinforcementData) engine.getCustomData().get(getActiveDataKey(ship));

        } else {
            // We don't have data for this activation, so set it up first
            data = new DroneReinforcementData(target, system);
            engine.getCustomData().put(getActiveDataKey(ship),data);

            if (ship == Global.getCombatEngine().getPlayerShip()) {
                data.target = findTarget(ship);
            } else {
                data.target = (ShipAPI) ship.getAIFlags().getCustom(AIFlags.TARGET_FOR_SHIP_SYSTEM);
            }
        }

        // If the state changed (i.e. from idle to in/in to active/active to out)
        if (data.lastState != state) {
            if (state == State.IN) {
                Global.getSoundPlayer().playSound(
                        TARGET_HIT_SOUND, 0.95f + (float) Math.random() * 0.05f, 1f,
                        data.target.getLocation(),
                        data.target.getVelocity()
                );

                Vector2f firePoint = ship.getLocation();
                for (WeaponAPI weapon: ship.getAllWeapons()) {
                    if (weapon.getId().equals(Weapons.COMM_ARRAY)) {
                        weapon.getSlot().setAngle(Misc.normalizeAngle(
                                ship.getFacing() + MagicMisc.getAngleToAnotherShip(ship, data.target))
                        );
                        firePoint = weapon.getSlot().computePosition(ship);
                    }
                }

                EmpArcEntityAPI.EmpArcParams params = new EmpArcEntityAPI.EmpArcParams();
                params.segmentLengthMult = 8f;
                params.zigZagReductionFactor = 0.15f;
                params.fadeOutDist = 500f;
                params.minFadeOutMult = 2f;
                params.flickerRateMult = 0.3f;

                EmpArcEntityAPI arc = (EmpArcEntityAPI) engine.spawnEmpArcVisual(
                        firePoint, ship,
                        data.target.getLocation(), data.target,
                        100f,
                        JITTER_COLOUR,
                        Color.WHITE,
                        params
                );
                arc.setTargetToShipCenter(firePoint, data.target);
                arc.setCoreWidthOverride(50f);
                arc.setSingleFlickerMode(true);
                //arc.setFadedOutAtStart(true);
                Global.getSoundPlayer().playSound(
                        SHIP_USE_SOUND, 1f, 1f, ship.getLocation(), ship.getVelocity()
                );

                data.target.getMutableStats().getMaxCombatHullRepairFraction().modifyFlat(id, 0.5f);
                data.target.getFluxTracker().showOverloadFloatyIfNeeded(
                        FLOATING_TEXT, Misc.getHighlightColor(), 4f, true
                );
            }
            data.lastState = state;
        }
        if (data.target == null) return;

        float elapsed = engine.getElapsedInLastFrame();
        data.faderUtil.advance(elapsed);
        data.target.setJitter(
                data.target, JITTER_COLOUR, effectLevel * JITTER_OVER_INTENSITY_MULT,
                1, 0
        );
        data.target.setJitterUnder(
                data.target, JITTER_COLOUR, effectLevel * JITTER_UNDER_INTENSITY_MULT,
                JITTER_UNDER_COPIES, effectLevel * JITTER_UNDER_SHIP_RADIUS_MULT * data.target.getCollisionRadius()
        );

        // If the system is ramping up or fully-on, the ship should start glowing
        switch (state) {
            case IN, ACTIVE:
//                if (Math.random() < elapsed * ZAP_CHANCE_PER_SECOND_PER_HULLSIZE_MAX * data.target.getHullSize().ordinal()) {
//                    Vector2f offsetVector = new Vector2f();
//                    offsetVector = Misc.rotateAroundOrigin(
//                            Vector2f.sub(MagicPointSampler.getInternalPoint(data.target), data.target.getLocation(), offsetVector),
//                            90f
//                    );

//                    MagicRender.objectspace(
//                            Global.getSettings().getSprite(ID, "zap_glow"),
//                            data.target,  // Anchor
//                            offsetVector,  // Offset from centre
//                            new Vector2f(),  // Velocity
//                            new Vector2f(18f, 18f), new Vector2f(),  // Size & growth
//                            0f, 0f,
//                            true,
//                            Color.WHITE, false, 0f, 0f,
//                            0.5f, 0.5f, 0.15f,
//                            0.15f, 0.15f, 0.15f, true, CombatEngineLayers.ABOVE_SHIPS_LAYER
//                    );
//                    float angle;
//                    int num_sparks = MathUtils.getRandomNumberInRange(1, 4);
//                    for (int i=0; i < num_sparks; i++) {
//                        angle = MathUtils.getRandomNumberInRange(0, 360f);
//                        Vector2f size = new Vector2f(6f, 16f);
//                        Vector2f speed = new Vector2f(0f, 32f);
//
//                        MagicRender.objectspace(
//                                Global.getSettings().getSprite(ID, "zap_glow"),
//                                data.target,  // Anchor
//                                offsetVector,  // Offset from centre
//                                Misc.rotateAroundOrigin(speed, angle),  // Velocity
//                                Misc.rotateAroundOrigin(size, angle), new Vector2f(),  // Size & growth
//                                angle, 0f,
//                                false,
//                                Color.WHITE, false, 0f, 0f,
//                                0.0f, 0.0f, 0f,
//                                0.1f, 0f, 0.3f, true,
//                                CombatEngineLayers.ABOVE_SHIPS_AND_MISSILES_LAYER
//                        );
//                    }
//                }
                Global.getSoundPlayer().playLoop(
                        TARGET_LOOP_SOUND, data.target, 1f, 1f,
                        data.target.getLocation(), data.target.getVelocity()
                );
                data.target.getEngineController().forceShowAccelerating();
        }

        switch (state) {
            case IN, OUT:
                MutableShipStatsAPI target_stats = data.target.getMutableStats();
                target_stats.getHullCombatRepairRatePercentPerSecond().modifyFlat(id, effectLevel * BONUS_HULL_REGEN_PER_SEC);
                target_stats.getMaxCombatHullRepairFraction().modifyFlat(id, effectLevel * BONUS_HULL_REGEN_MAX);
                target_stats.getHullDamageTakenMult().modifyMult(id, BONUS_HULL_DAMAGE_TAKEN_MULT);
                target_stats.getArmorDamageTakenMult().modifyMult(id, BONUS_ARMOUR_DAMAGE_TAKEN_MULT);
                target_stats.getAcceleration().modifyMult(id, BONUS_ACCELERATION_MULT);
                target_stats.getTurnAcceleration().modifyMult(id, BONUS_TURN_ACCELERATION_MULT);
                target_stats.getMaxTurnRate().modifyMult(id, BONUS_TURN_RATE_MULT);
        }
    }

    /**
     * Called at the end of fade-out
     *
     * @param stats     The mutable stats of the current ship. Unused.
     * @param id        The id of this system, for modifiers.
     */
    @Override
	public void unapply(MutableShipStatsAPI stats, String id) {
        CombatEngineAPI engine = Global.getCombatEngine();
        ShipAPI ship = (ShipAPI) stats.getEntity();
        DroneReinforcementData data = null;
        if (engine.getCustomData().containsKey(getActiveDataKey(ship))) {
            data = (DroneReinforcementData) engine.getCustomData().remove(getActiveDataKey(ship));
        } else {
            return;
        }

        MutableShipStatsAPI target_stats = data.target.getMutableStats();
        target_stats.getHullCombatRepairRatePercentPerSecond().unmodify(id);
        target_stats.getMaxCombatHullRepairFraction().unmodify(id);
        target_stats.getHullDamageTakenMult().unmodify(id);
        target_stats.getArmorDamageTakenMult().unmodify(id);
        target_stats.getMaxTurnRate().unmodify(id);
        target_stats.getAcceleration().unmodify(id);
        target_stats.getTurnAcceleration().unmodify(id);
        engine.getCustomData().remove(getActiveDataKey(ship));
	}
}
