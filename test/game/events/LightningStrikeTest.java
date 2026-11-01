package game.events;

import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.grounds.Dirt;
import game.grounds.Weed;
import game.grounds.crops.ParsnipCrop;
import game.grounds.wards.LightningRod;
import game.grounds.wards.StonePath;
import game.items.BatteryPack;
import game.items.Fire;
import game.statuses.Charged;
import game.support.ChargeableDirt;
import game.support.FixedRandom;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link LightningStrike}: what an unprotected bolt does to the tile and
 * its surroundings, how fire travels through weeds, and how a lightning rod takes
 * the bolt instead.
 */
class LightningStrikeTest {

    /**
     * Index of a tile in the row-by-row order {@link LightningStrike} picks from.
     */
    private int indexOf(GameMap map, int x, int y) {
        return y * (map.getXRange().max() + 1) + x;
    }

    private boolean hasFire(Location location) {
        for (Item item : location.getItems()) {
            if (item instanceof Fire) {
                return true;
            }
        }
        return false;
    }

    @Test
    void boltScorchesTheCropSetsTheTileAlightAndChargesNearbyGround() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        Location target = map.at(2, 2);
        target.setGround(new ParsnipCrop());
        ChargeableDirt near = new ChargeableDirt();
        ChargeableDirt far = new ChargeableDirt();
        map.at(3, 3).setGround(near);
        map.at(4, 4).setGround(far);
        LightningStrike strike = new LightningStrike(new WardSurvey(), new FixedRandom(indexOf(map, 2, 2)));

        List<String> report = strike.unfold(map);

        assertInstanceOf(Dirt.class, target.getGround(), "The crop is scorched to dirt");
        assertTrue(hasFire(target), "The struck tile catches fire");
        assertTrue(near.hasStatus(Charged.class), "Chargeable ground next to the strike is charged");
        assertFalse(far.hasStatus(Charged.class), "Ground two tiles away is not charged");
        assertTrue(report.get(0).startsWith("Lightning strikes (2, 2)"));
    }

    @Test
    void fireTravelsAlongConnectedWeedsButStopsAtAStonePath() throws Exception {
        GameMap map = TestMaps.dirtMap(6, 1);
        WardSurvey wards = new WardSurvey();
        map.at(1, 0).setGround(new Weed(wards, new Random()));
        map.at(2, 0).setGround(new Weed(wards, new Random()));
        map.at(3, 0).setGround(new StonePath());
        map.at(4, 0).setGround(new Weed(wards, new Random()));
        LightningStrike strike = new LightningStrike(wards, new FixedRandom(0));

        strike.unfold(map);

        assertInstanceOf(Dirt.class, map.at(1, 0).getGround(), "The weed beside the strike burns");
        assertInstanceOf(Dirt.class, map.at(2, 0).getGround(), "The fire follows the run of weeds");
        assertTrue(hasFire(map.at(2, 0)), "Each burning weed leaves a fire behind");
        assertInstanceOf(Weed.class, map.at(4, 0).getGround(), "Stone does not burn, so the far weed survives");
    }

    @Test
    void strikingWeedIgnitesTheWholeRunImmediatelyWithoutDuplicatingTheOriginFire() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 1);
        WardSurvey wards = new WardSurvey();
        for (int x = 0; x < 3; x++) {
            map.at(x, 0).setGround(new Weed(wards, new Random()));
        }

        new LightningStrike(wards, new FixedRandom(1)).unfold(map);

        for (int x = 0; x < 3; x++) {
            assertInstanceOf(Dirt.class, map.at(x, 0).getGround());
            assertEquals(1L, map.at(x, 0).getItems().stream().filter(item -> item instanceof Fire).count());
        }
    }

    @Test
    void lightningRodTakesTheBoltAndLeavesABatteryPack() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        Location target = map.at(2, 2);
        target.setGround(new ParsnipCrop());
        Location rodTile = map.at(0, 2);
        rodTile.setGround(new LightningRod());
        ChargeableDirt besideRod = new ChargeableDirt();
        map.at(0, 1).setGround(besideRod);
        LightningStrike strike = new LightningStrike(new WardSurvey(), new FixedRandom(indexOf(map, 2, 2)));

        List<String> report = strike.unfold(map);

        assertInstanceOf(ParsnipCrop.class, target.getGround(), "The protected crop is untouched");
        assertFalse(hasFire(target), "No fire starts on the protected tile");
        assertInstanceOf(BatteryPack.class, rodTile.getItems().get(0), "A battery pack forms at the rod");
        assertTrue(besideRod.hasStatus(Charged.class), "The rod charges the ground next to it");
        assertTrue(report.get(0).startsWith("Lightning meant for (2, 2)"));
    }
}
