package game.grounds;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.events.WardSurvey;
import game.grounds.crops.ParsnipCrop;
import game.grounds.wards.StonePath;
import game.items.Fire;
import game.items.tools.Hoe;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link Weed}: spreading on its own schedule, staying out of protected
 * ground, being tilled away and burning.
 */
class WeedTest {

    private void tick(Weed weed, Location location, int turns) {
        for (int i = 0; i < turns; i++) {
            weed.tick(location);
        }
    }

    @Test
    void weedSpreadsToABareNeighbourOnlyEverySpreadInterval() throws Exception {
        GameMap map = TestMaps.dirtMap(2, 1);
        Weed weed = new Weed(new WardSurvey(), new FixedRandom(0));
        map.at(0, 0).setGround(weed);

        tick(weed, map.at(0, 0), Weed.SPREAD_INTERVAL - 1);
        assertInstanceOf(Dirt.class, map.at(1, 0).getGround(), "Nothing spreads before the interval");

        weed.tick(map.at(0, 0));
        assertInstanceOf(Weed.class, map.at(1, 0).getGround(), "The weed spreads on the interval");
    }

    @Test
    void weedDoesNotSpreadOntoCropsOrProtectedGround() throws Exception {
        GameMap map = TestMaps.dirtMap(4, 1);
        Weed weed = new Weed(new WardSurvey(), new FixedRandom());
        map.at(1, 0).setGround(weed);
        map.at(0, 0).setGround(new ParsnipCrop());
        map.at(3, 0).setGround(new StonePath());

        tick(weed, map.at(1, 0), Weed.SPREAD_INTERVAL);

        assertInstanceOf(ParsnipCrop.class, map.at(0, 0).getGround());
        assertInstanceOf(Dirt.class, map.at(2, 0).getGround(), "The stone path keeps (2, 0) clear");
    }

    @Test
    void farmerWithAHoeTillsTheWeedBackIntoDirt() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 1);
        Location tile = map.at(0, 0);
        Weed weed = new Weed(new WardSurvey(), new FixedRandom());
        tile.setGround(weed);
        TestFarmer farmer = new TestFarmer(10);
        farmer.getInventory().add(new Hoe());
        map.addActor(farmer, tile);

        Action till = weed.allowableActions(farmer, tile, "").get(0);
        till.execute(farmer, map);

        assertInstanceOf(Dirt.class, tile.getGround());
    }

    @Test
    void ignitedWeedBurnsToDirtAndLeavesAFire() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 1);
        Location tile = map.at(0, 0);
        Weed weed = new Weed(new WardSurvey(), new FixedRandom());
        tile.setGround(weed);

        weed.ignite(tile);

        assertInstanceOf(Dirt.class, tile.getGround());
        assertInstanceOf(Fire.class, tile.getItems().get(0));
    }

    @Test
    void spentFireAndOrdinaryItemsDoNotPreventFreshIgnition() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 1);
        Location tile = map.at(0, 0);
        Weed weed = new Weed(new WardSurvey(), new FixedRandom());
        tile.setGround(weed);
        tile.addItem(new Hoe());
        tile.addItem(new Fire(0, 5, 3));

        weed.ignite(tile);

        assertInstanceOf(Dirt.class, tile.getGround());
        assertEquals(1L, tile.getItemsAs(game.capabilities.FireHazard.class).stream()
                .filter(game.capabilities.FireHazard::isActive).count());
    }
}
