package game.grounds;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.BreakAction;
import game.capabilities.Breakable;
import game.capabilities.Splashable;
import game.items.minerals.Stone;
import game.items.potions.Potion;
import game.travel.Destination;
import game.travel.RandomAdjacentDestination;

import java.util.Random;

/**
 * A rock blocking the way through the mines, which can be broken with a pickaxe
 * or blown apart by a nearby potion splash.
 *
 * @author Haoran Qin
 * Modified by: Yenn Hui Yan
 */
public class Rock extends Ground implements Breakable, Splashable {
    /**
     * Random source deciding whether breaking releases a shockwave.
     */
    protected final Random random;

    /**
     * Where the shockwave throws the breaker, when one is released.
     */
    private final Destination shockwave;

    /**
     * Constructor using a new random source.
     */
    public Rock() {
        this(new Random());
    }

    /**
     * Constructor using an injectable random source.
     *
     * @param random the random source
     */
    public Rock(Random random) {
        super('O', "Rock");
        this.random = random;
        this.shockwave = new RandomAdjacentDestination(random);
    }

    /**
     * Rocks cannot be entered; the way has to be broken open first.
     *
     * @param actor the actor attempting to enter
     * @return always false
     */
    @Override
    public boolean canActorEnter(Actor actor) {
        return false;
    }

    /**
     * Offers a break action to an actor who can reach this rock.
     *
     * @param actor the actor querying actions
     * @param location the location of this rock
     * @param direction the direction of this rock from the actor
     * @return the available break action
     */
    @Override
    public ActionList allowableActions(Actor actor, Location location, String direction) {
        ActionList actions = new ActionList();
        actions.add(new BreakAction(this, location));
        return actions;
    }

    /**
     * Breaks the rock, dropping a stone and possibly releasing a shockwave.
     *
     * <p>The shockwave spreads out from the rock, so the breaker is thrown onto a tile
     * beside the rock rather than beside wherever they happened to be standing. It is
     * resolved through a destination strategy, which filters out tiles the breaker
     * could not legally occupy. When every neighbouring tile is blocked the shockwave
     * simply comes to nothing rather than moving the actor onto an occupied tile,
     * which the engine would reject.
     *
     * @param actor the actor doing the breaking
     * @param epicentre the location of this rock
     * @return a description of what happened
     */
    @Override
    public String breakApart(Actor actor, Location epicentre) {
        epicentre.setGround(new Dirt());
        epicentre.addItem(new Stone());
        String result = actor + " breaks the Rock and a Stone tumbles out.";

        if (random.nextInt(2) == 0) {
            Location landing = shockwave.resolve(actor, epicentre);
            if (landing != null) {
                epicentre.map().moveActor(actor, landing);
                result += " A shockwave throws " + actor + " aside.";
            } else {
                result += " A shockwave rolls past " + actor + " with nowhere to throw them.";
            }
        }
        return result;
    }

    /**
     * Explodes when a potion splashes nearby: the Rock bursts into Dirt and two Stones,
     * and the impact sets off any neighboring ground that reacts to splashes, so a
     * line of rocks can blow open in a chain. The blast does no damage.
     *
     * @param potion   the potion that shattered
     * @param location where this Rock is
     * @return a description of the reaction
     */
    @Override
    public String onSplash(Potion potion, Location location) {

        if (location.getGround() != this) {
            return "";   // already blown up earlier in the chain
        }

        location.setGround(new Dirt());
        location.addItem(new Stone());
        location.addItem(new Stone());
        StringBuilder result = new StringBuilder("The Rock at " + location + " explodes into two Stones!");

        for (Location tile : location.getNearbyLocations(1)) {
            tile.getGround().asCapability(Splashable.class).ifPresent(neighbour -> {
                String chained = neighbour.onSplash(potion, tile);
                if (chained != null && !chained.isBlank()) {
                    result.append(System.lineSeparator()).append(chained);
                }
            });
        }
        return result.toString();
    }
}
