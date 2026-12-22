package toaster.hp.campaign.rulecmd;

import java.util.*;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.CoreReputationPlugin;
import com.fs.starfarer.api.impl.campaign.ids.*;
import com.fs.starfarer.api.impl.campaign.intel.misc.GateIntel;
import com.fs.starfarer.api.impl.campaign.rulecmd.AddRemoveCommodity;
import com.fs.starfarer.api.impl.campaign.rulecmd.BaseCommandPlugin;
import com.fs.starfarer.api.impl.campaign.rulecmd.FireBest;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.FleetAdvanceScript;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.special.ShipRecoverySpecial;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.special.ShipRecoverySpecial.ShipRecoverySpecialData;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;

import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.campaign.rules.MemKeys;
import com.fs.starfarer.api.util.WeightedRandomPicker;
import org.apache.log4j.Logger;
import toaster.hp.campaign.ids.Events;
import toaster.hp.campaign.ids.HPMemFlags;
import toaster.hp.campaign.intel.events.HeliopauseEventFactorBulk;
import toaster.hp.campaign.intel.events.HeliopauseEventFactorUnique;
import toaster.hp.campaign.intel.events.HeliopauseEventIntel;
import toaster.hp.hullmods.ExplorariumTransponder;
import toaster.hp.hullmods.GuideMk2;


/**
 * For command tasks from tstHP mod.
 * <p>
 * Usage: tstHP_Heliopause <action> <parameters>
 */
@SuppressWarnings("unused")
public class tstHP_Heliopause extends BaseCommandPlugin {
    private static final String ID = "tstHP_heliopause";
    private static final Logger log = Logger.getLogger(tstHP_Heliopause.class);

    protected static final float VALUE_TO_REP_MULT = 0.0001f;
    /// So a 50k value hyperspace topology = 5 rep
    protected static final float VALUE_TO_PROGRESS_MULT = 0.0005f;
    /// So a 50k value hyperspace topology = 25 progress

    protected static final String SELECT_SELLABLE_OK = Global.getSettings().getString(ID, "select_sellable_ok");
    protected static final String SELECT_SELLABLE_CANCEL = Global.getSettings().getString(ID, "select_sellable_cancel");
    protected static final String SELECT_SELLABLE_MESSAGE = Global.getSettings().getString(ID, "select_sellable_message");
    protected static final String SELECT_SELLABLE_RESULT = Global.getSettings().getString(ID, "select_sellable_result");
    protected static final String GATE_ADD_FAILED = Global.getSettings().getString(ID, "gate_add_failed");

    protected static final String ADD_DATA = "addData";
    /// Command for adding one-off data donations
    protected static final String CAN_SELL_DATA = "canSellData";
    /// Command to see if the player can bulk sell data
    protected static final String SELL_DATA = "sellData";
    /// Command to actually bulk-sell data
    protected static final String NEXT_RULE = "toasterHPCEOSoldData";
    /// The rule triggered once the sell window shuts
    protected static final String BOUNTY_TAG = "$bountyValue";
    /// The tag used to store the value of items sold
    protected static final String ADD_GATE_INTEL = "addGateIntel";
    /// Adds an intel item for a new gate
    protected static final String CAN_ADD_GATE_INTEL = "canAddGateIntel";
    /// Checks to see if there's any gates the player doesn't know about yet
    protected static final String SET_EXPLORARIUM_TRANSPONDER_SALVAGE = "setExplorariumTransponderSalvage";
    /// Adds special salvage to replace the drone defenders
    protected static final String HAS_EXPLORARIUM_TRANSPONDER = "hasExplorariumTransponder";
    /// Can the PC's fleet salvage drones without combat?

    protected CampaignFleetAPI playerFleet;
    protected SectorEntityToken entity;
    protected FactionAPI playerFaction;
    protected FactionAPI entityFaction;
    protected TextPanelAPI textPanel;
    protected OptionPanelAPI options;
    protected CargoAPI playerCargo;
    protected MemoryAPI memory;
    protected InteractionDialogAPI dialog;
    protected Map<String, MemoryAPI> memoryMap;
    protected PersonAPI person;
    protected FactionAPI personFaction;

    protected static WeightedRandomPicker<SectorEntityToken> unknownGates = null;
    /// List of unknown gates, recalculated each load.


    /**
     * Called when "tstHP_Heliopause" is encountered in rules.csv.
     *
     * @param ruleId    Should just be "tstHP_Heliopause".
     * @param dialog    The interaction dialog currently used.
     * @param params    The list of parameters passed to this call.
     * @param memoryMap The memory map for the parameters passed.
     * @return True if successful, false if not.
     */
    public boolean execute(
            String ruleId, InteractionDialogAPI dialog, List<Misc.Token> params, Map<String, MemoryAPI> memoryMap
    ) {
        if (dialog == null) return false;
        this.dialog = dialog;
        this.memoryMap = memoryMap;
        this.memory = memoryMap.get(MemKeys.LOCAL);
        if (this.memory == null) return false; // should not be possible unless there are other big problems already

        this.options = dialog.getOptionPanel();
        this.textPanel = dialog.getTextPanel();
        this.playerFleet = Global.getSector().getPlayerFleet();
        this.playerCargo = playerFleet.getCargo();
        this.entity = dialog.getInteractionTarget();

        MemoryAPI entityMemory = null;

        switch (params.get(0).getString(memoryMap)) {
            case ADD_DATA:
                HeliopauseEventIntel.addFactorCreateIfNecessary(
                        new HeliopauseEventFactorUnique(
                                params.get(1).getInt(memoryMap),
                                params.get(2).getString(memoryMap)
                        ),
                        dialog
                );
                return true;

            case CAN_SELL_DATA:
                // ---------------------------------------------
                // Does the player have any survey data to sell?
                // ---------------------------------------------
                return playerHasSellableItems();

            case SELL_DATA:
                // ------------------------------------------------
                // Open a dialog for the player to sell survey data
                // ------------------------------------------------
                this.person = dialog.getInteractionTarget().getActivePerson();
                this.personFaction = this.person.getFaction();
                selectSellableItems();
                return true;

            case CAN_ADD_GATE_INTEL:
                // -----------------------
                // Do unknown gates exist?
                // -----------------------
                if (unknownGates == null) unknownGates = getUnknownGates();
                return !unknownGates.isEmpty();

            case ADD_GATE_INTEL:
                // ------------------------------------------------------
                // Create a new intel entry for a (formerly) unknown gate
                // ------------------------------------------------------
                if (unknownGates == null) unknownGates = getUnknownGates();
                if (!unknownGates.isEmpty()) {
                    dialog.getTextPanel().addPara(GATE_ADD_FAILED, Misc.getHighlightColor());
                    return false;
                }
                Global.getSector().getIntelManager().addIntelToTextPanel(
                        new GateIntel(unknownGates.pickAndRemove()), dialog.getTextPanel()
                );
                return true;

            case HAS_EXPLORARIUM_TRANSPONDER:
                // -----------------------------------------------------
                // Can the player disable a salvage derelict's defences?
                // -----------------------------------------------------
                if (!Objects.equals(entity.getCustomEntityType(), Entities.DERELICT_SURVEY_PROBE) & !Objects.equals(entity.getCustomEntityType(), Entities.DERELICT_SURVEY_SHIP)) return false;  // Only works on Explorarium probes and ships

                entityMemory = entity.getMemoryWithoutUpdate();
                log.info("Entity memory keys: "+entityMemory.getKeys());
                log.info("'memory' keys: "+memory.getKeys());

                if(!entityMemory.contains(HPMemFlags.FLEET_HAS_DEFENDERS)) return false;  // No defenders = no effect

                if(!entityMemory.contains(HPMemFlags.FLEET_ALWAYS_EXPLORARIUM_TRANSPONDER)) {
                    if (entityMemory.contains(MemFlags.SALVAGE_SPEC_ID_OVERRIDE))
                        return false;  // Don't mess with entities with unique salvage IDs
                    if (entityMemory.contains(MemFlags.SALVAGE_SPECIAL_DATA))
                        return false;  // Don't mess with entities with special salvage
                    if (entityMemory.contains(MemFlags.SALVAGE_DEFENDER_OVERRIDE))
                        return false;  // Don't mess with entities with special defenders
                    if (Misc.isImportantForReason(entityMemory, null))
                        return false;  // Don't mess with important entities
                }

                return switch (entity.getCustomEntityType()) {
                    case Entities.DERELICT_SURVEY_PROBE -> !ExplorariumTransponder.getFleetMembersWithHullmod(playerFleet.getFleetData()).isEmpty();
                    case Entities.DERELICT_SURVEY_SHIP -> !GuideMk2.getFleetMembersWithHullmod(playerFleet.getFleetData()).isEmpty();
                    default -> false;
                };

            case SET_EXPLORARIUM_TRANSPONDER_SALVAGE:
                // --------------------------------------------------------------
                // Disable a derelict's defence fleet, and assign special salvage
                // --------------------------------------------------------------
                entityMemory = entity.getMemoryWithoutUpdate();
                if (entityMemory.contains(HPMemFlags.FLEET_HAS_DEFENDERS)) {
                    CampaignFleetAPI fleet = entityMemory.getFleet(HPMemFlags.FLEET_DEFENDER_FLEET);
                    ShipRecoverySpecialData data = new ShipRecoverySpecialData(fleet.getName());
                    for (FleetMemberAPI member: fleet.getFleetData().getMembersListCopy()) {
                        data.addShip(
                                new ShipRecoverySpecial.PerShipData(
                                        member.getVariant().getHullVariantId(),
                                        ShipRecoverySpecial.ShipCondition.BATTERED
                                )
                        );
                    }
                    Misc.setSalvageSpecial(entity, data);
                    entityMemory.unset(HPMemFlags.FLEET_DEFENDER_FLEET);
                    entity.removeScriptsOfClass(FleetAdvanceScript.class);
                }
                return true;

            default:
                this.textPanel.addPara(
                        "ERROR: Command '" + params.get(0).getString(memoryMap) + "' is not valid."
                );
        }
        return false;
    }

    /**
     * Finds which gates the player hasn't yet got intel on.
     *
     * @return A fresh picker of unknown gates.
     */
    protected static WeightedRandomPicker<SectorEntityToken> getUnknownGates() {
        // Debug - adds an unknown gate to a system
        for (StarSystemAPI system : Global.getSector().getStarSystems()) {
            if (system.isProcgen() && system.getEntitiesWithTag(Tags.GATE).isEmpty()) {
                SectorEntityToken target = system.addCustomEntity(null, null, Entities.INACTIVE_GATE, null);
                break;
            }
        }

        WeightedRandomPicker<SectorEntityToken> unknownGates = new WeightedRandomPicker<SectorEntityToken>();
        // Search every non-core system for gates
        for (StarSystemAPI system: Global.getSector().getStarSystems()) {
//            if (!system.isEnteredByPlayer()) continue;
            if (!system.isProcgen()) continue;
            if (!system.getEntitiesWithTag(Tags.GATE).isEmpty()) {
                // If there is one in the system, add it to the list
                unknownGates.add(system.getEntitiesWithTag(Tags.GATE).get(0));
            }
        }
        // Now check the player's gate intelligence
        for (IntelInfoPlugin intel : Global.getSector().getIntelManager().getIntel(GateIntel.class)) {
            try {
                // And remove all the gates they know about
                unknownGates.remove(((GateIntel)intel).getGate());
            } catch (Exception e) {
                // This is probably too Pythonic, but pickers have no 'is this in'
                continue;
            }
        }
        return unknownGates;
    }

    /**
     *
     */
    protected void selectSellableItems() {
        CargoAPI copy = getSellableItems();

        final float width = 310f;
        dialog.showCargoPickerDialog(
                SELECT_SELLABLE_MESSAGE, SELECT_SELLABLE_OK, SELECT_SELLABLE_CANCEL, true, width, copy,
                new CargoPickerListener() {
                    public void pickedCargo(CargoAPI cargo) {
                        if (cargo.isEmpty()) {
                            cancelledCargoSelection();
                            return;
                        }
                        cargo.sort();

                        float bounty = 0f;

                        for (CargoStackAPI stack : cargo.getStacksCopy()) {
                            playerCargo.removeItems(stack.getType(), stack.getData(), stack.getSize());
                            AddRemoveCommodity.addStackLossText(stack, textPanel);
                            bounty += getStackValue(stack);
                        }

                        if (bounty > 0f) {
                            playerCargo.getCredits().add(bounty);
                            AddRemoveCommodity.addCreditsGainText((int) bounty, textPanel);

                            CoreReputationPlugin.CustomRepImpact impact = new CoreReputationPlugin.CustomRepImpact();
                            impact.delta = bounty * VALUE_TO_REP_MULT * 0.01f;
                            Global.getSector().adjustPlayerReputation(
                                    new CoreReputationPlugin.RepActionEnvelope(
                                            CoreReputationPlugin.RepActions.CUSTOM, impact,
                                            null, textPanel, true
                                    ),
                                    personFaction.getId()
                            );
                            Global.getSector().adjustPlayerReputation(
                                    new CoreReputationPlugin.RepActionEnvelope(
                                            CoreReputationPlugin.RepActions.CUSTOM, impact,
                                            null, textPanel, true
                                    ),
                                    person
                            );
                            HeliopauseEventIntel.addFactorCreateIfNecessary(
                                    new HeliopauseEventFactorBulk(
                                            (int) (bounty * VALUE_TO_PROGRESS_MULT)
                                    ),
                                    dialog
                            );
                        }
                        person.getMemoryWithoutUpdate().set(BOUNTY_TAG, bounty, 1);
                        FireBest.fire(null, dialog, memoryMap, NEXT_RULE);
                    }

                    public void cancelledCargoSelection() {
                    }

                    public void recreateTextPanel(
                            TooltipMakerAPI panel, CargoAPI cargo, CargoStackAPI pickedUp,
                            boolean pickedUpFromSource, CargoAPI combined
                    ) {
                        float bounty = 0f;
                        for (CargoStackAPI stack : combined.getStacksCopy()) {
                            bounty += stack.getSize() * stack.getBaseValuePerUnit();
                        }
                        float pad = 3f;
                        float small = 5f;
                        float opad = 10f;

                        panel.setParaFontOrbitron();
                        panel.addPara(Misc.ucFirst(personFaction.getDisplayName()), personFaction.getBaseUIColor(), 1f);
                        //panel.addTitle(Misc.ucFirst(faction.getDisplayName()), faction.getBaseUIColor());
                        //panel.addPara(faction.getDisplayNameLong(), faction.getBaseUIColor(), opad);
                        //panel.addPara(faction.getDisplayName() + " (" + entity.getMarket().getName() + ")", faction.getBaseUIColor(), opad);
                        panel.setParaFontDefault();
                        panel.addImage(personFaction.getLogo(), width * 1f, 3f);
                        panel.addPara(
                                SELECT_SELLABLE_RESULT.replace("{{name}}", personFaction.getDisplayName()),
                                opad * 1f, Misc.getHighlightColor(),
                                Misc.getWithDGS(bounty) + Strings.C,
                                Global.getSettings().getString(Events.HELIOPAUSE, "name"),
                                "" + (int) (bounty * VALUE_TO_PROGRESS_MULT),
                                "" + (int) (bounty * VALUE_TO_REP_MULT)
                        );
                    }
                }
        );
    }

    /**
     * Convenience method for getting the value of a stack of items.
     *
     * @param stack A stack of items
     * @return The net sales value of the stack.
     */
    public static float getStackValue(CargoStackAPI stack) {
        return stack.getBaseValuePerUnit() * stack.getSize();
    }

    /**
     * Counts the number of items in the stacks of sellable items.
     *
     * @return True if the player has any sellable items.
     */
    protected boolean playerHasSellableItems() {
        int stacks = 0;
        for (CargoStackAPI stack : getSellableItems().getStacksCopy()) {
            stacks += (int) stack.getSize();
        }
        return stacks > 0;
    }

    /**
     * Checks whether a stack of items is survey data
     *
     * @param stack A stack of items
     * @return True if the stack is survey data
     */
    public static boolean isSurveyStack(CargoStackAPI stack) {
        return stack.isCommodityStack() && Objects.equals(stack.getResourceIfResource().getDemandClass(), "survey_data");
    }

    /**
     * Checks whether a stack of items is topographic data
     *
     * @param stack A stack of items
     * @return True if the stack is topographic data
     */
    public static boolean isTopographicStack(CargoStackAPI stack) {
        return stack.isSpecialStack() && Objects.equals(
                stack.getSpecialItemSpecIfSpecial().getId(), Items.TOPOGRAPHIC_DATA
        );
    }

    /**
     * Filters the player's inventory to only sellable items
     *
     * @return A CargoAPI containing only sellable items.
     */
    protected CargoAPI getSellableItems() {
        CargoAPI copy = Global.getFactory().createCargo(false);
        for (CargoStackAPI stack : playerFleet.getCargo().getStacksCopy()) {
            boolean match = isSurveyStack(stack) || isTopographicStack(stack);
            if (match) {
                copy.addFromStack(stack);
            }
        }
        copy.sort();
        return copy;
    }
}
