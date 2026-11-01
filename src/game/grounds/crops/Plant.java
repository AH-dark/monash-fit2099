package game.grounds.crops;

import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.behaviours.PlantBehaviour;
import game.behaviours.PlantBehaviourResult;

import java.util.ArrayList;
import java.util.List;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.TreeMap;

/**
 * Base class for plants with independent ages and prioritised behaviours.
 *
 * A plant attempts behaviours from highest to lowest priority,
 * stopping after its first successful behaviour each turn.
 */
public abstract class Plant extends Ground {

    private int age = 0;

    /** Random source shared by this plant's growth, production and descendants. */
    protected final Random random;

    private final NavigableMap<Integer, List<PlantBehaviour>> behaviours =
            new TreeMap<>();

    /**
     * Creates a plant with an initial age of zero.
     *
     * @param displayChar the map character
     * @param name the plant name
     * @param random the random source
     */
    protected Plant(char displayChar, String name, Random random) {
        super(displayChar, name);
        this.random = Objects.requireNonNull(random);
    }

    /**
     * Registers a behaviour at the specified priority.
     * Lower numbers are attempted first.
     *
     * @param priority the behaviour priority
     * @param behaviour the behaviour to register
     */
    protected final void addBehaviour(int priority, PlantBehaviour behaviour) {
        behaviours.computeIfAbsent(priority, key -> new ArrayList<>())
                .add(Objects.requireNonNull(behaviour));
    }

    /**
     * Returns the plant's current age.
     *
     * @return the age in turns
     */
    public final int getAge() {
        return age;
    }

    /**
     * Advances the plant by one turn and attempts its behaviours.
     *
     * Only the first successful behaviour is performed.
     *
     * @param location the plant's current location
     */
    @Override
    public final void tick(Location location) {
        age++;

        for (List<PlantBehaviour> priorityGroup : behaviours.values()) {
            for (PlantBehaviour behaviour : priorityGroup) {
                Optional<PlantBehaviourResult> result =
                        behaviour.attempt(location, age, random);

                if (result.isPresent()) {
                    result.get().immediateMessage().ifPresent(System.out::println);
                    return;
                }
            }
        }
    }
}
