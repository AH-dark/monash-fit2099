package game.events;

import edu.monash.fit2099.engine.GameEngineException;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actors.Crow;
import game.areas.MapCells;
import game.grounds.crops.Crop;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A flock of crows descends on the farm. A crow lands beside each targeted crop
 * and then hunts for unprotected crops to eat.
 */
public class CrowRaid extends FarmEvent {
    /**
     * The most crops a single raid aims at.
     */
    public static final int MAX_TARGETS = 2;

    /**
     * Creates a crow raid.
     *
     * @param wards finds the wards that keep crows away
     * @param random chooses the targeted crops and where the crows land
     */
    public CrowRaid(WardSurvey wards, Random random) {
        super(EventKind.CROWS, wards, random);
    }

    @Override
    public String forecast() {
        return "Crows are circling over the farm. They will come for the crops tonight.";
    }

    /**
     * Aims at up to {@link #MAX_TARGETS} random crops.
     *
     * @param map the map the raid happens on
     * @return the targeted crop tiles
     */
    @Override
    protected List<Location> chooseTargets(GameMap map) {
        List<Location> crops = new ArrayList<>();
        for (Location cell : MapCells.of(map)) {
            if (cell.getGroundAs(Crop.class) != null) {
                crops.add(cell);
            }
        }
        return pickAtRandom(crops, MAX_TARGETS);
    }

    /**
     * Lands a crow on a random free tile next to the crop.
     *
     * @param target the targeted crop tile
     * @return a description of where the crow landed
     */
    @Override
    protected String strike(Location target) {
        Crow crow = new Crow(wards(), random);
        List<Location> perches = new ArrayList<>();
        for (Location nearby : target.getNearbyLocations(1)) {
            if (nearby.canActorEnter(crow)) {
                perches.add(nearby);
            }
        }
        List<Location> picked = pickAtRandom(perches, 1);
        if (picked.isEmpty()) {
            return "A crow circles the " + target.getGround() + " at " + target
                    + " but finds nowhere to land.";
        }
        Location perch = picked.get(0);
        try {
            target.map().addActor(crow, perch);
        } catch (GameEngineException exception) {
            throw new IllegalStateException("A free perch rejected the crow.", exception);
        }
        return "A Crow lands at " + perch + ", eyeing the " + target.getGround() + " at " + target + ".";
    }

    @Override
    protected String quietOutcome() {
        return "Crows circle the farm, but there are no crops to raid.";
    }
}
