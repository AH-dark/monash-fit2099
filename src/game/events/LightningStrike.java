package game.events;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.areas.AreaShape;
import game.areas.MapCells;
import game.areas.SquareArea;
import game.capabilities.Chargeable;
import game.capabilities.FireHazard;
import game.capabilities.Flammable;
import game.grounds.Dirt;
import game.grounds.crops.Crop;
import game.items.Fire;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * A lightning bolt strikes one random tile of the farm.
 *
 * <p>The bolt scorches any crop it hits back to dirt, sets the tile on fire, ignites
 * every flammable ground connected to the tile instantly, and charges the chargeable
 * ground around it.
 */
public class LightningStrike extends FarmEvent {
    private final AreaShape flare = new SquareArea(1);

    /**
     * Creates a lightning strike.
     *
     * @param wards finds the wards that draw lightning away
     * @param random chooses the tile that is struck
     */
    public LightningStrike(WardSurvey wards, Random random) {
        super(EventKind.LIGHTNING, wards, random);
    }

    @Override
    public String forecast() {
        return "Thunder rumbles in the distance. A storm will break over the farm tonight.";
    }

    /**
     * Aims at one random tile anywhere on the map.
     *
     * @param map the map the storm is over
     * @return the struck tile
     */
    @Override
    protected List<Location> chooseTargets(GameMap map) {
        return pickAtRandom(MapCells.of(map), 1);
    }

    /**
     * Strikes the tile: scorches a crop, starts a fire, burns connected flammable
     * ground and charges the chargeable ground around it.
     *
     * @param target the struck tile
     * @return a description of the damage
     */
    @Override
    protected String strike(Location target) {
        StringBuilder report = new StringBuilder("Lightning strikes ").append(target).append('.');
        Crop crop = target.getGroundAs(Crop.class);
        if (crop != null) {
            target.setGround(new Dirt());
            report.append(" The ").append(crop).append(" is scorched to Dirt.");
        }
        for (Location tinder : connectedFlammables(target)) {
            report.append(' ').append(tinder.getGroundAs(Flammable.class).ignite(tinder));
        }
        // Only the connected run of weeds may already have left a fire on the struck
        // tile itself; never stack a second one on top of it.
        if (!FireHazard.isBurning(target)) {
            target.addItem(Fire.wildfire());
        }
        int charged = 0;
        for (Location cell : flare.cells(target)) {
            Chargeable chargeable = cell.getGroundAs(Chargeable.class);
            if (chargeable != null) {
                chargeable.applyCharge();
                charged++;
            }
        }
        if (charged > 0) {
            report.append(" Electricity crackles through ").append(charged).append(" tile(s).");
        }
        return report.toString();
    }

    @Override
    protected String quietOutcome() {
        return "The storm passes without a single strike.";
    }

    /**
     * Finds every flammable tile joined to the origin through neighbouring flammable
     * tiles, so a fire travels along an unbroken run of weeds.
     *
     * @param origin the struck tile
     * @return the connected flammable tiles in the order the fire reaches them
     */
    private List<Location> connectedFlammables(Location origin) {
        List<Location> connected = new ArrayList<>();
        Set<Location> visited = new HashSet<>();
        Deque<Location> frontier = new ArrayDeque<>();
        visited.add(origin);
        frontier.add(origin);
        while (!frontier.isEmpty()) {
            Location current = frontier.removeFirst();
            boolean flammable = current.getGroundAs(Flammable.class) != null;
            if (flammable) {
                connected.add(current);
            }
            if (!flammable && current != origin) {
                continue;
            }
            for (Location nearby : current.getNearbyLocations(1)) {
                if (visited.add(nearby)) {
                    frontier.addLast(nearby);
                }
            }
        }
        return connected;
    }
}
