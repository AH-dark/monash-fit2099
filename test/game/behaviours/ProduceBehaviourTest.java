package game.behaviours;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.FoodAbility;
import game.items.produce.RawStrawberry;
import game.items.produce.RawTomato;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests automatic produce generation, timing,
 * random placement and item creation.
 */
class ProduceBehaviourTest {

    /**
     * Supplies predictable random outcomes.
     */
    private static Random rolls(int... values) {
        return new Random() {
            private int index;

            @Override
            public int nextInt(int bound) {
                return values[index++];
            }
        };
    }

    @Test
    void producesItemsAtScheduledAges() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location origin = map.at(1, 1);
        Location destination = origin.getNearbyLocations(1).get(0);

        ProduceBehaviour production =
                new ProduceBehaviour(7, random -> new RawTomato());

        assertTrue(production.attempt(origin, 7, rolls(0)).isPresent());
        assertEquals(1, destination.getItems().size());

        assertTrue(production.attempt(origin, 14, rolls(0)).isPresent());
        assertEquals(2, destination.getItems().size());

        assertInstanceOf(RawTomato.class,
                destination.getItems().get(0));

        assertInstanceOf(RawTomato.class,
                destination.getItems().get(1));
    }

    @Test
    void doesNotProduceOutsideScheduledAges() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location origin = map.at(1, 1);

        AtomicInteger creations = new AtomicInteger();

        ProduceBehaviour production =
                new ProduceBehaviour(5, random -> {
                    creations.incrementAndGet();
                    return new RawTomato();
                });

        for (int age : new int[]{0, 1, 4, 6, 9}) {
            assertTrue(production.attempt(
                    origin, age, new Random(0)).isEmpty());
        }

        assertEquals(0, creations.get());
    }

    @Test
    void placesProduceOnSelectedAdjacentLocation() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location origin = map.at(1, 1);

        List<Location> neighbours =
                origin.getNearbyLocations(1);

        Location destination = neighbours.get(2);

        AtomicReference<RawTomato> created =
                new AtomicReference<>();

        ProduceBehaviour production =
                new ProduceBehaviour(7, random -> {
                    RawTomato tomato = new RawTomato();
                    created.set(tomato);
                    return tomato;
                });

        PlantBehaviourResult result =
                production.attempt(origin, 7, rolls(2))
                        .orElseThrow();

        assertSame(created.get(),
                destination.getItems().get(0));

        String message =
                result.immediateMessage().orElseThrow();

        assertTrue(message.contains("produces"));
        assertTrue(message.contains(destination.toString()));
    }

    @Test
    void strawberryFactoryRespectsRottenChance() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location origin = map.at(1, 1);

        AtomicReference<RawStrawberry> created =
                new AtomicReference<>();

        ProduceBehaviour production =
                new ProduceBehaviour(5, random -> {
                    RawStrawberry strawberry =
                            new RawStrawberry(
                                    random.nextInt(100) < 50);
                    created.set(strawberry);
                    return strawberry;
                });

        // First roll chooses a neighbour.
        // Second roll determines whether the strawberry is rotten.
        production.attempt(origin, 5, rolls(0, 49));

        assertTrue(created.get().hasAbility(
                FoodAbility.IS_ROTTEN));

        production.attempt(origin, 10, rolls(0, 50));

        assertFalse(created.get().hasAbility(
                FoodAbility.IS_ROTTEN));
    }

    @Test
    void cannotProduceWithoutAdjacentLocations() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 1);
        Location origin = map.at(0, 0);

        AtomicInteger creations = new AtomicInteger();

        ProduceBehaviour production =
                new ProduceBehaviour(5, random -> {
                    creations.incrementAndGet();
                    return new RawTomato();
                });

        assertTrue(production.attempt(
                origin, 5, new Random(0)).isEmpty());

        assertEquals(0, creations.get());
    }

    @Test
    void rejectsInvalidConfiguration() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProduceBehaviour(
                        0, random -> new RawTomato()));

        assertThrows(IllegalArgumentException.class,
                () -> new ProduceBehaviour(
                        -5, random -> new RawTomato()));

        assertThrows(NullPointerException.class,
                () -> new ProduceBehaviour(5, null));
    }
}
