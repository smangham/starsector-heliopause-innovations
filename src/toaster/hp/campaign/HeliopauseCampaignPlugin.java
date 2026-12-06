package toaster.hp.campaign;

import com.fs.starfarer.api.PluginPick;
import com.fs.starfarer.api.campaign.*;
import toaster.hp.campaign.ids.HPCommodities;

/**
 *
 */
public class HeliopauseCampaignPlugin extends BaseCampaignPlugin {
    @Override
    public String getId() {
        return "tstHP_heliopause_campaign";
    }

    /**
     * Picks which AI Core plugin to select.
     * @param commodityId   The ID of the commodity the core is based on.
     * @return              The core's picker.
     */
    public PluginPick<AICoreOfficerPlugin> pickAICoreOfficerPlugin(String commodityId) {
        if (commodityId.equals(HPCommodities.TELEOPERATED_CORE)) {
            return new PluginPick<AICoreOfficerPlugin>(new TeleoperatedAICoreOfficerPluginImpl(), PickPriority.MOD_SPECIFIC);
        } else {
            return super.pickAICoreOfficerPlugin(commodityId);
        }
    }
}
