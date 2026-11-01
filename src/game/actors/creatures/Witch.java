package game.actors.creatures;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.behaviours.CurseBehaviour;
import game.items.potions.MysteryPotion;
import game.items.potions.Potion;
import game.items.potions.RevivingPotion;
import game.items.potions.SmokePotion;
import game.weapons.Curse;

import java.util.List;
import java.util.Random;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * A hostile Witch who lives in the mines.
 * <p>
 * She curses the Farmer whenever he comes within two tiles, inflicting damage and
 * Rotting, and otherwise wanders. She carries a few random potions, and drops them
 * all where she falls when she is knocked out, so the Farmer can pick them up.
 */
public class Witch extends HostileCreature {
    /** The fewest potions a Witch can be carrying. */
    public static final int MIN_POTIONS = 2;
    /** The most potions a Witch can be carrying. */
    public static final int MAX_POTIONS = 4;

    private static final List<Supplier<Potion>> POTION_TYPES = List.of(
            SmokePotion::new, RevivingPotion::new, MysteryPotion::new);

    /**
     * Creates a Witch carrying a random number of random potions.
     */
    public Witch() {
        this(new Random());
    }

    /**
     * Creates a Witch with an injectable random source, so tests can choose exactly
     * which potions she carries.
     *
     * @param random the source deciding how many potions, and which, she carries
     */
    public Witch(Random random) {
        super("Witch", 'W', 40);
        setIntrinsicWeapon(new Curse());
        addBehaviour(0, new CurseBehaviour());
        int count = MIN_POTIONS + random.nextInt(MAX_POTIONS - MIN_POTIONS + 1);
        for (int i = 0; i < count; i++) {
            getInventory().add(POTION_TYPES.get(random.nextInt(POTION_TYPES.size())).get());
        }
    }

    /**
     * Drops the Witch's potions, then lets her be removed as usual when she is
     * knocked out by another actor.
     *
     * @param otherActor the actor who knocked her out
     * @param map the map she was on
     * @return a description of what happened
     */
    @Override
    public String unconscious(Actor otherActor, GameMap map) {
        String dropped = dropPotions(map);
        return super.unconscious(otherActor, map) + dropped;
    }

    /**
     * Drops the Witch's potions, then lets her be removed as usual when she is
     * knocked out by something other than an actor (e.g. fire or a hazard),
     * which has no attacker to report.
     *
     * @param map the map she was on
     * @return a description of what happened
     */
    @Override
    public String unconscious(GameMap map) {
        String dropped = dropPotions(map);
        return super.unconscious(map) + dropped;
    }

    /**
     * Moves everything the Witch is carrying onto the tile where she stands.
     *
     * @param map the map she is on
     * @return a description of what was dropped, or an empty string if nothing was
     */
    private String dropPotions(GameMap map) {
        List<Item> carried = List.copyOf(getInventory().getItems());
        if (carried.isEmpty() || !map.contains(this)) {
            return "";
        }
        Location here = map.locationOf(this);
        for (Item item : carried) {
            getInventory().remove(item);
            here.addItem(item);
        }
        String carriedString = carried.stream()
                .map(Item::toString)
                .collect(Collectors.joining(", "));
        return ". The Witch drops " + carriedString + ".";
    }
}
