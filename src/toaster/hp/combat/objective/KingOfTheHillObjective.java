package toaster.hp.combat.objective;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.graphics.SpriteAPI;
import com.fs.starfarer.combat.entities.BattleObjective;
import com.fs.starfarer.ui.impl.V;
import org.lwjgl.util.vector.Vector2f;

import java.util.Map;

/**
 * Copy of LazyLib's EntityBase as it can't be extended.
 *
 * @author LazyWizard originally, Toaster modified.
 */
public class KingOfTheHillObjective extends BattleObjective {

    public KingOfTheHillObjective(String type, Vector2f location) {
        super(type, location, Importance.NORMAL );

    }
}

//public class KingOfTheHillObjective implements BattleObjectiveAPI {
//    protected static String SPRITE_CATEGORY = "objectives";
//    protected static String ID = "aaa";
//    protected static String NAME = "aaa";
//    protected static String ICON_SPRITE = "aaa";
//    protected static String BATTLE_SPRITE = "aaa";
//
//    private Vector2f location = null;
//
//
//    public KingOfTheHillObjective(float x, float y) {
//        this.location = new Vector2f(x, y);
//    }
//
//    public String getType() { return ID; }
//    public BattleObjectiveAPI.Importance getImportance() { return BattleObjectiveAPI.Importance.NORMAL; }
//    public String getDisplayName() { return NAME;}
//
//
//    public SpriteAPI getSprite() { return Global.getSettings().getSprite(SPRITE_CATEGORY, ID); }
//
//    public void setSprite(SpriteAPI sprite) { }
//
//    public float getBattleSizeFractionBonus() { return 0f;}
//    public String getIconSpriteName() { return ICON_SPRITE; }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public Vector2f getLocation()
//    {
//        return new Vector2f(0f, 0f);
//    }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public Vector2f getVelocity()
//    {
//        return new Vector2f(0f, 0f);
//    }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public float getFacing()
//    {
//        return 0;
//    }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public void setFacing(float facing) { }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public float getAngularVelocity()
//    {
//        return 0f;
//    }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public void setAngularVelocity(float angVel) { }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public int getOwner()
//    {
//        return 100;
//    }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public void setOwner(int owner) { }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public float getCollisionRadius()
//    {
//        return 0f;
//    }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public CollisionClass getCollisionClass()
//    {
//        return CollisionClass.NONE;
//    }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public void setCollisionClass(CollisionClass collisionClass) { }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public float getMass()
//    {
//        return 0f;
//    }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public void setMass(float mass) { }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public BoundsAPI getExactBounds()
//    {
//        return null;
//    }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public ShieldAPI getShield()
//    {
//        return null;
//    }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public float getHullLevel()
//    {
//        return 1f;
//    }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public float getHitpoints()
//    {
//        return 1f;
//    }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public float getMaxHitpoints()
//    {
//        return 1f;
//    }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public void setCollisionRadius(float arg0) { }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public Object getAI()
//    {
//        return null;
//    }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public boolean isExpired()
//    {
//        return false;
//    }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public void setCustomData(String s, Object o) { }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public void removeCustomData(String s) { }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public Map<String, Object> getCustomData()
//    {
//        return null;
//    }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public void setHitpoints(float hitpoints) { }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public boolean isPointInBounds(Vector2f p)
//    {
//        return false;
//    }
//
//    /**
//     * <small><i>NONFUNCTIONAL/PLACEHOLDER</i></small>
//     */
//    public boolean wasRemoved()
//    {
//        return false;
//    }
//}
