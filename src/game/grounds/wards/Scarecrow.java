package game.grounds.wards;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.areas.AreaShape;
import game.areas.SquareArea;
import game.events.EventKind;
import game.events.HazardWard;
import game.grounds.Dirt;

/**
 * A scarecrow that keeps crows away from the crops around it.
 *
 * <p>Each raid it turns away batters it a little more, however many crops it
 * protected that raid, and once it is worn out it collapses back into dirt.
 */
public class Scarecrow extends Ground implements HazardWard {
    /**
     * How many raids a new scarecrow can turn away.
     */
    public static final int DEFAULT_DURABILITY = 3;
    /**
     * How many tiles the scarecrow's protection reaches in every direction.
     */
    public static final int RADIUS = 2;

    private final AreaShape coverage = new SquareArea(RADIUS);
    private int durability;

    /**
     * Creates a scarecrow with the default durability.
     */
    public Scarecrow() {
        this(DEFAULT_DURABILITY);
    }

    /**
     * Creates a scarecrow that can turn away the given number of raids.
     *
     * @param durability how many raids it survives; must be positive
     * @throws IllegalArgumentException if the durability is not positive
     */
    public Scarecrow(int durability) {
        super('&', "Scarecrow");
        if (durability <= 0) {
            throw new IllegalArgumentException("A scarecrow needs positive durability.");
        }
        this.durability = durability;
    }

    /**
     * Nobody can stand on a scarecrow.
     *
     * @param actor the actor trying to enter
     * @return false
     */
    @Override
    public boolean canActorEnter(Actor actor) {
        return false;
    }

    @Override
    public boolean counters(EventKind kind) {
        return kind == EventKind.CROWS;
    }

    @Override
    public AreaShape coverage() {
        return coverage;
    }

    /**
     * Frightens the crows away from the target crop.
     *
     * @param kind the kind of event being intercepted
     * @param post the tile the scarecrow stands on
     * @param target the crop the crows were after
     * @return a description of the scare
     */
    @Override
    public String intercept(EventKind kind, Location post, Location target) {
        return "The Scarecrow at " + post + " frightens the crows away from the "
                + target.getGround() + " at " + target + ".";
    }

    /**
     * Loses one point of durability for the raid, regardless of how many targets it
     * protected during that raid, and collapses into dirt once none remains.
     *
     * @param post the tile the scarecrow stands on
     * @return a description of the collapse, or null while durability remains
     */
    @Override
    public String wear(Location post) {
        durability--;
        if (durability <= 0) {
            post.setGround(new Dirt());
            return "Battered by the flock, the Scarecrow at " + post + " collapses.";
        }
        return null;
    }
}
