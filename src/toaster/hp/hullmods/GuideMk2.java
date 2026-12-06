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
import toaster.hp.campaign.ids.MutableStats;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Hullmod script for the Guide Mk 2 Transponder
 */
public class GuideMk2 extends BaseHullMod implements HullModEffect {
    private static final Logger log = Global.getLogger(GuideMk2.class);
    private static final String ID = HullMods.GUIDE_MK2;

    protected static final String DESCRIPTION_PARAMETER_0 = Global.getSettings().getString(ID, "description_parameter_0");

    public void init(HullModSpecAPI spec) { }
    public void advanceInCampaign(FleetMemberAPI member, float amount) { }
    public void applyEffectsToFighterSpawnedByShip(ShipAPI fighter, ShipAPI ship, String id) { }

    /**
     * Removes one fighter bay
     *
     * @param hullSize  The size of the ship.
     * @param stats     The stats for the fleet member.
     * @param id        The default ID of the modifier.
     */
    @Override
    public void applyEffectsBeforeShipCreation(HullSize hullSize, MutableShipStatsAPI stats, String id) {
        stats.getNumFighterBays().modifyFlat(id, -1f);
    }
    public void applyEffectsAfterShipCreation(ShipAPI ship, String id) { }
    public void advanceInCombat(ShipAPI ship, float amount) { }

    // ********************************
    // Tooltip details
    // ********************************
    public float getTooltipWidth() {
        return 412f;
    }

    public boolean shouldAddDescriptionToTooltip(HullSize hullSize, ShipAPI ship, boolean isForModSpec) {
        return true;
    }

    public void addPostDescriptionSection(
            TooltipMakerAPI tooltip, HullSize hullSize, ShipAPI ship, float width, boolean isForModSpec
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
            case 0 -> DESCRIPTION_PARAMETER_0;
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

    // ********************************
    // SMod tooltip details
    // ********************************
    public boolean hasSModEffect() {
        return false;
    }
    public boolean hasSModEffectSection(HullSize hullSize, ShipAPI ship, boolean isForModSpec) {
        return false;
    }

    public void addSModSection(
            TooltipMakerAPI tooltip, HullSize hullSize, ShipAPI ship, float width, boolean isForModSpec
    ) { }

    public void addSModSection(
            TooltipMakerAPI tooltip, HullSize hullSize, ShipAPI ship, float width,
            boolean isForModSpec, boolean isForBuildInList
    ) { }

    public void addSModEffectSection(
            TooltipMakerAPI tooltip, HullSize hullSize, ShipAPI ship, float width,
            boolean isForModSpec, boolean isForBuildInList
    ) { }

    public String getSModDescriptionParam(int index, HullSize hullSize) {
        return null;
    }
    public String getSModDescriptionParam(int index, HullSize hullSize, ShipAPI ship) {
        return null;
    }
    public boolean isSModEffectAPenalty() {
        return false;
    }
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
            member.getHullSpec().getBuiltInMods().contains(ID);
        }
        return members;
    }
}
