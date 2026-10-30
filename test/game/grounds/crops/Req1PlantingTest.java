package game.grounds.crops;

import edu.monash.fit2099.engine.positions.GameMap;
import game.capabilities.TradeResult;
import game.grounds.Dirt;
import game.grounds.Soil;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the Assignment 3 Soil-only planting restriction.
 */
class Req1PlantingTest {

    @Test
    void merchantCanPlantOnAdjacentSoil() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        map.at(0, 0).setGround(new Soil());

        TomatoCrop crop = new TomatoCrop(new FixedRandom(0, 1));
        TradeResult result = crop.buy(new TestFarmer(20), map.at(1, 1));

        assertInstanceOf(TomatoCrop.class, map.at(0, 0).getGround());
        assertEquals(500, result.coins());
    }

    @Test
    void merchantCannotPlantOnBareDirt() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        TomatoCrop crop = new TomatoCrop(new FixedRandom());
        TradeResult result = crop.buy(new TestFarmer(20), map.at(1, 1));

        assertEquals(0, result.coins());
        assertInstanceOf(Dirt.class, map.at(0, 0).getGround());
        assertInstanceOf(Dirt.class, map.at(2, 2).getGround());
    }

    @Test
    void merchantSkipsExistingCropsAndUsesAvailableSoil() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        StrawberryCrop existing = new StrawberryCrop();
        map.at(0, 0).setGround(existing);
        map.at(2, 2).setGround(new Soil());

        TomatoCrop crop = new TomatoCrop(new FixedRandom(0, 1));
        TradeResult result = crop.buy(new TestFarmer(20), map.at(1, 1));

        assertSame(existing, map.at(0, 0).getGround());
        assertInstanceOf(TomatoCrop.class, map.at(2, 2).getGround());
        assertEquals(500, result.coins());
    }
}
