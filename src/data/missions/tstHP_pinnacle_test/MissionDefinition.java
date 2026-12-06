package data.missions.tstHP_pinnacle_test;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BattleCreationContext;
import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;
import toaster.hp.campaign.ids.MenuMissions;
import toaster.hp.campaign.ids.Variants;


@SuppressWarnings("unused")
public class MissionDefinition implements MissionDefinitionPlugin {
    private static final String ID = MenuMissions.PINNACLE_TEST;

	public void defineMission(MissionDefinitionAPI api) {
		// Set up the fleets so we can add ships and fighter wings to them.
		// In this scenario, the fleets are attacking each other, but
		// in other scenarios, a fleet may be defending or trying to escape
		api.initFleet(FleetSide.PLAYER, Global.getSettings().getFactionSpec(Factions.INDEPENDENT).getShipNamePrefix(), FleetGoal.ATTACK, false, 5);
		api.initFleet(FleetSide.ENEMY, Global.getSettings().getFactionSpec(Factions.TRITACHYON).getShipNamePrefix(), FleetGoal.ATTACK, true);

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
        api.addToFleet(FleetSide.PLAYER, Variants.HOLIDAY_MK1, FleetMemberType.SHIP, false);
//        api.addToFleet(FleetSide.PLAYER, Variants.PINNACLE_MK1, FleetMemberType.SHIP, false);
//        api.addToFleet(FleetSide.PLAYER, Variants.PINNACLE_BOSS, FleetMemberType.SHIP, false);
//        api.addToFleet(FleetSide.PLAYER, Variants.POSSESSED_STARLINER, FleetMemberType.SHIP, false);
//        api.addToFleet(FleetSide.PLAYER, Variants.POSSESSED_SHEPHERD, FleetMemberType.SHIP, false);
//        api.addToFleet(FleetSide.PLAYER, Variants.POSSESSED_TARSUS, FleetMemberType.SHIP, false);

        api.addToFleet(FleetSide.PLAYER, Variants.VENTURE_EXPLORATION, FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.PLAYER, Variants.HAMMERHEAD_BALANCED, FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.PLAYER, Variants.WAYFARER_STANDARD, FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.PLAYER, Variants.VIGILANCE_SUPPORT, FleetMemberType.SHIP, false);

		// Set up the enemy fleet.
        api.addToFleet(FleetSide.ENEMY, Variants.FURY_SUPPORT, FleetMemberType.SHIP,  true);
        api.addToFleet(FleetSide.ENEMY, Variants.MEDUSA_PD, FleetMemberType.SHIP,  false);
        api.addToFleet(FleetSide.ENEMY, Variants.BRAWLER_TT_STANDARD, FleetMemberType.SHIP,  false);
        api.addToFleet(FleetSide.ENEMY, Variants.SHRIKE_ATTACK, FleetMemberType.SHIP,  false);
        api.addToFleet(FleetSide.ENEMY, Variants.WOLF_ASSAULT, FleetMemberType.SHIP,  false);
        api.addToFleet(FleetSide.ENEMY, Variants.WOLF_ASSAULT, FleetMemberType.SHIP,  false);
		
		// Set up the map.
		float width = 18000f;
		float height = 18000f;
		api.initMap((float)-width/2f, (float)width/2f, (float)-height/2f, (float)height/2f);
		
		float minX = -width/2f;
		float minY = -height/2f;

        for (int i = 0; i < 10; i++) {
            float x = (float) Math.random() * width - width/2;
            float y = (float) Math.random() * height - height/2;
            float radius = 750f + (float) Math.random() * 500f;
            api.addNebula(x, y, radius);
        }

        api.addNebula(minX + width * 0.8f - 2000, minY + height * 0.4f, 1500f);
        api.addNebula(minX + width * 0.8f - 2000, minY + height * 0.5f, 1500f);
        api.addNebula(minX + width * 0.8f - 2000, minY + height * 0.6f, 1500f);

		BattleCreationContext context = new BattleCreationContext(
				null, null, null, null
		);
	}
}
