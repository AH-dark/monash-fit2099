package game.events;

import edu.monash.fit2099.engine.positions.GameMap;
import game.actors.Crow;
import game.grounds.crops.ParsnipCrop;
import game.grounds.wards.Scarecrow;
import game.support.FixedRandom;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link CrowRaid}: crows land beside unprotected crops, scarecrows turn
 * them away, and a farm without crops has a quiet night.
 */
class CrowRaidTest {

    @Test
    void crowLandsOnAFreeTileBesideTheTargetedCrop() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        map.at(1, 1).setGround(new ParsnipCrop());
        // Pick the only crop, then the first free perch, which is (0, 0).
        CrowRaid raid = new CrowRaid(new WardSurvey(), new FixedRandom(0, 0));

        List<String> report = raid.unfold(map);

        assertInstanceOf(Crow.class, map.at(0, 0).getActor(), "The crow perches at (0, 0)");
        assertEquals(1, report.size());
        assertTrue(report.get(0).contains("(1, 1)"), "The report names the targeted crop's tile");
    }

    @Test
    void scarecrowTurnsTheCrowsAwayFromACoveredCrop() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        map.at(1, 1).setGround(new ParsnipCrop());
        map.at(0, 0).setGround(new Scarecrow());
        CrowRaid raid = new CrowRaid(new WardSurvey(), new FixedRandom(0));

        List<String> report = raid.unfold(map);

        assertEquals(1, report.size());
        assertTrue(report.get(0).startsWith("The Scarecrow at (0, 0)"), "The scarecrow reports the scare");
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                assertFalse(map.at(x, y).containsAnActor(), "No crow lands on a protected farm");
            }
        }
    }

    @Test
    void raidAimsAtNoMoreThanTwoCrops() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 1);
        map.at(0, 0).setGround(new ParsnipCrop());
        map.at(2, 0).setGround(new ParsnipCrop());
        map.at(4, 0).setGround(new ParsnipCrop());
        // Two crop picks, then one perch pick for each.
        CrowRaid raid = new CrowRaid(new WardSurvey(), new FixedRandom(0, 0, 0, 0));

        assertEquals(CrowRaid.MAX_TARGETS, raid.unfold(map).size());
    }

    @Test
    void farmWithoutCropsHasAQuietNight() throws Exception {
        CrowRaid raid = new CrowRaid(new WardSurvey(), new FixedRandom());

        assertEquals(List.of("Crows circle the farm, but there are no crops to raid."),
                raid.unfold(TestMaps.dirtMap(3, 3)));
    }
}
