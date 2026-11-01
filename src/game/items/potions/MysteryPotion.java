package game.items.potions;

import edu.monash.fit2099.engine.GameEngineException;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.actors.animals.Chicken;
import game.actors.animals.Cow;
import game.capabilities.Tillable;
import game.grounds.crops.*;
import game.items.minerals.Stone;
import game.items.produce.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

/**
 * A potion with an unpredictable result, like a blind box.
 * <p>
 * When splashed on empty tile, 3 random outcomes can happen.
 * i. A random item appears on tile
 * ii. A random plant is planted on a random adjacent tile(Automatically turn Dirt -> Soil)
 * iii. Spawn a random animal on an adjacent free tile (Chicken/Cow)
 *
 *  if the rolled outcome is not possible (no Dirt or no free tile nearby), a random
 * item appears instead, so the potion always does something.
 */
public class MysteryPotion extends Potion {
    private final Random random;

    /**
     * Constructor for a MysteryPotion.
     */
    public MysteryPotion() {
        this(new Random());
    }

    /**
     * Constructor with an injectable random source, so tests can choose the outcome.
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

    // Random plants that can be planted
    private final List<Supplier<Ground>> plants = List.of(
            ParsnipCrop::new, TomatoCrop::new, MelonCrop::new,
            StrawberryCrop::new, CauliflowerCrop::new
    );

    // Random Animals that can appear
    private final List<Supplier<Actor>> animals = List.of(Chicken::new, Cow::new);

    /**
     * Can be thrown at any empty tile that someone could stand on.
     *
     * @param actor the actor throwing the potion
     * @param tile    the candidate target
     * @return true if no actor is on the tile and it can be walked on
     */
    @Override
    protected boolean isValidTarget(Actor actor, Location tile) {
        return !tile.containsAnActor() && tile.getGround().canActorEnter(actor);
    }

    /**
     * Rolls one of the three outcomes. If that outcome is not possible here,
     * a random item appears instead.
     *
     * @param target  the impact tile
     * @param actor the actor who threw the potion
     * @return a description of the effect
     */
    @Override
    protected String affect(Location target, Actor actor) {
        String result = switch (random.nextInt(3)) {
            case 1 -> plantRandomPlant(target);
            case 2 -> spawnRandomAnimal(target);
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
     * Tills a random adjacent Dirt tile into Soil and plants a random plant on it.
     *
     * @param target the impact tile
     * @return a description of what was planted, or null if there is no Dirt nearby
     */
    private String plantRandomPlant(Location target) {
        List<Location> dirtTiles = new ArrayList<>();
        for (Location tile : target.getNearbyLocations(1)) {
            if (!tile.containsAnActor() && tile.getGround().asCapability(Tillable.class).isPresent()) {
                dirtTiles.add(tile);
            }
        }
        if (dirtTiles.isEmpty()) {
            return null;
        }

        Location spot = pick(dirtTiles);
        Tillable dirt = spot.getGround().asCapability(Tillable.class).orElseThrow();
        spot.setGround(dirt.tilledResult());
        Ground plant = pick(plants).get();
        spot.setGround(plant);
        return "Poof! the dirt at " + spot + " is tilled and a " + plant + " sprouts.";
    }

    /**
     * Places a random animal on a random adjacent tile it can stand on.
     *
     * @param target the impact tile
     * @return a description of the animal that appeared, or null if there is no room
     */
    private String spawnRandomAnimal(Location target) {
        Actor animal = pick(animals).get();
        List<Location> freeTiles = new ArrayList<>();
        for (Location tile : target.getNearbyLocations(1)) {
            if (!tile.containsAnActor() && tile.canActorEnter(animal)) {
                freeTiles.add(tile);
            }
        }
        if (freeTiles.isEmpty()) {
            return null;
        }

        Location spot = pick(freeTiles);
        try {
            target.map().addActor(animal, spot);
        } catch (GameEngineException e) {
            return null;
        }
        return "Poof! a " + animal + " appears at " + spot + ".";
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
