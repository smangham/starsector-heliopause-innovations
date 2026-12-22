package toaster.hp.combat.battle;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.impl.combat.BattleCreationPluginImpl;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;

import java.util.Random;

public class KotHBattleCreationPlugin extends BattleCreationPluginImpl {
    public KotHBattleCreationPlugin()
    {}

    @Override
    protected void addObjectives(MissionDefinitionAPI loader, int num, Random random) {
        addObjectiveAt(0.5f, 0.5f, 0f, 0f, "tstHP_objective_koth", new Random());
//        loader.addObjective();
    }
}
