package game.grounds.wards;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.areas.AreaShape;
import game.areas.DiamondArea;
import game.areas.SquareArea;
import game.capabilities.Chargeable;
import game.events.EventKind;
import game.events.HazardWard;
import game.items.BatteryPack;

/**
 * A lightning rod that draws nearby lightning strikes onto itself.
 *
 * <p>The captured bolt condenses into a battery pack at the rod's base and charges
 * the chargeable ground around it.
 */
public class LightningRod extends Ground implements HazardWard {
    /**
     * How many orthogonal steps the rod's protection reaches.
     */
    public static final int RADIUS = 3;

    private final AreaShape coverage = new DiamondArea(RADIUS);
    private final AreaShape discharge = new SquareArea(1);

    /**
     * Creates a lightning rod.
     */
    public LightningRod() {
        super('|', "Lightning rod");
    }

    /**
     * Nobody can stand on a lightning rod.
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
        return kind == EventKind.LIGHTNING;
    }

    @Override
    public AreaShape coverage() {
        return coverage;
    }

    /**
     * Takes the bolt, leaves a battery pack at the rod's base and charges every
     * chargeable ground next to the rod.
     *
     * @param kind the kind of event being intercepted
     * @param post the tile the rod stands on
     * @param target the tile the lightning was aimed at
     * @return a description of the captured strike
     */
    @Override
    public String intercept(EventKind kind, Location post, Location target) {
        post.addItem(new BatteryPack());
        int charged = 0;
        for (Location cell : discharge.cells(post)) {
            Chargeable chargeable = cell.getGroundAs(Chargeable.class);
            if (chargeable != null) {
                chargeable.applyCharge();
                charged++;
            }
        }
        String result = "Lightning meant for " + target + " is drawn to the Lightning rod at "
                + post + ", and a Battery pack forms at its base.";
        if (charged > 0) {
            result += " Sparks leap into " + charged + " nearby tile(s).";
        }
        return result;
    }
}
