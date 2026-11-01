package game.behaviours;

import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.DefaultGroundCreator;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.positions.World;
import game.grounds.Dirt;
import game.grounds.Soil;
import game.grounds.crops.Plant;
import game.world.PlantingGameMap;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests plant self-replication, scheduling and placement.
 */
class SpreadBehaviourTest {

    @Test
    void ordinaryMapCannotSpreadPlantsWithoutAPlacementScheduler() throws Exception {
        var map = game.support.TestMaps.dirtMap(2, 1);
        TestPlant parent = new TestPlant(new Random(0));
        map.at(0, 0).setGround(parent);
        map.at(1, 0).setGround(new Soil());
        SpreadBehaviour spread = new SpreadBehaviour(1, 100,
                () -> new TestPlant(new Random(0)));

        assertTrue(spread.attempt(map.at(0, 0), 1, rolls()).isEmpty());

        assertSame(parent, map.at(0, 0).getGround());
        assertInstanceOf(Soil.class, map.at(1, 0).getGround());
    }

    @Test
    void destinationReservedDuringOffspringCreationDoesNotReplaceTheReservation() throws Exception {
        PlantingGameMap map = createMap();
        Location destination = map.at(2, 2);
        destination.setGround(new Soil());
        TestPlant parent = new TestPlant(new Random(0));
        map.at(1, 1).setGround(parent);
        TestPlant competingPlant = new TestPlant(new Random(0));
        SpreadBehaviour spread = new SpreadBehaviour(1, 100, () -> {
            assertTrue(map.schedulePlant(destination, competingPlant, () -> {}));
            return new TestPlant(new Random(0));
        });

        assertTrue(spread.attempt(map.at(1, 1), 1, rolls(0, 0)).isEmpty());
        assertInstanceOf(Soil.class, destination.getGround());

        map.tick();

        assertSame(competingPlant, destination.getGround());
        assertEquals(0, competingPlant.getAge());
        assertSame(parent, map.at(1, 1).getGround());
    }

    private static class TestPlant extends Plant {

        TestPlant(Random random) {
            super('p', "Test plant", random);
        }

        void register(PlantBehaviour behaviour) {
            addBehaviour(1, behaviour);
        }
    }

    /**
     * Returns predictable random values in the given order.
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

    /**
     * Creates a scheduler-enabled map.
     */
    private PlantingGameMap createMap() throws Exception {
        DefaultGroundCreator creator = new DefaultGroundCreator();
        creator.registerGround('.', Dirt::new);
        creator.registerGround(',', Soil::new);

        PlantingGameMap map = new PlantingGameMap(
                "Test Farm", creator, List.of("...", "...", "..."));

        World world = new World(new Display()) {};
        world.addGameMap(map);

        return map;
    }

    @Test
    void spreadingCreatesNewPlantAtAgeZero() throws Exception {
        PlantingGameMap map = createMap();
        Location parentLocation = map.at(1, 1);
        Location destination = map.at(2, 2);

        destination.setGround(new Soil());

        TestPlant parent = new TestPlant(rolls(0, 0));
        parent.register(new SpreadBehaviour(
                1, 100, () -> new TestPlant(new Random(0))));

        parentLocation.setGround(parent);

        map.tick();

        Plant offspring = assertInstanceOf(
                Plant.class, destination.getGround());

        assertNotSame(parent, offspring);
        assertEquals(0, offspring.getAge());
        assertEquals(1, parent.getAge());

        map.tick();

        assertEquals(1, offspring.getAge());
    }

    @Test
    void spreadingFailsWhenOnlyDirtIsAvailable() throws Exception {
        PlantingGameMap map = createMap();
        Location location = map.at(1, 1);

        TestPlant parent = new TestPlant(new Random(0));
        location.setGround(parent);

        SpreadBehaviour spread = new SpreadBehaviour(
                5, 100, () -> new TestPlant(new Random(0)));

        Optional<PlantBehaviourResult> result =
                spread.attempt(location, 5, rolls(0, 0));

        assertTrue(result.isEmpty());
        assertInstanceOf(Dirt.class, map.at(2, 2).getGround());
    }

    @Test
    void spreadingOnlyOccursAtScheduledAges() throws Exception {
        PlantingGameMap map = createMap();
        Location location = map.at(1, 1);

        location.setGround(new TestPlant(new Random(0)));
        map.at(2, 2).setGround(new Soil());

        SpreadBehaviour spread = new SpreadBehaviour(
                5, 100, () -> new TestPlant(new Random(0)));

        for (int age : new int[]{0, 1, 4, 6, 9}) {
            assertTrue(spread.attempt(
                    location, age, rolls(0, 0)).isEmpty());
        }

        assertTrue(map.canPlantAt(map.at(2, 2)));
        assertTrue(spread.attempt(
                location, 5, rolls(0, 0)).isPresent());
    }

    @Test
    void spreadingRespectsProbabilityBoundary() throws Exception {
        PlantingGameMap map = createMap();
        Location location = map.at(1, 1);

        location.setGround(new TestPlant(new Random(0)));
        map.at(2, 2).setGround(new Soil());

        SpreadBehaviour spread = new SpreadBehaviour(
                5, 50, () -> new TestPlant(new Random(0)));

        // A roll of 50 fails a 50% chance.
        assertTrue(spread.attempt(
                location, 5, rolls(50)).isEmpty());

        // A roll of 49 succeeds.
        assertTrue(spread.attempt(
                location, 10, rolls(49, 0)).isPresent());
    }

    @Test
    void twoPlantsCannotReserveSameSoil() throws Exception {
        PlantingGameMap map = createMap();

        Location firstLocation = map.at(0, 1);
        Location secondLocation = map.at(1, 0);
        Location destination = map.at(0, 0);

        firstLocation.setGround(new TestPlant(new Random(0)));
        secondLocation.setGround(new TestPlant(new Random(0)));
        destination.setGround(new Soil());

        SpreadBehaviour spread = new SpreadBehaviour(
                1, 100, () -> new TestPlant(new Random(0)));

        assertTrue(spread.attempt(
                firstLocation, 1, rolls(0, 0)).isPresent());

        assertTrue(spread.attempt(
                secondLocation, 1, rolls(0, 0)).isEmpty());

        map.tick();

        assertInstanceOf(TestPlant.class, destination.getGround());
    }

    @Test
    void rejectsInvalidSpreadingConfiguration() {
        assertThrows(IllegalArgumentException.class,
                () -> new SpreadBehaviour(
                        0, 100, () -> new TestPlant(new Random())));

        assertThrows(IllegalArgumentException.class,
                () -> new SpreadBehaviour(
                        5, -1, () -> new TestPlant(new Random())));

        assertThrows(IllegalArgumentException.class,
                () -> new SpreadBehaviour(
                        5, 101, () -> new TestPlant(new Random())));
    }

    @Test
    void successfulSpreadReportsOnlyAfterPlacement() throws Exception {
        PlantingGameMap map = createMap();
        Location parentLocation = map.at(1, 1);
        Location destination = map.at(2, 2);

        destination.setGround(new Soil());

        TestPlant parent = new TestPlant(rolls(0, 0));
        parent.register(new SpreadBehaviour(
                1, 100, () -> new TestPlant(new Random(0))));

        parentLocation.setGround(parent);

        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try (PrintStream capturedOut = new PrintStream(output)) {
            System.setOut(capturedOut);

            // The spreading action is scheduled, but not yet completed.
            parentLocation.tick();

            assertInstanceOf(Soil.class, destination.getGround());
            assertTrue(output.toString().isBlank());

            // The scheduler now completes the placement.
            map.tick();

            assertInstanceOf(TestPlant.class, destination.getGround());
            assertTrue(output.toString().contains("takes root"));
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    void cancelledSpreadDoesNotReportFalseSuccess() throws Exception {
        PlantingGameMap map = createMap();
        Location parentLocation = map.at(1, 1);
        Location destination = map.at(2, 2);

        destination.setGround(new Soil());

        TestPlant parent = new TestPlant(rolls(0, 0));
        parent.register(new SpreadBehaviour(
                1, 100, () -> new TestPlant(new Random(0))));

        parentLocation.setGround(parent);

        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try (PrintStream capturedOut = new PrintStream(output)) {
            System.setOut(capturedOut);

            // The parent successfully reserves the Soil.
            parentLocation.tick();

            // Another event makes the destination unsuitable.
            destination.setGround(new Dirt());

            // The scheduler must cancel the placement.
            map.tick();

            assertInstanceOf(Dirt.class, destination.getGround());

            // No spreading message should have been printed.
            assertTrue(output.toString().isBlank());
        } finally {
            System.setOut(originalOut);
        }
    }

}
