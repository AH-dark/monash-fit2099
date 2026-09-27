package game.items;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import game.travel.Destination;
import game.travel.FixedDestination;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Tests for {@link AlienDevice}, covering the fact that it only works while carried
 * and that it may strand its owner instead of taking them where they chose.
 */
class AlienDeviceTest {

    @Test
    void deviceCanBePickedUp() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);

        AlienDevice device = new AlienDevice(
                List.of(new FixedDestination(map.at(2, 2))), new FixedRandom());

        assertNotNull(device.getPickUpAction(farmer),
                "The device is something the farmer can pick up and carry");
    }

    @Test
    void deviceOffersOneJourneyPerDestinationWhileCarried() throws Exception {
        List<GameMap> maps = TestMaps.linkedDirtMaps(3, 3);
        GameMap farm = maps.get(0);
        GameMap mines = maps.get(1);
        TestFarmer farmer = new TestFarmer(20);
        farm.addActor(farmer, farm.at(1, 1));

        List<Destination> chosen = List.of(
                new FixedDestination(farm.at(2, 2), "the farmhouse"),
                new FixedDestination(mines.at(0, 0), "the mine shaft"));
        AlienDevice device = new AlienDevice(chosen, new FixedRandom());
        farmer.getInventory().add(device);

        assertEquals(2, device.allowableActions(farmer, farm).size(),
                "A carried device offers one journey for each destination it knows");
    }

    @Test
    void deviceOffersNothingWhileLyingOnTheGround() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location tile = map.at(0, 1);
        AlienDevice device = new AlienDevice(
                List.of(new FixedDestination(map.at(2, 2))), new FixedRandom());
        tile.addItem(device);

        assertEquals(0, device.allowableActions(tile).size(),
                "The device has to be carried before it will do anything");
    }

    @Test
    void usingTheDeviceReachesTheChosenDestination() throws Exception {
        List<GameMap> maps = TestMaps.linkedDirtMaps(3, 3);
        GameMap farm = maps.get(0);
        GameMap mines = maps.get(1);
        TestFarmer farmer = new TestFarmer(20);
        farm.addActor(farmer, farm.at(1, 1));
        Location intended = mines.at(1, 1);

        // Scripted 0 keeps the device working as intended.
        AlienDevice device = new AlienDevice(
                List.of(new FixedDestination(intended)), new FixedRandom(0));
        farmer.getInventory().add(device);

        device.allowableActions(farmer, farm).get(0).execute(farmer, farm);

        assertSame(intended, mines.locationOf(farmer),
                "A working device carries the farmer to the destination they picked");
    }

    @Test
    void aMalfunctionStrandsTheFarmerOnTheirCurrentMap() throws Exception {
        List<GameMap> maps = TestMaps.linkedDirtMaps(3, 3);
        GameMap farm = maps.get(0);
        GameMap mines = maps.get(1);
        TestFarmer farmer = new TestFarmer(20);
        farm.addActor(farmer, farm.at(1, 1));

        // Scripted 1 makes the device malfunction, then 0 picks the first free tile.
        AlienDevice device = new AlienDevice(
                List.of(new FixedDestination(mines.at(1, 1))), new FixedRandom(1, 0));
        farmer.getInventory().add(device);

        device.allowableActions(farmer, farm).get(0).execute(farmer, farm);

        assertSame(farm.at(0, 0), farm.locationOf(farmer),
                "A malfunction drops the farmer elsewhere on the map they were already on");
    }
}
