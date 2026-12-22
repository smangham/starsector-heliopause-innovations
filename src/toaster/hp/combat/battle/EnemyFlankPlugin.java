package toaster.hp.combat.battle;

import java.util.List;

import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.combat.entities.BattleObjective;


/**
 * Plugin to move particular spawned ships across the left and right sides of the map.
 */
public class EnemyFlankPlugin extends BaseEveryFrameCombatPlugin {
    private CombatEngineAPI engine;
    private BattleCreationContext context;

    private final List<FleetMemberAPI> deployLeft;
    private final List<FleetMemberAPI> deployRight;

    public EnemyFlankPlugin(BattleCreationContext context, List<FleetMemberAPI> deployLeft, List<FleetMemberAPI> deployRight) {
        this.context = context;
        this.deployLeft = deployLeft;
        this.deployRight = deployRight;
    }
    public void init(CombatEngineAPI engine) {
        this.engine = engine;
    }

    private float elapsed = 0f;
    private boolean setup = false;

    /**
     * Returns the fractional position along an axis.
     *
     * @param min       Minimum value on this axis
     * @param range     Range across this axis (e.g. height/width)
     * @param value     Value within that range
     * @return          Scaled value (0-1, in theory)
     */
    protected float getFractionalPos(float min, float range, float value) {
       return (value - min) / range;
    }

    /**
     * Once the enemy fleet spawns, re-deploy them across the left and right sides of the map
     *
     * @param amount    Time elapsed since last frame.
     * @param events    Mouse input events.
     */
    public void advance(float amount, List<InputEventAPI> events) {
        // We've done the setup
        if (setup) return;

        float width = engine.getMapWidth();
        float height = engine.getMapHeight();

        float minX = -width/2;
        float minY = -height/2;

        CombatFleetManagerAPI manager = engine.getFleetManager(FleetSide.ENEMY);
        if (manager.getDeployedCopyDFM().isEmpty()) return;

        // The enemy fleet is deployed, so let's move them to the right spot
        for (DeployedFleetMemberAPI deployedMember : manager.getDeployedCopyDFM()) {
            if (deployLeft.contains(deployedMember.getMember())) {
                deployedMember.getLocation().set(
                        minX + width * getFractionalPos(minY, height, deployedMember.getLocation().getY()),
                        minY + height * getFractionalPos(minX, width, deployedMember.getLocation().getX())
                );
                deployedMember.getShip().setFacing(0f);
            } else if (deployRight.contains(deployedMember.getMember())) {
                deployedMember.getLocation().set(
                        (minX + width) - width * getFractionalPos(minY, height, deployedMember.getLocation().getY()),
                        minY + height * getFractionalPos(minX, width, deployedMember.getLocation().getX())
                );
                deployedMember.getShip().setFacing(180f);
            }
        }
        setup = true;
    }
}

