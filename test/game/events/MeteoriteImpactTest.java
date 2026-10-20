package game.events;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.grounds.Dirt;
import game.grounds.Meteorite;
import game.grounds.Rock;
import game.grounds.Soil;
import game.grounds.crops.ParsnipCrop;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link MeteoriteImpact}: the crater, the flattened crops and the
 * shockwave that throws or slams the actors around it.
 */
class MeteoriteImpactTest {

    /**
     * Fills every tile except the listed ones with the given ground.
     */
    private void fillExcept(GameMap map, Supplier<Ground> filler, Location... kept) {
        for (int x : map.getXRange()) {
            for (int y : map.getYRange()) {
                Location cell = map.at(x, y);
                if (!List.of(kept).contains(cell)) {
                    cell.setGround(filler.get());
                }
            }
        }
    }

    @Test
    void meteoriteLodgesInTheCraterAndFlattensOnlyTheCropsAroundIt() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        fillExcept(map, ParsnipCrop::new, map.at(2, 2));

        new MeteoriteImpact(new WardSurvey(), new FixedRandom(0)).unfold(map);

        assertInstanceOf(Meteorite.class, map.at(2, 2).getGround(), "The meteorite lands on the only bare dirt");
        assertInstanceOf(Dirt.class, map.at(1, 1).getGround(), "A diagonal neighbour is inside the blast");
        assertInstanceOf(ParsnipCrop.class, map.at(0, 0).getGround(), "Two tiles away is outside the blast");
    }

    @Test
    void shockwaveThrowsAnActorOneTileFurtherFromTheCrater() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        TestFarmer farmer = new TestFarmer(10);
        fillExcept(map, Rock::new, map.at(2, 2), map.at(2, 1), map.at(2, 0));
        map.at(2, 0).setGround(new Soil());
        map.addActor(farmer, map.at(2, 1));

        String report = new MeteoriteImpact(new WardSurvey(), new FixedRandom(0)).unfold(map).get(0);

        assertEquals(map.at(2, 0), map.locationOf(farmer), "Standing north of the crater sends you further north");
        assertEquals(100, farmer.getStatistic(ActorStatistics.HEALTH), "A thrown actor is not hurt");
        assertTrue(report.contains("throws Test Bob back to (2, 0)"));
    }

    @Test
    void actorWithNowhereToLandIsSlammedInstead() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(10);
        Location edge = map.at(1, 0);
        fillExcept(map, Rock::new, map.at(1, 1), edge);
        map.addActor(farmer, edge);

        new MeteoriteImpact(new WardSurvey(), new FixedRandom(0)).unfold(map);

        assertEquals(edge, map.locationOf(farmer), "Nobody is thrown off the map");
        assertEquals(100 - MeteoriteImpact.SLAM_DAMAGE, farmer.getStatistic(ActorStatistics.HEALTH));
    }

    @Test
    void farmWithoutBareDirtHasAQuietNight() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 1);
        map.at(0, 0).setGround(new Soil());

        assertEquals("A meteorite streaks overhead and vanishes beyond the hills.",
                new MeteoriteImpact(new WardSurvey(), new FixedRandom()).unfold(map).get(0));
    }
}
