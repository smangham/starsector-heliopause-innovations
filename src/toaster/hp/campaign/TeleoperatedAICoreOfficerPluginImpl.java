package toaster.hp.campaign;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.AICoreOfficerPlugin;
import com.fs.starfarer.api.campaign.econ.CommoditySpecAPI;
import com.fs.starfarer.api.characters.FullName;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.impl.campaign.BaseAICoreOfficerPluginImpl;
import com.fs.starfarer.api.impl.campaign.ids.Personalities;
import com.fs.starfarer.api.impl.campaign.ids.Ranks;
import com.fs.starfarer.api.ui.Alignment;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import toaster.hp.campaign.ids.HPCommodities;
import toaster.hp.campaign.ids.HPTags;
import toaster.hp.campaign.ids.HullMods;

import java.awt.*;
import java.util.Random;

/**
 * Plugin that handles creating a dummy 'teleoperated' AI core officer for the Teleoperated hullmod,
 * and the description of it.
 */
public class TeleoperatedAICoreOfficerPluginImpl extends BaseAICoreOfficerPluginImpl implements AICoreOfficerPlugin {
    public static final String PERSONALITY_HEADING = Global.getSettings().getString(HullMods.TELEOPERATED, "personality_title");
    public static final String PERSONALITY_BODY = Global.getSettings().getString(HullMods.TELEOPERATED, "personality_description");
    public static final String CAPTAIN_SPRITE = "graphics/toaster/hp/portraits/teleoperated.png";

    /**
     * Creates the custom title, using text loaded from file.
     *
     * @param person    The AI core person.
     * @param tooltip   The tooltip we're rendering to.
     */
    public void createPersonalitySection(PersonAPI person, TooltipMakerAPI tooltip) {
        float opad = 10f;
        Color text = person.getFaction().getBaseUIColor();
        Color bg = person.getFaction().getDarkUIColor();
        tooltip.addSectionHeading(PERSONALITY_HEADING, text, bg, Alignment.MID, 20);
        tooltip.addPara(PERSONALITY_BODY, opad);
    }

    /**
     * Creates the custom teleoperator, but doesn't pin them to the ship yet.
     *
     * @param aiCoreId      The commodity ID of the core (always the same).
     * @param factionId     The faction of the fleet installing this.
     * @param random        Random generator.
     * @return              A person entity that is the AI core.
     */
    public PersonAPI createPerson(String aiCoreId, String factionId, Random random) {
        if (random == null) random = new Random();

        PersonAPI person = Global.getFactory().createPerson();
        person.setFaction(factionId);
        person.setAICoreId(aiCoreId);

        CommoditySpecAPI spec = Global.getSettings().getCommoditySpec(HPCommodities.TELEOPERATED_CORE);

        person.getStats().setSkipRefresh(true);
        person.setName(new FullName(spec.getName(), "", FullName.Gender.ANY));
        person.setPortraitSprite(CAPTAIN_SPRITE);
        person.getStats().setLevel(0);
        person.getMemoryWithoutUpdate().set(AUTOMATED_POINTS_VALUE, 0);
        person.getMemoryWithoutUpdate().set(AUTOMATED_POINTS_MULT, 0);
        person.setPersonality(Personalities.RECKLESS);
        person.setRankId(Ranks.SPACE_CAPTAIN);
        person.setPostId(null);
        person.getStats().setSkipRefresh(false);
        person.addTag(HPCommodities.TELEOPERATED_CORE);

        return person;
    }
}
