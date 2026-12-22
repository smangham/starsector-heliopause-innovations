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

//    public void init(HullModSpecAPI spec) { }
//    public void advanceInCampaign(FleetMemberAPI member, float amount) { }
//    public void applyEffectsToFighterSpawnedByShip(ShipAPI fighter, ShipAPI ship, String id) { }
//    public void applyEffectsAfterShipCreation(ShipAPI ship, String id) { }
//    public void advanceInCombat(ShipAPI ship, float amount) { }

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

    /**
     * Returns parameters for the hullmod's description.
     *
     * @param index     The number of the param in the string.
     * @param hullSize  The size of the ship in question.
     * @return          The inner range, if 0.
     */
    public String getDescriptionParam(int index, HullSize hullSize) {
        return switch (index) {
            case 0 -> Global.getSettings().getCustomEntitySpec(Entities.DERELICT_SURVEY_SHIP).getDefaultName();
            default -> null;
        };
    }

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
