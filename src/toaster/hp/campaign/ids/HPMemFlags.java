package toaster.hp.campaign.ids;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.impl.campaign.intel.bar.events.historian.HistorianData;

public class HPMemFlags {
    public static final String FLEET_ALWAYS_EXPLORARIUM_TRANSPONDER = "$always_explorium_transponder";
    /// Boolean: Can a salvage encounter always have its defender skipped even if important e.t.c.?

    // Vanilla ones here for consistency
    public static final String FLEET_HAS_DEFENDERS = "$hasDefenders";
    /// Boolean: Does a salvage encounter have defenders?
    public static final String FLEET_DEFENDER_FLEET = "$defenderFleet";
    /// {@link CampaignFleetAPI}: The defending fleet in a salvage encounter.

    public static final String GLOBAL_HISTORIAN_DATA = "$core_historianData";
    /// {@link HistorianData}: The container for the global historian data.
}
