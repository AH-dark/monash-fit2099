package game.grounds;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.TillAction;
import game.areas.MapCells;
import game.capabilities.FireHazard;
import game.capabilities.Flammable;
import game.events.EventKind;
import game.events.WardSurvey;
import game.items.Fire;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Weeds that have taken over a patch of bare dirt.
 *
 * <p>Every few turns the weeds creep onto a neighbouring patch of bare dirt,
 * unless a ward that counters weeds covers it. They can be tilled back into dirt
 * with a hoe, and they burn away when fire reaches them.
 */
public class Weed extends Ground implements Flammable {
    /**
     * How many turns pass between attempts to spread.
     */
    public static final int SPREAD_INTERVAL = 5;

    private final WardSurvey wards;
    private final Random random;
    private int age;

    /**
     * Creates a patch of weeds.
     *
     * @param wards finds the wards that keep weeds from spreading
     * @param random chooses which neighbouring patch the weeds spread to
     */
    public Weed(WardSurvey wards, Random random) {
        super('"', "Weed");
        this.wards = Objects.requireNonNull(wards);
        this.random = Objects.requireNonNull(random);
    }

    /**
     * Ages the weeds, and every {@link #SPREAD_INTERVAL} turns spreads them to one
     * random neighbouring patch of unprotected bare ground.
     *
     * @param location the tile these weeds are on
     */
    @Override
    public void tick(Location location) {
        age++;
        if (age % SPREAD_INTERVAL != 0) {
            return;
        }
        List<Location> openGround = new ArrayList<>();
        for (Location nearby : location.getNearbyLocations(1)) {
            if (MapCells.isBare(nearby) && !wards.isGuarded(EventKind.WEEDS, nearby)) {
                openGround.add(nearby);
            }
        }
        if (!openGround.isEmpty()) {
            openGround.get(random.nextInt(openGround.size())).setGround(new Weed(wards, random));
        }
    }

    /**
     * Lets an actor with a hoe till the weeds back into dirt.
     *
     * @param actor the actor next to or on the weeds
     * @param location the tile these weeds are on
     * @param direction the direction of the weeds from the actor
     * @return the till action
     */
    @Override
    public ActionList allowableActions(Actor actor, Location location, String direction) {
        ActionList actions = new ActionList();
        actions.add(new TillAction(location, Dirt::new));
        return actions;
    }

    /**
     * Burns the weeds away, leaving bare dirt behind, with a wildfire on it unless the
     * tile is already burning (e.g. the fire that reached it is already sitting there).
     *
     * @param location the tile these weeds are on
     * @return a description of the fire
     */
    @Override
    public String ignite(Location location) {
        location.setGround(new Dirt());
        if (!FireHazard.isBurning(location)) {
            location.addItem(Fire.wildfire());
        }
        return "The Weed at " + location + " goes up in flames.";
    }
}
