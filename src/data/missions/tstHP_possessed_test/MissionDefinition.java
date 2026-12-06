package data.missions.tstHP_possessed_test;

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
    public static final String ID = MenuMissions.POSSESSED_TEST;

	public void defineMission(MissionDefinitionAPI api) {
		// Set up the fleets so we can add ships and fighter wings to them.
		// In this scenario, the fleets are attacking each other, but
		// in other scenarios, a fleet may be defending or trying to escape
        api.initFleet(FleetSide.PLAYER, Global.getSettings().getFactionSpec(Factions.INDEPENDENT).getShipNamePrefix(), FleetGoal.ESCAPE, false, 5);
        api.initFleet(FleetSide.ENEMY, Global.getSettings().getFactionSpec(HPFactions.POSSESSED).getShipNamePrefix(), FleetGoal.ATTACK, true);

		// Set a small blurb for each fleet that shows up on the mission detail and
		// mission results screens to identify each side.
		api.setFleetTagline(FleetSide.PLAYER, Global.getSettings().getString(ID, "fleet_player"));
		api.setFleetTagline(FleetSide.ENEMY, Global.getSettings().getString(ID, "fleet_enemy"));
		
		// These show up as items in the bulleted list under 
		// "Tactical Objectives" on the mission detail screen
		api.addBriefingItem(Global.getSettings().getString(ID, "briefing_item_1"));

		// Set up the player's fleet.  Variant names come from the
		// files in data/variants and data/variants/fighters
        api.addToFleet(FleetSide.PLAYER, Variants.PINNACLE_EXPLORATION, FleetMemberType.SHIP, Global.getSettings().getString(ID, "flagship_name"), true);
        api.addToFleet(FleetSide.PLAYER, Variants.VENTURE_EXPLORATION, FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.PLAYER, Variants.HAMMERHEAD_BALANCED, FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.PLAYER, Variants.WAYFARER_STANDARD, FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.PLAYER, Variants.VIGILANCE_SUPPORT, FleetMemberType.SHIP, false);

		// Set up the enemy fleet.
        List<FleetMemberAPI> deployLeft = new ArrayList<>();
        deployLeft.add(api.addToFleet(FleetSide.ENEMY, Variants.POSSESSED_VENTURE, FleetMemberType.SHIP, true));
        deployLeft.add(api.addToFleet(FleetSide.ENEMY, Variants.POSSESSED_TARSUS, FleetMemberType.SHIP, false));
        deployLeft.add(api.addToFleet(FleetSide.ENEMY, Variants.POSSESSED_SHEPHERD, FleetMemberType.SHIP, false));
        deployLeft.add(api.addToFleet(FleetSide.ENEMY, Variants.POSSESSED_MULE, FleetMemberType.SHIP, false));

        List<FleetMemberAPI> deployRight = new ArrayList<>();
        deployRight.add(api.addToFleet(FleetSide.ENEMY, Variants.POSSESSED_STARLINER, FleetMemberType.SHIP, false));
        deployRight.add(api.addToFleet(FleetSide.ENEMY, Variants.POSSESSED_TARSUS, FleetMemberType.SHIP, false));
        deployRight.add(api.addToFleet(FleetSide.ENEMY, Variants.POSSESSED_SHEPHERD, FleetMemberType.SHIP, false));
        deployRight.add(api.addToFleet(FleetSide.ENEMY, Variants.POSSESSED_SHEPHERD, FleetMemberType.SHIP, false));

        // Set up the map.
		float width = 18000f;
		float height = 18000f;
		api.initMap(-width/2f, width/2f, -height/2f, height/2f);
		
		float minX = -width/2f;
		float minY = -height/2f;

        for (int i = 0; i < 10; i++) {
            float x = (float) Math.random() * width - width/2f;
            float y = (float) Math.random() * height - height/2f;
            float radius = 750f + (float) Math.random() * 500f;
            api.addNebula(x, y, radius);
        }

        api.addNebula(minX + width * 0.8f - 2000f, minY + height * 0.4f, 1500f);
        api.addNebula(minX + width * 0.8f - 2000f, minY + height * 0.5f, 1500f);
        api.addNebula(minX + width * 0.8f - 2000f, minY + height * 0.6f, 1500f);

		BattleCreationContext context = new BattleCreationContext(
				null, null, null, null
		);
        context.setInitialEscapeRange(4000f);
        context.setPursuitRangeModifier(500f);
        api.addPlugin(new EnemyFlankPlugin(context, deployLeft, deployRight));
	}
}
