package toaster.hp.hullmods;

import com.fs.starfarer.api.GameState;
import com.fs.starfarer.api.campaign.AICoreOfficerPlugin;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.characters.*;
import com.fs.starfarer.api.characters.LevelBasedEffect.ScopeDescription;
import com.fs.starfarer.api.characters.MutableCharacterStatsAPI.SkillLevelAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.*;
import com.fs.starfarer.UIColors;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.CombatFleetManagerAPI.AssignmentInfo;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.AICores;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.IntervalUtil;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.api.util.WeightedRandomPicker;
import org.apache.log4j.Logger;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.util.vector.Vector2f;
import org.magiclib.campaign.MagicCaptainBuilder;
import org.magiclib.util.MagicCampaign;
import toaster.hp.GhostUtil;
import toaster.hp.campaign.ids.*;
import toaster.hp.campaign.ids.HullMods;

import java.awt.*;
import java.util.Map;

/**
 * Hullmod script for installed Teleoperated mod
 */
public class Teleoperated extends BaseHullMod implements HullModEffect, HullModFleetEffect {
    private static final Logger log = Global.getLogger(Teleoperated.class);
    protected static final String ID = HullMods.TELEOPERATED;
    /// The hullmod ID, from hull_mods.csv.

    protected static final float DP_MULT = 0.75f;
    /// How much the DP cost of the ship should be reduced by.

    protected static final float INTERVALS_PER_SECOND = 2f;
    /// The number of times per second the ship's escort status should be checked.

    protected static final String TELEOPERATED_DATA_KEY = "$" + ID + "_data_key";
    ///  The ID in which the teleoperations data is stored on each teleoperated ship's customData.

    protected static final String INFO_TELEOPERATED_BY = Global.getSettings().getString(ID, "info_teleoperated_by");
    protected static final String INFO_UNAPPLICABLE_REASON = Global.getSettings().getString(ID, "info_unapplicable_reason");
    protected static final String INFO_NO_TELEOPERATOR = Global.getSettings().getString(ID, "info_no_teleoperator");

    /**
     * Returns parameters for the hullmod's description.
     *
     * @param index     The number of the param in the string.
     * @param hullSize  The size of the ship in question.
     * @return          The inner range, if 0.
     */
    @Override
    public String getDescriptionParam(int index, HullSize hullSize) {
        return switch (index) {
            case 0 -> Global.getSettings().getHullModSpec(HullMods.TELEOPERATED).getDisplayName();
            case 1 -> Math.round(100f*(1.0f - DP_MULT)) + "%";
            default -> null;
        };
    }

    /**
     * Returns whether the ship can be teleoperated.
     * 
     * @param ship  The ship to check.
     * @return      If the hullmod can be applied.
     */
	@Override
	public boolean isApplicableToShip(ShipAPI ship) {
		return getUnapplicableReason(ship) == null;
	}

    /**
     * Returns the reason why the ship can't be teleoperated.
     * 
     * @param ship  The ship to check.
     * @return      The message that it's not applicable if it's not a Domain drone.
     */
	@Override
	public String getUnapplicableReason(ShipAPI ship) {
		if (ship != null && !ship.getHullSpec().hasTag(HPTags.DERELICT)) {
			return INFO_UNAPPLICABLE_REASON;
		}
		return super.getUnapplicableReason(ship);
	}

    /**
     * Adds a warning to the hullmod description if there's no ships that can teleoperate this one.
     *
     * @param tooltip       The tooltip showing the description.
     * @param hullSize      The hullsize of the ship being checked.
     * @param ship          The ship being checked.
     * @param width         The width of the tooltip box.
     * @param isForModSpec  Whether this is for an actual hullmod, or a mod spec package.
     */
    @Override
    public void addPostDescriptionSection(TooltipMakerAPI tooltip, HullSize hullSize, ShipAPI ship, float width, boolean isForModSpec) {
        float opad = 10f;
        if (isInPlayerFleet(ship) && !TeleopsSuite.getFleetMembersWithHullmod(Global.getSector().getPlayerFleet().getFleetData()).isEmpty()) {
            tooltip.addPara(
                INFO_NO_TELEOPERATOR, opad, Misc.getNegativeHighlightColor(),
                Global.getSettings().getHullModSpec(HullMods.TELEOPS_SUITE).getDisplayName()
            );
        }
    }
    @Override
    public boolean withOnFleetSync() { return true; }

    /**
     * Checks the fleet to make any ships without the hullmod lose their fake captain on removal, and those that've had it added .
     *
     * @param fleet     The fleet this ship is in.
     */
    @Override
    public void onFleetSync(CampaignFleetAPI fleet) {
        for (FleetMemberAPI member: fleet.getFleetData().getMembersListCopy()) {
            if (member.getCaptain().hasTag(HPCommodities.TELEOPERATED_CORE)) {
                if (!member.getVariant().getHullMods().contains(HullMods.TELEOPERATED)) {
                    Misc.setUnremovable(member.getCaptain(), false);
                    member.setCaptain(null);
                }
            } else {
                if(member.getVariant().hasHullMod(HullMods.TELEOPERATED) || member.getHullSpec().isBuiltInMod(HullMods.TELEOPERATED)) {
                    PersonAPI person = Misc.getAICoreOfficerPlugin(HPCommodities.TELEOPERATED_CORE).createPerson(
                            HPCommodities.TELEOPERATED_CORE,
                            fleet.getFaction().getId(),
                            null
                    );
                    member.setCaptain(person);
                    Misc.setUnremovable(person, true);
                }
            }
        }
    }
    @Override
    public boolean withAdvanceInCampaign() { return false; }
    @Override
    public void advanceInCampaign(CampaignFleetAPI fleet) {  }

    /**
     * Reduces the DP cost for the ship, and (if this isn't a main menu mission) adds a dummy captain.
     *
     * @param hullSize  Size of the ship the hullmod is on.
     * @param stats     Persistent campaign-level stats for the ship the hullmod is on.
     * @param id        ID of the ship .
     */
    @Override
    public void applyEffectsBeforeShipCreation(HullSize hullSize, MutableShipStatsAPI stats, String id) {
        super.applyEffectsBeforeShipCreation(hullSize, stats, id);
        stats.getDynamic().getMod(Stats.DEPLOYMENT_POINTS_MOD).modifyMult(id, DP_MULT);
    }

    /**
     * Assigns a teleoperated ship to an operator, and sets the orders to escort them (or flee, if there's none).
     *
     * @param ship  The teleoperated ship.
     * @return      The ship operating them, if one exists.
     */
    public static @Nullable ShipAPI assignToTeleoperator(ShipAPI ship) {
        CombatEngineAPI engine = Global.getCombatEngine();
        CombatFleetManagerAPI fleetManager = engine.getFleetManager(ship.getOwner());
        Vector2f shipLocation = ship.getLocation();
        boolean anyOperators = false;

        DeployedFleetMemberAPI deployedShip = fleetManager.getDeployedFleetMember(ship);
        WeightedRandomPicker<DeployedFleetMemberAPI> pickerDeployedOperators = new WeightedRandomPicker<DeployedFleetMemberAPI>();

        for (DeployedFleetMemberAPI deployedIter: fleetManager.getDeployedCopyDFM()) {
            // Search the deployed ships to find if any can operate this drone, and if so which is closest.
            if (deployedIter.getShip().isAlive() && deployedIter.getShip().hasTag(HPTags.DRONE_TELEOPERATOR)) {
                pickerDeployedOperators.add(deployedIter, Misc.getDistanceSq(shipLocation, deployedIter.getShip().getLocation()));
                anyOperators = true;
            }
        }

        if (anyOperators) {
            // If there is a ship available to operate this drone
            DeployedFleetMemberAPI deployedOperator = pickerDeployedOperators.getItemWithHighestWeight();
            AssignmentInfo infoOperator = null;
            CombatTaskManagerAPI taskManager = fleetManager.getTaskManager(false);

            for (AssignmentInfo infoIter:taskManager.getAllAssignments()){
                if (infoIter.getTarget().equals(deployedOperator)){
                    infoOperator = infoIter;
                    break;
                }
            }
            if (infoOperator == null) {
                infoOperator = taskManager.createAssignment(CombatAssignmentType.DEFEND, deployedOperator, false);
                taskManager.setAssignmentWeight(infoOperator, 0f);
            }
            taskManager.giveAssignment(deployedShip, infoOperator, false);

            if (deployedOperator.getShip().getOriginalCaptain() != null) {
                PersonAPI captainOperator =  deployedOperator.getShip().getOriginalCaptain();
                PersonAPI captainShip = deployedShip.getShip().getCaptain();
                switch (captainOperator.getPersonalityAPI().getId()) {
                    case Personalities.TIMID -> captainShip.setPersonality(Personalities.CAUTIOUS);
                    case Personalities.CAUTIOUS -> captainShip.setPersonality(Personalities.STEADY);
                    case Personalities.STEADY -> captainShip.setPersonality(Personalities.AGGRESSIVE);
                    default -> captainShip.setPersonality(Personalities.RECKLESS);
                }
//                for (SkillLevelAPI skill: deployedOperator.getShip().getCaptain().getStats().getSkillsCopy()) {
//                    person.getStats().setSkipRefresh(false);
//                    if (skill.getSkill().getScope() == ScopeDescription.PILOTED_SHIP) {
////                        Map<String, StatBonus> mods = person.getStats().getDynamic().getMods();
//                        person.getStats().setSkillLevel(skill.toString(), skill.getLevel());
//                    }
//                    person.getStats().setSkipRefresh(true);
//                }
            }
            return deployedOperator.getShip();

        } else {
            ship.setRetreating(true, true);
            return null;
        }
    }

    /**
     * Gets the closest valid teleoperator for this ship.
     *
     * @param ship  The ship to check nearby.
     * @return      The teleoperator, if one exists.
     */
    @Nullable public static ShipAPI getClosestTeleoperatorTo(
            ShipAPI ship, float rangeMult
    ) {
        float checkSize = TeleopsSuite.getRange() + TeleopsSuite.getFade() + ship.getCollisionRadius() + 300f;
        checkSize *= rangeMult;

        Misc.FindShipFilter filter = new Misc.FindShipFilter() {
            public boolean matches(ShipAPI other) {
                return other.hasTag(HPTags.DRONE_TELEOPERATOR);
            }
        };

        return Misc.findClosestShipTo(
            ship, ship.getLocation(), HullSize.FRIGATE, checkSize,
            true, false,
            filter
        );
    }

    /**
     * Data stored on the teleoperations buff/debuff per ship.
     */
    public static class TeleoperatedData {
        public IntervalUtil interval = new IntervalUtil(0.9f, 1.1f);
        public ShipAPI shipOperator = null;
        public float signal = 1.0f;
    }

    /**
     * Checks whether the ship is within range of a friendly with a Teleops Suite.
     * <p>
     * Waits about half a second to check or the teleoperators aren't properly tagged.
     *
     * @param ship      The ship being teleoperated.
     * @param amount    The time, in seconds, elapsed since the last frame.
     */
	@Override
	public void advanceInCombat(ShipAPI ship, float amount) {        ;
		super.advanceInCombat(ship, amount);

        if (ship.getFullTimeDeployed() < 2f) return;
		if (!ship.isAlive()) return;
		if (amount <= 0f) return;

		CombatEngineAPI engine = Global.getCombatEngine();

		String key = TELEOPERATED_DATA_KEY + "_" + ship.getId();
        TeleoperatedData data = (TeleoperatedData) ship.getCustomData().get(key);

		if (data == null) {
            // If we don't yet have any data for this ship, we need to start the assignment.
			data = new TeleoperatedData();
			ship.setCustomData(key, data);

            data.shipOperator = assignToTeleoperator(ship);
            if (data.shipOperator != null) {
                ship.getFluxTracker().showOverloadFloatyIfNeeded(
                        INFO_TELEOPERATED_BY+data.shipOperator.getName(), Misc.getHighlightColor(), 4f, true
                );
            };
		}

		data.interval.advance(amount * 2f);
		if (data.interval.intervalElapsed()) {
            if (!ship.isRetreating()) {
                // This ship isn't retreating, so it needs to be escorting a valid teleoperator
                CombatFleetManagerAPI fleetManager = engine.getFleetManager(ship.getOwner());
                CombatTaskManagerAPI taskManager = fleetManager.getTaskManager(false);
                AssignmentTargetAPI assignmentTarget = taskManager.getAssignmentTargetFor(ship);

                if (assignmentTarget instanceof DeployedFleetMemberAPI deployedTarget) {
                    // Does it have an assignment targeting a ship? If so, is it a valid teleoperator?
                    ShipAPI shipTarget = deployedTarget.getShip();
                    if (shipTarget == null || !shipTarget.isAlive() || (shipTarget.getOwner() != ship.getOwner()) || !shipTarget.hasTag(HPTags.DRONE_TELEOPERATOR)) {
                        data.shipOperator = assignToTeleoperator(ship);
                    }
                } else {
                    data.shipOperator = assignToTeleoperator(ship);
                }
            }
		}
	}


}
