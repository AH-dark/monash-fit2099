package game.grounds.travel;

import game.travel.Destination;
import game.travel.FallEffect;

import java.util.List;
import java.util.Random;

/**
 * A ladder leading between the farm and the mines.
 *
 * <p>A ladder is fixed in place and can only be used while standing on it. Climbing
 * one risks a fall, but a fall never stops the journey.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class Ladder extends TeleportGround {

    /**
     * Damage taken by a climber who loses their footing.
     */
    public static final int FALL_DAMAGE = 25;

    /**
     * Constructor using a new random source.
     *
     * @param destinations where this ladder leads
     */
    public Ladder(List<Destination> destinations) {
        this(destinations, new Random());
    }

    /**
     * Constructor using an injectable random source.
     *
     * @param destinations where this ladder leads
     * @param random the random source deciding whether the climber falls
     */
    public Ladder(List<Destination> destinations, Random random) {
        super('H', "Ladder", destinations, List.of(new FallEffect(FALL_DAMAGE, random)), "climbs");
    }
}
