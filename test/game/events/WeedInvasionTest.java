package game.events;

import edu.monash.fit2099.engine.positions.GameMap;
import game.grounds.Weed;
import game.grounds.crops.ParsnipCrop;
import game.grounds.wards.StonePath;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link WeedInvasion}: weeds only take bare dirt, and a stone path keeps
 * them out of the tiles it covers.
 */
class WeedInvasionTest {

    @Test
    void weedsTakeOnlyBareDirtWithNobodyOnIt() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 1);
        map.at(0, 0).setGround(new ParsnipCrop());
        map.addActor(new TestFarmer(10), map.at(1, 0));
        WeedInvasion invasion = new WeedInvasion(new WardSurvey(), new FixedRandom(0));

        List<String> report = invasion.unfold(map);

        assertEquals(1, report.size(), "Only (2, 0) is bare dirt");
        assertInstanceOf(Weed.class, map.at(2, 0).getGround());
        assertInstanceOf(ParsnipCrop.class, map.at(0, 0).getGround(), "Crops are never overrun");
    }

    @Test
    void invasionTakesAtMostThreePatches() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 1);
        WeedInvasion invasion = new WeedInvasion(new WardSurvey(), new FixedRandom(0, 0, 0));

        invasion.unfold(map);

        int weeds = 0;
        for (int x = 0; x < 5; x++) {
            if (map.at(x, 0).getGround() instanceof Weed) {
                weeds++;
            }
        }
        assertEquals(WeedInvasion.MAX_SPROUTS, weeds);
    }

    @Test
    void stonePathKeepsWeedsOffTheTilesItCovers() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 1);
        map.at(0, 0).setGround(new StonePath());
        // Two bare tiles remain; pick (1, 0) first, then (2, 0).
        WeedInvasion invasion = new WeedInvasion(new WardSurvey(), new FixedRandom(0, 0));

        List<String> report = invasion.unfold(map);

        assertEquals(2, report.size());
        assertTrue(report.get(0).startsWith("Weeds cannot take root at (1, 0)"));
        assertFalse(map.at(1, 0).getGround() instanceof Weed);
        assertFalse(map.at(2, 0).getGround() instanceof Weed, "A cross of radius 2 still reaches (2, 0)");
    }

    @Test
    void farmWithoutBareDirtHasAQuietNight() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 1);
        map.at(0, 0).setGround(new ParsnipCrop());

        assertEquals(List.of("The weeds find no bare ground to take."),
                new WeedInvasion(new WardSurvey(), new FixedRandom()).unfold(map));
    }
}
