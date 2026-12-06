package toaster.hp.patches;

import com.fs.starfarer.api.impl.campaign.terrain.HyperspaceTerrainPlugin;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.fleet.RepairTrackerAPI;
import com.fs.starfarer.api.util.Misc;
import patchlib.api.context.BeforeContext;
import patchlib.api.match.ClassMatch;
import patchlib.api.match.MethodMatch;
import patchlib.api.patch.Before;
import patchlib.api.patch.Patch;
import toaster.hp.campaign.ids.HPTags;
import toaster.hp.campaign.terrain.hyperspace.StormDampnerHyperStormBoost;
import toaster.hp.hullmods.StormDampner;


/**
 *
 */
@Patch(target = @ClassMatch(subtype = HyperspaceTerrainPlugin.class))
public class HyperspaceTerrainPluginPatch {
    /**
     *
     * @param context
     */
    @Before(target = @MethodMatch(methodName = "applyStormStrikes", parameterCount = 3))
    public static void beforeApplyStormStrikes(BeforeContext context) {
        MemoryAPI fleetMemory = ((CampaignFleetAPI) context.getArg(1)).getMemoryWithoutUpdate();
        if (fleetMemory.contains(HPTags.HYPERSPACE_STORM_STRIKE_IMMUNE_FLAG)) {
            context.skipOriginal(true);
        } else if (fleetMemory.contains(HPTags.STORM_DAMPNER)){
            context.skipOriginal(true);
            applyStormStrikesStormDampner(
                    (HyperspaceTerrainPlugin) context.getSelf(),
                    (HyperspaceTerrainPlugin.CellStateTracker) context.getArg(0),
                    (CampaignFleetAPI) context.getArg(1),
                    (float) context.getArg(2)
            );

        }
    }

    /**
     * Applies the modified storm strike effects; reduces ship CR and applies a more controlled speed boost.
     *
     * @param hyperspace The calling hyperspace object.
     * @param cell       The cell the fleet is in.
     * @param fleet      The fleet to check.
     * @param days       Days passed since hyperspace was last advanced.
     */
    public static void applyStormStrikesStormDampner(
            HyperspaceTerrainPlugin hyperspace,
            HyperspaceTerrainPlugin.CellStateTracker cell,
            CampaignFleetAPI fleet, float days
    ) {
        // Last-minute check - there should always be a member at this point, but if there isn't fall back to vanilla.
        FleetMemberAPI member = StormDampner.getFleetMemberWithDampner(fleet);
        if (member == null) return ;

        // Copied from the vanilla code
        if (cell.flicker != null && cell.flicker.getWait() > 0) {
            cell.flicker.setNumBursts(0);
            cell.flicker.setWait(0);
            cell.flicker.newBurst();
        }
        if (cell.flicker == null || !cell.flicker.isPeakFrame()) return;

        // Call to a modified HyperStormBoost.
        fleet.addScript(new StormDampnerHyperStormBoost(cell, fleet));

        String key = HyperspaceTerrainPlugin.STORM_STRIKE_TIMEOUT_KEY;
        MemoryAPI mem = fleet.getMemoryWithoutUpdate();
        if (mem.contains(key)) return;
        mem.set(
                key, true,
                (float) (HyperspaceTerrainPlugin.STORM_MIN_TIMEOUT +
                        (HyperspaceTerrainPlugin.STORM_MAX_TIMEOUT - HyperspaceTerrainPlugin.STORM_MIN_TIMEOUT) * Math.random())
        );

        // New code, for dealing CR damage to the dampner vessel.
        RepairTrackerAPI repair_tracker = member.getRepairTracker();
        if (repair_tracker != null) {
            repair_tracker.applyCREvent(
                    -member.getDeployCost(),
                    Global.getSettings().getString(HPTags.STORM_DAMPNER, "cr_event")
            );

            if (fleet.isPlayerFleet()) {
                Global.getSector().getCampaignUI().addMessage(
                        Global.getSettings().getString(HPTags.STORM_DAMPNER, "resisted_message")
                                .replace("{{ship}}", member.getShipName())
                                .replace("{{cr}}", "" + (int) (member.getDeployCost() * 100) + "%%"),
                        Misc.getTextColor(),
                        "" + member.getShipName(),
                        "" + (int) (member.getDeployCost() * 100) + "%%",
                        Misc.getHighlightColor(),
                        Misc.getHighlightColor()
                );
            }
        }
    }
}