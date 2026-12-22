package toaster.hp.hullmods;


import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignUIAPI;
import com.fs.starfarer.api.campaign.FleetDataAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.impl.campaign.ids.Entities;
import com.fs.starfarer.api.loading.HullModSpecAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import org.apache.log4j.Logger;
import toaster.hp.campaign.ids.HPTags;
import toaster.hp.campaign.ids.HullMods;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Hullmod script for the Explorarium Transponder
 */
public class ExplorariumTransponder extends BaseHullMod implements HullModEffect {
    private static final Logger log = Global.getLogger(ExplorariumTransponder.class);
    private static final String ID = HullMods.EXPLORARIUM_TRANSPONDER;

    public void init(HullModSpecAPI spec) { }
    public void advanceInCampaign(FleetMemberAPI member, float amount) { }
    public void applyEffectsToFighterSpawnedByShip(ShipAPI fighter, ShipAPI ship, String id) { }
    public void applyEffectsBeforeShipCreation(HullSize hullSize, MutableShipStatsAPI stats, String id) { }

    /**
     * Tags the ship as having an S-Mod transponder, for teleoperated ships to register.
     *
     * @param ship  The ship that's just been created.
     * @param id    The ID of this effect.
     */
    public void applyEffectsAfterShipCreation(ShipAPI ship, String id) {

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
            case 0 -> Global.getSettings().getCustomEntitySpec(Entities.DERELICT_SURVEY_PROBE).getDefaultName();
            default -> null;
        };
    }

    public String getDescriptionParam(int index, HullSize hullSize, ShipAPI ship) {
        return getDescriptionParam(index, hullSize);
    }

    public void addRequiredItemSection(
            TooltipMakerAPI tooltip, FleetMemberAPI member, ShipVariantAPI currentVariant,
            MarketAPI dockedAt, float width, boolean isForModSpec
    ) {
        // TODO Auto-generated method stub
    }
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

//    // ********************************
//    // SMod tooltip details
//    // ********************************
//    public boolean hasSModEffect() {
//        return true;
//    }
//    public boolean hasSModEffectSection(ShipAPI.HullSize hullSize, ShipAPI ship, boolean isForModSpec) {
//        return true;
//    }
//
//    public void addSModSection(
//            TooltipMakerAPI tooltip, ShipAPI.HullSize hullSize, ShipAPI ship, float width, boolean isForModSpec
//    ) { }
//
//    public void addSModSection(
//            TooltipMakerAPI tooltip, ShipAPI.HullSize hullSize, ShipAPI ship, float width,
//            boolean isForModSpec, boolean isForBuildInList
//    ) { }
//
//    public void addSModEffectSection(
//            TooltipMakerAPI tooltip, ShipAPI.HullSize hullSize, ShipAPI ship, float width,
//            boolean isForModSpec, boolean isForBuildInList
//    ) { }
//
//    public String getSModDescriptionParam(int index, ShipAPI.HullSize hullSize) {
//        return null;
//    }
//    public String getSModDescriptionParam(int index, ShipAPI.HullSize hullSize, ShipAPI ship) {
//        return null;
//    }
//    public boolean isSModEffectAPenalty() {
//        return false;
//    }
    // ********************************

    /**
     * Gets ships with this hullmod.
     *
     * @param fleet     The fleet to check the ships for
     * @return          The list, if any, of ships with a tagged hullmod.
     */
    public static List<FleetMemberAPI> getFleetMembersWithHullmod(FleetDataAPI fleet) {
        ArrayList<FleetMemberAPI> members = new ArrayList<>();
        for (FleetMemberAPI member : fleet.getMembersListCopy()) {
            if (member.getType() != FleetMemberType.SHIP) continue;
            if (member.isMothballed()) continue;
            if (!member.getHullSpec().getBuiltInMods().contains(ID)) continue;
            members.add(member);
        }
        return members;
    }
}
