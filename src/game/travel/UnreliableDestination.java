package game.travel;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;

import java.util.Random;

/**
 * A destination that sometimes sends the traveller somewhere other than they chose.
 *
 * <p>This wraps another destination rather than replacing it, so unreliability can be
 * added to any existing way of travelling without that mechanism knowing anything
 * about it. The menu still names the intended destination, because the traveller has
 * no way of telling in advance that the journey will go wrong.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class UnreliableDestination implements Destination {

    private final Destination intended;
    private final Destination fallback;
    private final Random random;

    /**
     * Constructor using a new random source.
     *
     * @param intended where the traveller means to go
     * @param fallback where they end up when the journey goes wrong
     */
    public UnreliableDestination(Destination intended, Destination fallback) {
        this(intended, fallback, new Random());
    }

    /**
     * Constructor using an injectable random source.
     *
     * @param intended where the traveller means to go
     * @param fallback where they end up when the journey goes wrong
     * @param random the random source deciding whether the journey goes wrong
     */
    public UnreliableDestination(Destination intended, Destination fallback, Random random) {
        this.intended = intended;
        this.fallback = fallback;
        this.random = random;
    }

    /**
     * Resolves either the intended destination or, when the journey goes wrong, the
     * fallback.
     *
     * @param actor the travelling actor
     * @param origin the location the actor is setting off from
     * @return where the actor actually ends up
     */
    @Override
    public Location resolve(Actor actor, Location origin) {
        if (random.nextInt(2) == 0) {
            return intended.resolve(actor, origin);
        }
        return fallback.resolve(actor, origin);
    }

    /**
     * Describes the intended destination only.
     *
     * <p>The fallback is deliberately left out, because the traveller chooses where
     * they mean to go and only discovers the malfunction once it has happened.
     *
     * @return the description of the intended destination
     */
    @Override
    public String describe() {
        return intended.describe();
    }
}
