package game.world;

import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.DefaultGroundCreator;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.positions.World;
import game.grounds.Dirt;
import game.grounds.Soil;
import game.grounds.crops.Plant;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests deferred planting, reservations and newborn plant ageing.
 */
class PlantingGameMapTest {

    private static class TestPlant extends Plant {

        TestPlant() {
            super('p', "Test plant", new Random(0));
        }
    }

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
    void onlyPlantableGroundAcceptsReservations() throws Exception {
        PlantingGameMap map = createMap();
        Location destination = map.at(1, 1);

        assertFalse(map.canPlantAt(destination));
        assertFalse(map.schedulePlant(destination, new TestPlant()));

        destination.setGround(new Soil());

        assertTrue(map.canPlantAt(destination));
        assertTrue(map.schedulePlant(destination, new TestPlant()));
    }

    @Test
    void twoPlantsCannotReserveSameLocation() throws Exception {
        PlantingGameMap map = createMap();
        Location destination = map.at(1, 1);
        destination.setGround(new Soil());

        TestPlant first = new TestPlant();
        TestPlant second = new TestPlant();

        assertTrue(map.schedulePlant(destination, first));
        assertFalse(map.schedulePlant(destination, second));

        map.tick();

        assertSame(first, destination.getGround());
    }

    @Test
    void newbornPlantDoesNotAgeDuringPlacementTurn() throws Exception {
        PlantingGameMap map = createMap();
        Location destination = map.at(2, 2);
        destination.setGround(new Soil());

        TestPlant newborn = new TestPlant();

        assertTrue(map.schedulePlant(destination, newborn));
        assertEquals(0, newborn.getAge());

        // Plant is not placed until the map finishes ticking.
        assertInstanceOf(Soil.class, destination.getGround());

        map.tick();

        assertSame(newborn, destination.getGround());
        assertEquals(0, newborn.getAge());

        map.tick();

        assertEquals(1, newborn.getAge());
    }

    @Test
    void scheduledPlantDoesNotOverwriteChangedTerrain() throws Exception {
        PlantingGameMap map = createMap();
        Location destination = map.at(1, 1);
        destination.setGround(new Soil());

        assertTrue(map.schedulePlant(destination, new TestPlant()));

        // Something else changes the destination before placement.
        destination.setGround(new Dirt());

        map.tick();

        assertInstanceOf(Dirt.class, destination.getGround());
    }

    @Test
    void successfulPlacementRunsCallbackExactlyOnce() throws Exception {
        PlantingGameMap map = createMap();
        Location destination = map.at(1, 1);
        destination.setGround(new Soil());

        TestPlant newborn = new TestPlant();
        List<String> notifications = new ArrayList<>();

        assertTrue(map.schedulePlant(destination, newborn,
                () -> notifications.add("Plant placed")));

        // Reservation alone must not report success.
        assertTrue(notifications.isEmpty());

        map.tick();

        assertSame(newborn, destination.getGround());
        assertEquals(List.of("Plant placed"), notifications);
        assertEquals(0, newborn.getAge());

        map.tick();

        // Callback must not execute again.
        assertEquals(1, notifications.size());
    }

    @Test
    void cancelledPlacementDoesNotRunCallback() throws Exception {
        PlantingGameMap map = createMap();
        Location destination = map.at(1, 1);
        destination.setGround(new Soil());

        List<String> notifications = new ArrayList<>();

        assertTrue(map.schedulePlant(destination, new TestPlant(),
                () -> notifications.add("Plant placed")));

        // Terrain becomes unsuitable before placement.
        destination.setGround(new Dirt());

        map.tick();

        assertInstanceOf(Dirt.class, destination.getGround());
        assertTrue(notifications.isEmpty());
    }

}
