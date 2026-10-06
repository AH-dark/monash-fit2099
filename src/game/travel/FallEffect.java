package game.travel;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;

import java.util.Random;

/**
 * The risk of losing one's footing while travelling, as happens on a ladder.
 *
 * <p>A fall hurts but never stops the journey, so this is applied after the traveller
 * has already arrived.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class FallEffect implements TravelEffect {

    private final int damage;
    private final Random random;

    /**
     * Constructor using a new random source.
     *
     * @param damage the damage taken by a traveller who falls
     */
    public FallEffect(int damage) {
        this(damage, new Random());
    }

    /**
     * Constructor using an injectable random source.
     *
     * @param damage the damage taken by a traveller who falls
     * @param random the random source deciding whether the traveller falls
     */
    public FallEffect(int damage, Random random) {
        this.damage = damage;
        this.random = random;
    }

    /**
     * Decides whether the traveller keeps their footing, and hurts them if not.
     *
     * @param actor the travelling actor
     * @param origin where the actor set off from
     * @param destination where the actor arrived
     * @return a description of the fall, or an empty string when there was none
     */
    @Override
    public String apply(Actor actor, Location origin, Location destination) {
        if (random.nextInt(2) != 0) {
            return "";
        }
        actor.hurt(damage);
        return " " + actor + " loses their footing on the way and takes " + damage + " damage.";
    }
}
