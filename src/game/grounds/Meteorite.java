package game.grounds;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.BreakAction;
import game.capabilities.Breakable;
import game.items.minerals.CopperOre;
import game.items.minerals.Diamond;

import java.util.Objects;
import java.util.Random;

/**
 * A meteorite lodged in the farm after a meteorite impact. It blocks the tile
 * until someone breaks it open with a pickaxe.
 */
public class Meteorite extends Ground implements Breakable {
    /**
     * The percentage chance that breaking the meteorite also reveals a diamond.
     */
    public static final int DIAMOND_CHANCE = 25;

    private final Random random;

    /**
     * Creates a meteorite.
     *
     * @param random decides whether a diamond is found inside
     */
    public Meteorite(Random random) {
        super('%', "Meteorite");
        this.random = Objects.requireNonNull(random);
    }

    /**
     * Nobody can stand on a meteorite.
     *
     * @param actor the actor trying to enter
     * @return false
     */
    @Override
    public boolean canActorEnter(Actor actor) {
        return false;
    }

    /**
     * Offers to break the meteorite open.
     *
     * @param actor the actor next to the meteorite
     * @param location the tile the meteorite is on
     * @param direction the direction of the meteorite from the actor
     * @return the break action
     */
    @Override
    public ActionList allowableActions(Actor actor, Location location, String direction) {
        ActionList actions = new ActionList();
        actions.add(new BreakAction(this, location));
        return actions;
    }

    /**
     * Cracks the meteorite open, leaving dirt, a copper ore and possibly a diamond.
     *
     * @param actor the actor breaking the meteorite
     * @param epicentre the tile the meteorite is on
     * @return a description of what was found
     */
    @Override
    public String breakApart(Actor actor, Location epicentre) {
        epicentre.setGround(new Dirt());
        epicentre.addItem(new CopperOre());
        String result = actor + " cracks open the Meteorite and a Copper ore spills out.";
        if (random.nextInt(100) < DIAMOND_CHANCE) {
            epicentre.addItem(new Diamond());
            result += " A Diamond glints in the crater.";
        }
        return result;
    }
}
