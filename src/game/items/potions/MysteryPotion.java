package game.items.potions;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.PlantableGround;
import game.capabilities.Teleportable;
import game.capabilities.Tillable;
import game.grounds.Puddle;
import game.grounds.Rock;
import game.grounds.Soil;
import game.grounds.crops.CauliflowerSprout;
import game.grounds.crops.MelonSprout;
import game.grounds.crops.StrawberrySeedling;
import game.items.minerals.Stone;
import game.items.produce.*;

import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

/**
 * A potion with an unpredictable result, like a blind box.
 * <p>
 * On impact, one random outcome is rolled for the target tile itself:
 * i. Item: a random item appears on the tile.
 * ii. Plant: a random seedling or sprout is planted. Plants only grow on Soil,
 * so bare Dirt is tilled into Soil first.
 * iii. Ground: the tile is turned into a different kind of ground.
 * <p>
 * If the rolled outcome is not possible on that tile, it falls back to dropping
 * a random item, so the potion always has an effect and never breaks the map.
 */
public class MysteryPotion extends Potion {
    private final Random random;

    /**
     * Creates a MysteryPotion.
     */
    public MysteryPotion() {
        this(new Random());
    }

    /**
     * Creates a MysteryPotion with an injectable random source, so tests can choose the outcome.
     *
     * @param random the source deciding the outcome and what appears
     */
    public MysteryPotion(Random random) {
        super("Mystery Potion", '?');
        this.random = random;
    }

    // Random items that can appear on the tile.
    private final List<Supplier<Item>> items = List.of(
            RawMelon::new, RawTomato::new, RawParsnip::new,
            () -> new RawStrawberry(false), Stone::new, Egg::new);

    // Random seedlings or sprouts that can be planted.
    private final List<Supplier<Ground>> plants = List.of(
            StrawberrySeedling::new, MelonSprout::new, CauliflowerSprout::new);

    // Random grounds the target tile can be turned into.
    private final List<Supplier<Ground>> grounds = List.of(Puddle::new, Soil::new, Rock::new);

    /**
     * Can be thrown at any empty tile that someone could stand on, as long as it is
     * not a fixed travel structure (e.g. a ladder or teleportation circle), which
     * must never be overwritten.
     *
     * @param actor the actor throwing the potion
     * @param tile    the candidate target
     * @return true if no actor is on the tile, it can be walked on, and it is not
     *     a travel structure
     */
    @Override
    protected boolean isValidTarget(Actor actor, Location tile) {
        return !tile.containsAnActor()
                && tile.getGround().canActorEnter(actor)
                && tile.getGround().asCapability(Teleportable.class).isEmpty();
    }

    /**
     * Rolls one of the three outcomes for the target tile. If that outcome is not
     * possible there, a random item appears instead.
     *
     * @param target  the impact tile
     * @param actor the actor who threw the potion
     * @return a description of the effect
     */
    @Override
    protected String affect(Location target, Actor actor) {
        String result = switch (random.nextInt(3)) {
            case 1 -> plantRandomPlant(target);
            case 2 -> turnRandomGround(target);
            default -> null;
        };
        if (result == null) {
            result = dropRandomItem(target);
        }
        return this + " shatters at " + target + ": " + result;
    }

    /**
     * Drops a random item on the target tile.
     *
     * @param target the tile to drop the item on
     * @return a description of the item that appeared
     */
    private String dropRandomItem(Location target) {
        Item item = pick(items).get();
        target.addItem(item);
        return "Poof! a " + item + " appears.";
    }

    /**
     * Plants a random seedling or sprout on the target tile, tilling bare Dirt into
     * Soil first if needed.
     *
     * @param target the impact tile
     * @return a description of what was planted, or null if the tile supports
     *     neither tilling nor planting
     */
    private String plantRandomPlant(Location target) {
        Ground ground = target.getGround();
        var tillable = ground.asCapability(Tillable.class);
        boolean plantable = ground.asCapability(PlantableGround.class).isPresent();
        if (tillable.isEmpty() && !plantable) {
            return null;
        }
        if (tillable.isPresent()) {
            target.setGround(tillable.get().tilledResult());
        }
        Ground plant = pick(plants).get();
        target.setGround(plant);
        return "Poof! a " + plant + " sprouts at " + target + ".";
    }

    /**
     * Turns the target tile into a different kind of ground.
     *
     * @param target the impact tile
     * @return a description of the new ground
     */
    private String turnRandomGround(Location target) {
        Ground ground = pick(grounds).get();
        target.setGround(ground);
        return "Poof! the ground at " + target + " turns into a " + ground + ".";
    }

    /**
     * Picks one random element from a list.
     *
     * @param options the list to pick from
     * @param <T>     the type of element
     * @return a randomly chosen element
     */
    private <T> T pick(List<T> options) {
        return options.get(random.nextInt(options.size()));
    }
}
