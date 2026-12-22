package toaster.hp.shipsystems;

import java.awt.Color;
import java.util.EnumSet;

import com.fs.starfarer.UIColors;
import com.fs.starfarer.api.combat.*;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.ShipSystemAPI.SystemState;
import com.fs.starfarer.api.combat.ShipwideAIFlags.AIFlags;
import com.fs.starfarer.api.impl.combat.BaseShipSystemScript;
import com.fs.starfarer.api.util.FaderUtil;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.api.combat.WeaponAPI.WeaponType;
import com.fs.starfarer.api.util.WeightedRandomPicker;
import org.apache.log4j.Logger;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;
import org.magiclib.util.MagicMisc;
import toaster.hp.campaign.ids.ShipSystems;
import toaster.hp.campaign.ids.HPTags;
import toaster.hp.campaign.ids.Weapons;

import static org.lazywizard.lazylib.combat.WeaponUtils.aimTowardsPoint;

/**
 *
 */
public class DroneOverdriveScript extends BaseShipSystemScript {
    private static final Logger log = Global.getLogger(DroneOverdriveScript.class);

    protected static String ID = ShipSystems.DRONE_OVERDRIVE;
    /// Matches the ID in ship_systems.csv.
    protected static String WEAP_COMM_ARRAY_KEY = "$" + ID + "_COMMS_ARRAY_SLOT";
    /// Used to store the comms array slot on the ship so we don't keep looking it up.
    protected static String ACTIVE_DATA_KEY_ROOT = "$" + ID + "_ACTIVE_DATA_";
    protected static float MAX_SYSTEM_RANGE = 1500f;
    /// Maximum range the system can be used over.
    protected static float MANUAL_MOUSE_RANGE = 100f;
    /// Area around the player's mouse to check for valid targets,

    // --------------------------------
    // Static values for sounds
    // --------------------------------
    protected static final String SHIP_USE_SOUND = "energy_lash_fire";
    /// Sound that plays when a ship fires the system
    protected static final String TARGET_HIT_SOUND = "system_ammo_feeder";
    /// Sound that plays on the ship being affected
    protected static final String TARGET_LOOP_SOUND = "construction_swarm_loop";
    ///  Sound that loops on the ship being affected.

    // --------------------------------
    // Static values for target buffs
    // --------------------------------
    protected static final float BONUS_MISSILE_REGEN_MULT = 1.0f;
    protected static final float BONUS_MISSILE_ROF_MULT = 1.0f;
    protected static final float BONUS_BALLISTIC_ROF_MULT = 1.0f;
    protected static final float BONUS_BALLISTIC_FLUX_MULT = 0.5f;
    protected static final float BONUS_EXPLOSION_SCALE = 2.0f;

    // --------------------------------
    // Static values for target visuals
    // --------------------------------
    protected static final Color JITTER_COLOUR = UIColors.TASKLINE_RED;
    protected static final float JITTER_OVER_INTENSITY_MULT = 0.25f;
    protected static final float JITTER_UNDER_INTENSITY_MULT = 0.4f;
    protected static final float JITTER_UNDER_SHIP_RADIUS_MULT = 0.25f;
    protected static final int JITTER_UNDER_COPIES = 45;

    protected static final float SMOKE_RANGE_SHIP_RADIUS_MULT = 0.7f;
    /// Multiplier on the ship's collision radius to spawn smoke clouds over
    protected static final float SMOKE_SIZE_SHIP_RADIUS_MULT_START = 0.1f;
    /// How large should smoke clouds be to begin with, in terms of the target's collision radius?
    protected static final float SMOKE_SIZE_SHIP_RADIUS_MULT_END = 0.15f;
    /// How large should smoke clouds end up, in terms of the target's collision radius?
    protected static final float SMOKE_DURATION = 0.5f;
    /// How long should a particle of smoke last?
    protected static final Color SMOKE_COLOUR = new Color(100, 50, 50, 75);
    /// What colour should smoke particles be?
    protected static final float SMOKE_CHANCE_PER_SECOND_PER_HULLSIZE_MAX = 10f;
    /// Checked per frame, what are the odds a smoke cloud should spawn? Bigger ships spawn more.

    protected static final float WEAPON_GLOW_SCALE = 0.5f;

    // --------------------------------
    // Static values for displayed text
    // --------------------------------
    public static final String FLOATING_TEXT = Global.getSettings().getString(ID, "hit_text");  /// The text shown over the system's target.
    public static final String INFO_TEXT_READY = Global.getSettings().getString(ID, "info_ready");  /// The system info text shown when it's ready to use.
    public static final String INFO_TEXT_OUT_OF_RANGE = Global.getSettings().getString(ID, "info_out_of_range");  /// The system info text shown when the mouse is out of range.
    public static final String INFO_TEXT_NO_TARGET = Global.getSettings().getString(ID, "info_no_target");  /// The system info text shown when there's no target.

    /**
     *
     * @param other  The ship to get the data for.
     * @return      The key to find in the engine customdata.
     */
    protected String getActiveDataKey(ShipAPI other) {
        return ACTIVE_DATA_KEY_ROOT + other.getId();
    }

    /**
     * Stores the data for the overdrive effect.
     */
    public class DroneOverdriveData {
        public DroneOverdriveData(ShipAPI target, ShipSystemAPI system) {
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
    public void apply(MutableShipStatsAPI stats, final String id, State state, float effectLevel) {
        ShipAPI ship, target = null;
        if (stats.getEntity() instanceof ShipAPI) {
            ship = (ShipAPI) stats.getEntity();
        } else {
            return;
        }

        // Get the things we'll need repeatedly
        ShipSystemAPI system = ship.getSystem();
        DroneOverdriveData data = null;
        CombatEngineAPI engine = Global.getCombatEngine();

        if (engine.getCustomData().containsKey(getActiveDataKey(ship))) {
            // We already have data for this ship, so progress on to the everyframe stuff
            data = (DroneOverdriveData) engine.getCustomData().get(getActiveDataKey(ship));

        } else {
            // We don't have data for this activation, so set it up first
            data = new DroneOverdriveData(target, system);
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
                    if (weapon.getSpec().getTags().contains(HPTags.COMM_ARRAY)) {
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

                data.target.turnOnTravelDrive(system.getChargeUpDur());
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
                target, JITTER_COLOUR, effectLevel * JITTER_UNDER_INTENSITY_MULT,
                JITTER_UNDER_COPIES, effectLevel * JITTER_UNDER_SHIP_RADIUS_MULT * ship.getCollisionRadius()
        );
        data.target.setExplosionScale(effectLevel * BONUS_EXPLOSION_SCALE);
        data.target.setWeaponGlow(effectLevel * WEAPON_GLOW_SCALE, JITTER_COLOUR, EnumSet.of(WeaponType.BALLISTIC, WeaponType.MISSILE));

        // If the system is ramping up or fully-on, the ship should start smoking
        if (state == State.IN || state == State.ACTIVE) {
            if (Math.random() < elapsed * SMOKE_CHANCE_PER_SECOND_PER_HULLSIZE_MAX * data.target.getHullSize().ordinal() * data.faderUtil.getBrightness()) {
                engine.addNebulaParticle(
                        Misc.getPointWithinRadius(
                                data.target.getLocation(),
                                data.target.getCollisionRadius() * SMOKE_RANGE_SHIP_RADIUS_MULT
                        ),
                        new Vector2f(0, 0),
                        data.target.getCollisionRadius() * SMOKE_SIZE_SHIP_RADIUS_MULT_START,
                        data.target.getCollisionRadius() * SMOKE_SIZE_SHIP_RADIUS_MULT_END,
                        0.1f,
                        0.9f,
                        SMOKE_DURATION,
                        SMOKE_COLOUR
                );
            }
            Global.getSoundPlayer().playLoop(
                    TARGET_LOOP_SOUND, data.target, 1f, 1f,
                    data.target.getLocation(), data.target.getVelocity()
            );
        }

        // If the system is ramping up or down, we need to modify the target's stats
        if (state == State.IN || state == State.OUT) {
            MutableShipStatsAPI target_stats = data.target.getMutableStats();
            target_stats.getMissileAmmoRegenMult().modifyMult(id, effectLevel * BONUS_MISSILE_REGEN_MULT);
            target_stats.getMissileRoFMult().modifyMult(id, effectLevel * BONUS_MISSILE_ROF_MULT);
            target_stats.getBallisticRoFMult().modifyMult(id, effectLevel * BONUS_BALLISTIC_ROF_MULT);
            target_stats.getBallisticWeaponFluxCostMod().modifyMult(id, 1f - effectLevel * BONUS_BALLISTIC_FLUX_MULT);
        }
    }

    /**
     * Called at the end of fade-out
     *
     * @param stats     The mutable stats of the current ship. Unused.
     * @param id        The id of this system, for modifiers.
     */
	public void unapply(MutableShipStatsAPI stats, String id) {
        CombatEngineAPI engine = Global.getCombatEngine();
        ShipAPI ship = (ShipAPI) stats.getEntity();
        DroneOverdriveData data = null;
        if (engine.getCustomData().containsKey(getActiveDataKey(ship))) {
            data = (DroneOverdriveData) engine.getCustomData().remove(getActiveDataKey(ship));
        } else {
            return;
        }

        data.target.setExplosionScale(1f);
        data.target.setWeaponGlow(0, Color.BLACK, EnumSet.of(WeaponType.BALLISTIC, WeaponType.MISSILE));

        MutableShipStatsAPI target_stats = data.target.getMutableStats();
        target_stats.getMissileAmmoRegenMult().unmodify(id);
        target_stats.getMissileRoFMult().unmodify(id);
        target_stats.getBallisticRoFMult().unmodify(id);
        target_stats.getBallisticWeaponFluxCostMod().unmodify(id);

        engine.getCustomData().remove(getActiveDataKey(ship));
	}

    /**
     * Gets the info text shown when the system is ready to be used
     *
     * @param system    The system being used.
     * @param ship      The ship the system is on.
     * @return          The text shown next to the system bar.
     */
	@Override
	public String getInfoText(ShipSystemAPI system, ShipAPI ship) {
		if (system.isOutOfAmmo()) return null;
		if (system.getState() != SystemState.IDLE) return null;
		
		ShipAPI target = findTarget(ship);
		if (target != null) {
            // We'll have the targeting dish swivel to face the target
            if (ship.getCustomData().containsKey(WEAP_COMM_ARRAY_KEY)) {
                // We know what slot the array is in, and want to pivot it
                WeaponAPI weapon = (WeaponAPI) ship.getCustomData().get(WEAP_COMM_ARRAY_KEY);
                aimTowardsPoint(weapon, target.getLocation(), Global.getCombatEngine().getElapsedInLastFrame());

            } else {
//                log.info("Looking for weapon");
                for (WeaponAPI weapon: ship.getAllWeapons()) {
//                    log.info("Weapon is: "+weapon.getSpec().getWeaponId()+", compared to: "+Weapons.COMM_ARRAY);
                    if (weapon.getSpec().getWeaponId().equals(Weapons.COMM_ARRAY)) {
                        ship.setCustomData(WEAP_COMM_ARRAY_KEY, weapon);
                    }
                }
            }

            if (isInRange(ship, target)) {
                return INFO_TEXT_READY;
            } else {
                return INFO_TEXT_OUT_OF_RANGE;
            }
		} else {
            return INFO_TEXT_NO_TARGET;
        }
	}

    /**
     * Is a given ship in range of the system?
     *
     * @param ship      The ship this system is on.
     * @param target    The potential target.
     * @return          Whether the other ship is in range.
     */
	public static boolean isInRange(ShipAPI ship, ShipAPI target) {
		float range = getMaxRange(ship);
		float dist = Misc.getDistance(ship.getLocation(), target.getLocation());
		float radSum = ship.getCollisionRadius() + target.getCollisionRadius();
		return dist <= range + radSum;
	}

    /**
     * Is a given ship a valid target for the ship system?
     *
     * @param ship      The ship this system is on.
     * @param other     The potential target.
     * @return          Whether the other ship is a valid target.
     */
	public static boolean isValidTarget(ShipAPI ship, ShipAPI other) {
		if (other == null) return false;
		if (other.isHulk() || other.getOwner() != ship.getOwner()) return false;
        if (other.getFluxTracker().isOverloadedOrVenting()) return false;
        if (other == Global.getCombatEngine().getPlayerShip()) return false;
        if (!other.getHullSpec().hasTag(HPTags.DERELICT)) return false;
		return true;
	}

    /**
     * If the ship's AI, has the AI set a target? If it's the player ship, have they set a target/mouse-overed near one?
     *
     * @param ship  The ship the overdrive is running on.
     * @return      The other ship that's the most worthwhile to run the overdrive on.
     */
	protected ShipAPI findTarget(ShipAPI ship) {
        if (ship == Global.getCombatEngine().getPlayerShip()) {
            if (ship.getShipTarget() != null && isValidTarget(ship, ship.getShipTarget())) return ship.getShipTarget();

            WeightedRandomPicker<ShipAPI> picker = new WeightedRandomPicker<ShipAPI>();
            for (ShipAPI other: CombatUtils.getShipsWithinRange(ship.getMouseTarget(), MANUAL_MOUSE_RANGE)) {
                if (isValidTarget(ship, other)) picker.add(other, other.getDeployCost());
            }
            return picker.getItemWithHighestWeight();

        } else {
            return (ShipAPI) ship.getAIFlags().getCustom(AIFlags.TARGET_FOR_SHIP_SYSTEM);
		}
	}

    /**
     * Can the system be triggered?
     *
     * @param system    The system being checked.
     * @param ship      The ship the system is on.
     * @return          Whether there's a valid target to use the system.
     */
	@Override
	public boolean isUsable(ShipSystemAPI system, ShipAPI ship) {
		ShipAPI target = findTarget(ship);
		return target != null && isInRange(ship, target);
	}

    /**
     * Gets the range at which the effect can run.
     *
     * @param ship  The ship to check range on.
     * @return      The range, scaled by abilities if applicable.
     */
	public static float getMaxRange(ShipAPI ship) {
		if (ship == null) return MAX_SYSTEM_RANGE;
		return ship.getMutableStats().getSystemRangeBonus().computeEffective(MAX_SYSTEM_RANGE);
	}
}
