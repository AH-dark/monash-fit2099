package game.events;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.areas.MapCells;
import game.grounds.Weed;

import java.util.List;
import java.util.Random;

/**
 * Weeds sprout overnight on random patches of bare dirt. Once rooted they keep
 * spreading on their own.
 */
public class WeedInvasion extends FarmEvent {
    /**
     * The most patches a single invasion takes over.
     */
    public static final int MAX_SPROUTS = 3;

    /**
     * Creates a weed invasion.
     *
     * @param wards finds the wards that keep weeds out
     * @param random chooses the patches the weeds take over
     */
    public WeedInvasion(WardSurvey wards, Random random) {
        super(EventKind.WEEDS, wards, random);
    }

    @Override
    public String forecast() {
        return "The air is warm and damp. Weeds will creep across the farm tonight.";
    }

    /**
     * Aims at up to {@link #MAX_SPROUTS} random patches of bare dirt with nobody on them.
     *
     * @param map the map the weeds grow on
     * @return the targeted patches
     */
    @Override
    protected List<Location> chooseTargets(GameMap map) {
        return pickAtRandom(MapCells.bareGround(map), MAX_SPROUTS);
    }

    /**
     * Covers the patch in weeds.
     *
     * @param target the targeted patch
     * @return a description of the new weeds
     */
    @Override
    protected String strike(Location target) {
        Ground overrun = target.getGround();
        target.setGround(new Weed(wards(), random));
        return "Weeds sprout from the " + overrun + " at " + target + ".";
    }

    @Override
    protected String quietOutcome() {
        return "The weeds find no bare ground to take.";
    }
}
