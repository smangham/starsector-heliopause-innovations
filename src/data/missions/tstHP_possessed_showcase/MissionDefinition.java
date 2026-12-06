package data.missions.tstHP_possessed_showcase;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BattleCreationContext;
import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;
import toaster.hp.campaign.ids.HPFactions;
import toaster.hp.campaign.ids.MenuMissions;
import toaster.hp.campaign.ids.Variants;
import toaster.hp.combat.battle.EnemyFlankPlugin;

import java.util.ArrayList;
import java.util.List;


@SuppressWarnings("unused")
public class MissionDefinition implements MissionDefinitionPlugin {
    public static final String ID = MenuMissions.POSSESSED_SHOWCASE;

	public void defineMission(MissionDefinitionAPI api) {
		// Set up the fleets so we can add ships and fighter wings to them.
		// In this scenario, the fleets are attacking each other, but
		// in other scenarios, a fleet may be defending or trying to escape
        api.initFleet(FleetSide.PLAYER, Global.getSettings().getFactionSpec(HPFactions.POSSESSED).getShipNamePrefix(), FleetGoal.ATTACK, false, 5);
        api.initFleet(FleetSide.ENEMY, Global.getSettings().getFactionSpec(Factions.INDEPENDENT).getShipNamePrefix(), FleetGoal.ATTACK, true);

		// Set a small blurb for each fleet that shows up on the mission detail and
		// mission results screens to identify each side.
		api.setFleetTagline(FleetSide.PLAYER, Global.getSettings().getString(ID, "fleet_player"));
		api.setFleetTagline(FleetSide.ENEMY, Global.getSettings().getString(ID, "fleet_enemy"));
		
		// These show up as items in the bulleted list under 
		// "Tactical Objectives" on the mission detail screen
		api.addBriefingItem(Global.getSettings().getString(ID, "briefing_item_1"));

		// Set up the player's fleet.  Variant names come from the
		// files in data/variants and data/variants/fighters
        api.addToFleet(FleetSide.PLAYER, Variants.PROBE_VONNEUMANN, FleetMemberType.SHIP, Global.getSettings().getString(ID, "flagship_name"), true);
        api.addToFleet(FleetSide.PLAYER, Variants.POSSESSED_VENTURE, FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.PLAYER, Variants.POSSESSED_TARSUS, FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.PLAYER, Variants.POSSESSED_SHEPHERD, FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.PLAYER, Variants.POSSESSED_STARLINER, FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.PLAYER, Variants.POSSESSED_MULE, FleetMemberType.SHIP, false);

		// Set up the enemy fleet.
        api.addToFleet(FleetSide.ENEMY, Variants.VENTURE_EXPLORATION, FleetMemberType.SHIP, true);
        api.addToFleet(FleetSide.ENEMY, Variants.WAYFARER_STANDARD, FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, Variants.HAMMERHEAD_BALANCED, FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, Variants.CONDOR_SUPPORT, FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, Variants.LASHER_STANDARD, FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.ENEMY, Variants.MULE_STANDARD, FleetMemberType.SHIP, false);


        // Set up the map.
		float width = 18000f;
		float height = 18000f;
		api.initMap(-width/2f, width/2f, -height/2f, height/2f);
		
		float minX = -width/2f;
		float minY = -height/2f;

		BattleCreationContext context = new BattleCreationContext(
				null, null, null, null
		);
	}
}
