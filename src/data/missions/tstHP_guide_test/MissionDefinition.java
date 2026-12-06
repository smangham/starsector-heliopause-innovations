package data.missions.tstHP_guide_test;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BattleCreationContext;
import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.impl.campaign.ids.Planets;
import com.fs.starfarer.api.impl.campaign.ids.Stats;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;
import toaster.hp.campaign.ids.HPFactions;
import toaster.hp.campaign.ids.MenuMissions;
import toaster.hp.campaign.ids.Variants;


@SuppressWarnings("unused")
public class MissionDefinition implements MissionDefinitionPlugin {
    private static final String ID = MenuMissions.GUIDE_TEST;

	public void defineMission(MissionDefinitionAPI api) {
		// Set up the fleets so we can add ships and fighter wings to them.
		// In this scenario, the fleets are attacking each other, but
		// in other scenarios, a fleet may be defending or trying to escape
        api.initFleet(FleetSide.PLAYER, Global.getSettings().getFactionSpec(HPFactions.HELIOPAUSE).getShipNamePrefix(), FleetGoal.ATTACK, false, 5);
        api.initFleet(FleetSide.ENEMY, Global.getSettings().getFactionSpec(HPFactions.POSSESSED).getShipNamePrefix(), FleetGoal.ATTACK, true);

		// Set a small blurb for each fleet that shows up on the mission detail and
		// mission results screens to identify each side.
        api.setFleetTagline(FleetSide.PLAYER, Global.getSettings().getString(ID, "fleet_player"));
        api.setFleetTagline(FleetSide.ENEMY, Global.getSettings().getString(ID, "fleet_enemy"));
		
		// These show up as items in the bulleted list under 
		// "Tactical Objectives" on the mission detail screen
        api.addBriefingItem(Global.getSettings().getString(ID, "briefing_item_1"));
        api.addBriefingItem(Global.getSettings().getString(ID, "briefing_item_2"));

		// Set up the player's fleet.  Variant names come from the
		// files in data/variants and data/variants/fighters
        api.addToFleet(FleetSide.PLAYER, Variants.GUIDE_MK2_PROTOTYPE, FleetMemberType.SHIP, Global.getSettings().getString(ID, "flagship_name"), true);
//		api.addToFleet(FleetSide.PLAYER, Variants.GUIDE_EXPLORATION, FleetMemberType.SHIP, Global.getSettings().getString(ID, "flagship_name"), true);
        api.addToFleet(FleetSide.PLAYER, Variants.DERELICT_BASTILLION_TELEOPERATED, FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.PLAYER, Variants.DERELICT_BERZERKER_TELEOPERATED, FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.PLAYER, Variants.DERELICT_WARDEN_TELEOPERATED, FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.PLAYER, Variants.DERELICT_PICKET_TELEOPERATED, FleetMemberType.SHIP, false);

        api.addToFleet(FleetSide.PLAYER, Variants.DROVER_STRIKE, FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.PLAYER, Variants.BRAWLER_ASSAULT, FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.PLAYER, Variants.MULE_STANDARD, FleetMemberType.SHIP, false);
        api.addToFleet(FleetSide.PLAYER, Variants.VANGUARD_ATTACK, FleetMemberType.SHIP, false);

		// Set up the enemy fleet.
        api.addToFleet(FleetSide.ENEMY, Variants.FALCON_XIV_ESCORT, FleetMemberType.SHIP,  true);
        api.addToFleet(FleetSide.ENEMY, Variants.EAGLE_XIV_ELITE, FleetMemberType.SHIP,  false);
        api.addToFleet(FleetSide.ENEMY, Variants.ENFORCER_XIV_ELITE, FleetMemberType.SHIP,  false);
        api.addToFleet(FleetSide.ENEMY, Variants.LASHER_STANDARD, FleetMemberType.SHIP,  false);
        api.addToFleet(FleetSide.ENEMY, Variants.LASHER_STANDARD, FleetMemberType.SHIP,  false);
        api.addToFleet(FleetSide.ENEMY, Variants.WOLF_HEGEMONY_ASSAULT, FleetMemberType.SHIP,  false);
        api.addToFleet(FleetSide.ENEMY, Variants.CONDOR_SUPPORT, FleetMemberType.SHIP,  false);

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

        api.addPlanet(width * 0.1f, -height * 0.15f, 250f, Planets.BARREN, 0f);
        api.addAsteroidField(minX + width * 0.5f, minY + height * 0.5f, 45f, 500f + height / 2f, 50f, 100f, 100);
        BattleCreationContext context = new BattleCreationContext(
				null, null, null, null
		);
	}
}
