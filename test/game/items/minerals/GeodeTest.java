package game.items.minerals;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.BreakAction;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import game.items.Fire;
import game.items.tools.Pickaxe;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Geode}, covering both ways it can break open and both places it
 * can be broken from.
 */
class GeodeTest {

    /**
     * Counts how many fires are lying on a location.
     *
     * @param location the location to inspect
     * @return the number of fires present
     */
    private long fireCount(Location location) {
        return location.getItems().stream().filter(item -> item instanceof Fire).count();
    }

    @Test
    void geodeSplittingOpenFromInventoryPutsDiamondInInventory() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.getInventory().add(new Pickaxe());
        map.addActor(farmer, map.at(1, 1));
        // Scripted 0 makes the geode split open cleanly.
        Geode geode = new Geode(new FixedRandom(0));
        farmer.getInventory().add(geode);

        new BreakAction(geode).execute(farmer, map);

        assertTrue(farmer.getInventory().getItems().stream()
                        .anyMatch(item -> "Diamond".equals(item.toString())),
                "A geode that splits open hands the breaker a diamond");
        assertFalse(farmer.getInventory().getItems().contains(geode),
                "The geode is gone once it has been broken");
    }

    @Test
    void geodeSplittingOpenOnTheGroundLeavesDiamondThere() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.getInventory().add(new Pickaxe());
        map.addActor(farmer, map.at(1, 1));
        Location geodeTile = map.at(0, 1);
        Geode geode = new Geode(new FixedRandom(0));
        geodeTile.addItem(geode);

        new BreakAction(geode, geodeTile).execute(farmer, map);

        assertTrue(geodeTile.getItems().stream()
                        .anyMatch(item -> "Diamond".equals(item.toString())),
                "A geode broken on the ground leaves its diamond where it lay");
        assertFalse(geodeTile.getItems().contains(geode),
                "The geode is removed from the ground once broken");
    }

    @Test
    void explodingGeodeDamagesAdjacentActorsAndTheBreaker() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        TestFarmer bystander = new TestFarmer(20);
        farmer.getInventory().add(new Pickaxe());
        map.addActor(farmer, map.at(1, 1));
        map.addActor(bystander, map.at(0, 0));
        int farmerBefore = farmer.getStatistic(ActorStatistics.HEALTH);
        int bystanderBefore = bystander.getStatistic(ActorStatistics.HEALTH);
        // Scripted 1 makes the geode explode instead of splitting open.
        Geode geode = new Geode(new FixedRandom(1));
        farmer.getInventory().add(geode);

        new BreakAction(geode).execute(farmer, map);

        assertEquals(farmerBefore - Geode.EXPLOSION_DAMAGE,
                farmer.getStatistic(ActorStatistics.HEALTH),
                "The breaker is caught in the blast");
        assertEquals(bystanderBefore - Geode.EXPLOSION_DAMAGE,
                bystander.getStatistic(ActorStatistics.HEALTH),
                "An adjacent actor is caught in the blast");
    }

    @Test
    void explodingGeodeSetsSurroundingTilesAlightButSparesTheCentre() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.getInventory().add(new Pickaxe());
        Location centre = map.at(1, 1);
        map.addActor(farmer, centre);
        Geode geode = new Geode(new FixedRandom(1));
        farmer.getInventory().add(geode);

        new BreakAction(geode).execute(farmer, map);

        assertEquals(0, fireCount(centre),
                "The tile the blast is centred on is spared, as with a teleportation circle");
        assertEquals(1, fireCount(map.at(0, 1)),
                "Each surrounding tile is set alight exactly once");
        assertEquals(1, fireCount(map.at(2, 2)),
                "Diagonally adjacent tiles are set alight too");
    }

    @Test
    void geodeOnTheGroundOffersBreakAction() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location geodeTile = map.at(0, 1);
        Geode geode = new Geode(new FixedRandom());
        geodeTile.addItem(geode);

        assertEquals(1, geode.allowableActions(geodeTile).size(),
                "A geode lying on the ground offers exactly one break action");
    }

    @Test
    void carriedGeodeOffersBreakAction() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        Geode geode = new Geode(new FixedRandom());
        farmer.getInventory().add(geode);

        assertEquals(1, geode.allowableActions(farmer, map).size(),
                "A carried geode offers exactly one break action");
    }

    @Test
    void geodeCanBePickedUp() throws Exception {
        TestFarmer farmer = new TestFarmer(20);

        assertTrue(new Geode(new FixedRandom()).getPickUpAction(farmer) != null,
                "A geode can be picked up and carried");
    }
}
