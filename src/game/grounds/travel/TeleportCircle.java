package game.grounds.travel;

import game.travel.Destination;
import game.travel.IgniteSurroundingsEffect;

import java.util.List;

/**
 * A teleportation circle that carries an actor to a location chosen in advance.
 *
 * <p>Arriving by circle leaves the surrounding ground burning, though the tile the
 * traveller lands on is spared.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class TeleportCircle extends TeleportGround {

    /**
     * How many turns each fire left by an arrival burns for.
     */
    public static final int FIRE_LIFESPAN = 2;

    /**
     * Damage per turn suffered by anyone that fire burns.
     */
    public static final int FIRE_BURN_DAMAGE = 5;

    /**
     * How many turns that burn lasts on its victim.
     */
    public static final int FIRE_BURN_DURATION = 3;

    /**
     * Constructor.
     *
     * @param destinations where this circle leads
     */
    public TeleportCircle(List<Destination> destinations) {
        super('*', "Teleportation circle", destinations,
                List.of(new IgniteSurroundingsEffect(
                        FIRE_LIFESPAN, FIRE_BURN_DAMAGE, FIRE_BURN_DURATION)),
                "teleports");
    }
}
