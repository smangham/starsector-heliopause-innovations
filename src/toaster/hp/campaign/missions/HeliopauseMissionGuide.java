package toaster.hp.campaign.missions;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.impl.campaign.*;
import com.fs.starfarer.api.impl.campaign.ids.*;
import com.fs.starfarer.api.impl.campaign.intel.bar.events.historian.HistorianData;
import com.fs.starfarer.api.impl.campaign.missions.hub.HubMissionWithSearch;
import com.fs.starfarer.api.impl.campaign.missions.hub.ReqMode;
import com.fs.starfarer.api.impl.campaign.procgen.DefenderDataOverride;
import com.fs.starfarer.api.loading.Description;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;
import org.apache.log4j.Logger;
import toaster.hp.campaign.ids.HPMemFlags;
import toaster.hp.campaign.ids.Missions;

import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * Mission to find the lost Explorarium Mothership (...which escapes?).
 */
public class HeliopauseMissionGuide extends HubMissionWithSearch {
    private static final String ID = Missions.HELIOPAUSE_MISSION_GUIDE;
    private static final Logger log =  Logger.getLogger(HeliopauseMissionGuide.class);
    protected static final String PROBE_DESCRIPTION = ID + "_probe";
    protected static final String SURVEYSHIP_DESCRIPTION = ID + "_surveyship";

    /**
     * The mission stages.
     */
    public enum Stage {
        TRAVEL,
        FIND,
        FIGHT,
        RETURN,
        COMPLETED
    }

    public static final int XP_REWARD = 7000;
    /// The XP reward for completion.
    public static final Set<Stage> STAGE_HAS_MARKET_DESCRIPTION = Set.of(Stage.RETURN);
    /// Stages with market descriptions (where do these show?)

    protected StarSystemAPI targetSystem;  // The system the gate is in
    protected SectorEntityToken targetToken;  // The gate we're doing this around
    protected int probeCount = 0;

    /**
     * Creates the event, if possible.
     *
     * @param createdAt The location the mission was created at.
     * @param barEvent  Whether this was created as a bar event (always false).
     * @return Whether the mission can be successfully created.
     */
    @Override
    protected boolean create(MarketAPI createdAt, boolean barEvent) {
        if (!setGlobalReference(getMissionMemKey() + "_ref", getMissionMemKey() + "_inProgress")) {
            return false;
        }

        setRepRewardPerson(CoreReputationPlugin.RepRewards.HIGH);
        setRepRewardFaction(CoreReputationPlugin.RepRewards.HIGH);
        setXPReward(XP_REWARD);
        setCreditReward(CreditReward.AVERAGE);

        // Find a system with a gate in.
        resetSearch();
        requireSystemTags(ReqMode.NOT_ANY, Tags.THEME_CORE);
        requireEntityTags(ReqMode.ALL, Tags.GATE);
        preferSystemUnexplored();
        preferEntityUndiscovered();
        preferSystemOnFringeOfSector();

        this.targetToken = pickEntity();
        if (this.targetToken == null) return false;
        this.targetToken.getMemoryWithoutUpdate().set(getMissionMemKey() + "_gate", true);

        this.targetSystem = targetToken.getStarSystem();
        SectorEntityToken probe1 = spawnEntity(
                Entities.DERELICT_SURVEY_PROBE, new LocData(EntityLocationType.ORBITING_PLANET, null, this.targetSystem)
        );  // Old probe that just happened to be here
        SectorEntityToken probe2 = spawnEntity(
                Entities.DERELICT_SURVEY_PROBE, new LocData(EntityLocationType.HIDDEN_NOT_NEAR_STAR, null, this.targetSystem)
        );  // New probe that the mothership created
        SectorEntityToken probe3 = spawnEntity(
                Entities.DERELICT_SURVEY_SHIP, new LocData(EntityLocationType.UNCOMMON, null, this.targetSystem)
        );  // New survey ship that the mothership created
        if (probe1 == null || probe2 == null || probe3 == null) return false;

        // Flag the probes so we can tell them apart for rules.csv, and so we can always use the transponder on them.
        probe1.getMemoryWithoutUpdate().set(getMissionMemKey()+"_probe_old_flag", true);
        probe1.getMemoryWithoutUpdate().set(HPMemFlags.FLEET_ALWAYS_EXPLORARIUM_TRANSPONDER, true);
        probe2.getMemoryWithoutUpdate().set(getMissionMemKey()+"_probe_new_flag", true);
        probe2.getMemoryWithoutUpdate().set(HPMemFlags.FLEET_ALWAYS_EXPLORARIUM_TRANSPONDER, true);
        probe3.getMemoryWithoutUpdate().set(getMissionMemKey()+"_surveyship_flag", true);
        probe3.getMemoryWithoutUpdate().set(HPMemFlags.FLEET_ALWAYS_EXPLORARIUM_TRANSPONDER, true);
        probe2.setCustomDescriptionId(PROBE_DESCRIPTION);
        probe3.setCustomDescriptionId(SURVEYSHIP_DESCRIPTION);

        setStoryMission();
        setStartingStage(Stage.TRAVEL);
        addSuccessStages(Stage.COMPLETED);

        // Stage importances
        makeImportant(this.targetSystem.getHyperspaceAnchor(), getMissionMemKey()+"_system", Stage.TRAVEL);
        makeImportant(probe1, getMissionMemKey()+"_probe", Stage.FIND);
        makeImportant(probe2, getMissionMemKey()+"_probe", Stage.FIND);
        makeImportant(probe3, getMissionMemKey()+"_probe", Stage.FIND);
        makeImportant(this.getPerson(), getStageMemKey(Stage.RETURN), Stage.RETURN);
        makeImportant(this.getPerson().getMarket(), getStageMemKey(Stage.RETURN), Stage.RETURN);
        makeImportant(this.targetToken, getStageMemKey(Stage.TRAVEL), Stage.TRAVEL);

        // Set the flags that transition between stages
        connectWithGlobalFlag(Stage.TRAVEL, Stage.FIND, getStageMemKey(Stage.FIND));
        connectWithGlobalFlag(Stage.FIND, Stage.FIGHT, getStageMemKey(Stage.FIGHT));
        connectWithGlobalFlag(Stage.FIGHT, Stage.RETURN, getStageMemKey(Stage.RETURN));
        connectWithGlobalFlag(Stage.RETURN, Stage.COMPLETED, getStageMemKey(Stage.COMPLETED));

        Global.getLogger(HeliopauseMissionGuide.class).info(
                "Keys for stages are: " + getStageMemKey(Stage.TRAVEL)
                        + ", " + getStageMemKey(Stage.FIND)
                        + ", " + getStageMemKey(Stage.FIGHT)
                        + ", " + getStageMemKey(Stage.RETURN)
                        + ", " + getStageMemKey(Stage.COMPLETED) + ", done."
        );

        // --------------------------------
        // Stage: TRAVEL, visit the system
        // --------------------------------
        beginEnteredLocationTrigger(
                this.targetSystem,
                Stage.TRAVEL
        );
        triggerSetGlobalMemoryValue(getStageMemKey(Stage.FIND), true);
        endTrigger();

        // --------------------------------
        // Stage: FIND, search for 3 probes
        // --------------------------------

        // --------------------------------
        // Stage: FIGHT, search out and battle the ghost probe at the gate
        // --------------------------------
        beginStageTrigger(Stage.FIGHT);
        triggerSpawnEntity(Entities.DERELICT_SURVEY_SHIP, new LocData(EntityLocationType.ORBITING_PARAM, this.targetToken, this.targetSystem, false));
        triggerSetEntityFlagPermanent(getMissionMemKey()+"_probe_ghost_flag");
        triggerEntityMakeImportant(getMissionMemKey()+"_probe_ghost", Stage.FIGHT);
        triggerSetEntityFlagPermanent(MemFlags.SALVAGE_DEFENDER_OVERRIDE, new DefenderDataOverride(Factions.DERELICT, 1.0f, 45, 90));
        endTrigger();

        // --------------------------------
        // Stage: COMPLETE, returned the mission
        // --------------------------------
        beginStageTrigger(Stage.COMPLETED);
        triggerSetGlobalMemoryValue(getMissionMemKey() + "_missionCompleted", true);
        endTrigger();
        return true;
    }

    /**
     * Adds the quest variables to the interaction dialogue memory.
     */
    protected void updateInteractionDataImpl() {
        set(getMissionMemKey() + "_stage", getCurrentStage());
        set(getMissionMemKey() + "_token", this.targetToken);
        set(getMissionMemKey() + "_system", this.targetSystem);
        set(getMissionMemKey() + "_reward", Misc.getWithDGS(getCreditsReward()));
        set(getMissionMemKey() + "_creditsReward", getCreditsReward());
        set(getMissionMemKey() + "_xpReward", getXPReward());
        set(
            getMissionMemKey() + "_historian",
            ((HistorianData) Global.getSector().getMemoryWithoutUpdate().get(HPMemFlags.GLOBAL_HISTORIAN_DATA)).getPerson().getNameString()
        );
    }

    /**
     * Actions callable from rules.csv.
     *
     * @param action        The name of the action being called.
     * @param ruleId        The ID of the rule calling it.
     * @param dialog        The dialogue panel open.
     * @param params        Parameters passed to the call.
     * @param memoryMap     Memory that represents the parameters passed.
     * @return              True or false (usable in conditions).
     */
    @Override
    protected boolean callAction(
            String action, String ruleId, final InteractionDialogAPI dialog,
            List<Misc.Token> params, final Map<String, MemoryAPI> memoryMap
    ) {
        if (action.equals("foundProbe")) {
            if (probeCount == 2) {
                Global.getSector().getMemoryWithoutUpdate().set(getStageMemKey(Stage.FIGHT), true);
            }
            probeCount++;
            return true;
        }
        return super.callAction(action, ruleId, dialog, params, memoryMap);
    }

    @Override
    public String getStageDescriptionText() {
        return getSubstitutedText(Global.getSettings().getString(ID, getStageKey((Stage) getCurrentStage()) + "_desc"));
    }

    /**
     * Adds a description for the current stage to an info box in the intel window.
     * <p>
     * Not sure why this exists with the above?
     *
     * @param info   The description box.
     * @param width  The height of the description box.
     * @param height The height of the description box.
     */
    @Override
    public void addDescriptionForNonEndStage(TooltipMakerAPI info, float width, float height) {
        float opad = 10f;
        info.addPara(getStageDescriptionText(), opad);

        if (STAGE_HAS_MARKET_DESCRIPTION.contains((Stage) this.currentStage)) {
            String description = Global.getSettings().getString(ID, "stage_" + currentStage.toString() + "_market");
            addStandardMarketDesc(getSubstitutedText(description), this.getPerson().getMarket(), info, opad);
        }
    }

    /**
     * Adds a brief description for the next step, called when the stage advances in dialog.
     *
     * @param info The info box generated.
     * @param tc   The tooltip colour.
     * @param pad  The initial padding for the box.
     * @return True if description added, else false.
     */
    @Override
    public boolean addNextStepText(TooltipMakerAPI info, Color tc, float pad) {
        Description desc = Global.getSettings().getDescription(
                getStageId((Stage) this.currentStage), Description.Type.CUSTOM
        );
        info.addPara(
                getSubstitutedText(desc.getText1()), pad,
                Misc.getHighlightColor(), getSubstitutedText(desc.getText2())
        );
        return true;
    }

    /**
     * Replaces tokens in input text with quest variables.
     *
     * @param text Text to substitute in.
     * @return The input text, with {{person}}, {{market}} and {{system}} replaced.
     */
    public String getSubstitutedText(String text) {
        return text.replace(
                "{{person}}", this.getPerson().getNameString()
        ).replace(
                "{{market}}", this.getPerson().getMarket().getName()
        ).replace(
                "{{system}}", this.targetSystem.getName()
        );
    }

    /**
     * Gets the key used in `strings.json` for a stage (under ID:KEY).
     *
     * @param stage The stage to get a key for.
     * @return E.g. `stage_STAGENAME`.
     */
    public static String getStageKey(Stage stage) {
        return "stage_" + stage.toString();
    }

    /**
     * Gets the ID used for a stage in `descriptions.csv`.
     *
     * @param stage The stage to get a key for.
     * @return E.g. `questId_stage_STAGENAME`.
     */
    public static String getStageId(Stage stage) {
        return ID + "_" + getStageKey(stage);
    }

    /**
     * Gets a key used to refer to a stage in global memory.
     *
     * @param stage The stage to get a key for.
     * @return E.g. `$questId_stage_STAGENAME`.
     */
    public static String getStageMemKey(Stage stage) {
        return getMissionMemKey() + "_" + getStageKey(stage);
    }

    /**
     * Gets the key used to refer to the mission in global memory.
     *
     * @return E.g. `$questId`.
     */
    public static String getMissionMemKey() {
        return "$" + ID;
    }

    /**
     * Gets the mission name from strings.csv.
     *
     * @return The mission name.
     */
    @Override
    public String getBaseName() {
        return Global.getSettings().getString(ID, "name");
    }

    /**
     * Not entirely sure, I assume this is a postfix shown after a stage title? E.g. "(1/3)"?
     *
     * @return Blank string?
     */
    @Override
    public String getPostfixForState() {
        if (startingStage != null) return "";
        return super.getPostfixForState();
    }
}
