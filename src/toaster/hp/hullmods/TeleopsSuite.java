package toaster.hp.hullmods;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignUIAPI;
import com.fs.starfarer.api.campaign.FleetDataAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.loading.HullModSpecAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import org.apache.log4j.Logger;
import toaster.hp.campaign.ids.HullMods;
import toaster.hp.campaign.ids.HPTags;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Hullmod script for Teleops Suite built-in for Guide
 */
public class TeleopsSuite implements HullModEffect {
    private static final Logger log = Global.getLogger(TeleopsSuite.class);
    private static final String ID = HullMods.TELEOPS_SUITE;

    public static final float RANGE = 1500;
    /// Range at which ships start to suffer malfunctions.
    public static final float FADE = 500;
    ///  Range over which teleoperations penalties fade in.

    public void init(HullModSpecAPI spec) { }
    public void advanceInCampaign(FleetMemberAPI member, float amount) { }
    public void applyEffectsToFighterSpawnedByShip(ShipAPI fighter, ShipAPI ship, String id) { }

    /**
     *
     * @param hullSize
     * @param stats
     * @param id
     */
    public void applyEffectsBeforeShipCreation(HullSize hullSize, MutableShipStatsAPI stats, String id) {
        if(!Global.getSector().getPlayerFaction().knowsHullMod(HullMods.TELEOPERATED)) {
            Global.getSector().getPlayerFaction().addKnownHullMod(HullMods.TELEOPERATED);
        }
    }

    /**
     * Adds the teleoperations suite tag to the ship in combat, so others can find it.
     *
     * @param ship  The ship with this hullmod.
     * @param id    The ID of that ship.
     */
    public void applyEffectsAfterShipCreation(ShipAPI ship, String id) {
        ship.addTag(HPTags.DRONE_TELEOPERATOR);
    }
    public void applyEffectsAfterShipCreation2ndPass(ShipAPI ship, String id) {
        ship.addTag(HPTags.DRONE_TELEOPERATOR);
    }

    public void advanceInCombat(ShipAPI ship, float amount) { }

    // ********************************
    // Tooltip details
    // ********************************
    public float getTooltipWidth() {
        return 412f;
    }

    public boolean shouldAddDescriptionToTooltip(ShipAPI.HullSize hullSize, ShipAPI ship, boolean isForModSpec) {
        return true;
    }

    public void addPostDescriptionSection(
            TooltipMakerAPI tooltip, ShipAPI.HullSize hullSize, ShipAPI ship, float width, boolean isForModSpec
    ) { }

    /**
     * Returns parameters for the hullmod's description.
     *
     * @param index     The number of the param in the string.
     * @param hullSize  The size of the ship in question.
     * @return          The inner range, if 0.
     */
    public String getDescriptionParam(int index, HullSize hullSize) {
        return switch (index) {
            case 0 -> Global.getSettings().getHullModSpec(HullMods.TELEOPERATED).getDisplayName();
            default -> null;
        };
    }

    public String getDescriptionParam(int index, HullSize hullSize, ShipAPI ship) {
        return getDescriptionParam(index, hullSize);
    }

    public void addRequiredItemSection(
            TooltipMakerAPI tooltip, FleetMemberAPI member, ShipVariantAPI currentVariant,
            MarketAPI dockedAt, float width, boolean isForModSpec
    ) { }
    // ********************************


    // ********************************
    // Refit/install options
    // ********************************
    public boolean affectsOPCosts() {
        return false;
    }
    public boolean isApplicableToShip(ShipAPI ship) {
        return true;
    }
    public String getUnapplicableReason(ShipAPI ship) {
        return null;
    }
    public boolean canBeAddedOrRemovedNow(ShipAPI ship, MarketAPI marketOrNull, CampaignUIAPI.CoreUITradeMode mode) {
        return false;
    }
    public String getCanNotBeInstalledNowReason(
            ShipAPI ship, MarketAPI marketOrNull, CampaignUIAPI.CoreUITradeMode mode
    ) {
        return null;
    }
    public boolean showInRefitScreenModPickerFor(ShipAPI ship) {
        return false;
    }
    // ********************************

    // ********************************
    // Icon e.t.c. details
    // ********************************
    public Color getBorderColor() {
        return null;
    }
    public Color getNameColor() {
        return null;
    }
    public int getDisplaySortOrder() {
        return 100;
    }
    public int getDisplayCategoryIndex() {
        return -1;
    }
    // ********************************

    // ********************************
    // SMod tooltip details
    // ********************************
    public boolean hasSModEffect() {
        return false;
    }
    public boolean hasSModEffectSection(ShipAPI.HullSize hullSize, ShipAPI ship, boolean isForModSpec) {
        return false;
    }

    public void addSModSection(
            TooltipMakerAPI tooltip, ShipAPI.HullSize hullSize, ShipAPI ship, float width, boolean isForModSpec
    ) { }

    public void addSModSection(
            TooltipMakerAPI tooltip, ShipAPI.HullSize hullSize, ShipAPI ship, float width,
            boolean isForModSpec, boolean isForBuildInList
    ) { }

    public void addSModEffectSection(
            TooltipMakerAPI tooltip, ShipAPI.HullSize hullSize, ShipAPI ship, float width,
            boolean isForModSpec, boolean isForBuildInList
    ) { }

    public String getSModDescriptionParam(int index, ShipAPI.HullSize hullSize) {
        return null;
    }
    public String getSModDescriptionParam(int index, ShipAPI.HullSize hullSize, ShipAPI ship) {
        return null;
    }
    public boolean isSModEffectAPenalty() {
        return false;
    }
    // ********************************

    /**
     * Gets ships with a Teleops Suite-tagged hullmod.
     *
     * @param fleet     The fleet to check the ships for
     * @return          The list, if any, of ships with a tagged hullmod.
     */
    public static List<FleetMemberAPI> getFleetMembersWithHullmod(FleetDataAPI fleet) {
        ArrayList<FleetMemberAPI> members = new ArrayList<>();
        for (FleetMemberAPI member : fleet.getMembersListCopy()) {
            if (member.getType() != FleetMemberType.SHIP) continue;
            if (member.isMothballed()) continue;
            for (String hullModId : member.getHullSpec().getBuiltInMods()) {
                if (Global.getSettings().getHullModSpec(hullModId).hasTag(HPTags.DRONE_TELEOPERATOR)) members.add(member);
            }
        }
        return members;
    }

    public static float getRange() { return RANGE; }
    public static float getFade() { return FADE; }
    public static float getShipRange(ShipAPI ship) { return getRange(); }
    public static float getShipFade(ShipAPI ship) { return getFade(); }
}
