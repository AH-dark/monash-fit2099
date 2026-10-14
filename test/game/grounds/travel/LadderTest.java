package game.grounds.travel;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import game.travel.FixedDestination;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Tests for {@link Ladder}, covering the rule that it only works underfoot and the
 * fall that may happen on the way down without stopping the journey.
 */
class LadderTest {

    @Test
    void ladderIsOnlyUsableWhileStandingOnIt() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        Location ladderTile = map.at(0, 1);
        Ladder ladder = new Ladder(List.of(new FixedDestination(map.at(2, 2))), new FixedRandom());
        ladderTile.setGround(ladder);

        assertEquals(0, ladder.allowableActions(farmer, ladderTile, "West").size(),
                "A ladder in an adjacent tile offers nothing");
        assertEquals(1, ladder.allowableActions(farmer, ladderTile, "").size(),
                "A ladder underfoot offers its journey");
    }

    @Test
    void ladderOffersOneJourneyPerDestination() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location ladderTile = map.at(1, 1);
        map.addActor(farmer, ladderTile);
        Ladder ladder = new Ladder(List.of(
                new FixedDestination(map.at(2, 2)),
                new FixedDestination(map.at(0, 0))), new FixedRandom());
        ladderTile.setGround(ladder);

        assertEquals(2, ladder.allowableActions(farmer, ladderTile, "").size(),
                "A ladder with two destinations offers two journeys");
    }

    @Test
    void climbingCarriesTheFarmerToThePairedLadder() throws Exception {
        List<GameMap> maps = TestMaps.linkedDirtMaps(3, 3);
        GameMap farm = maps.get(0);
        GameMap mines = maps.get(1);
        TestFarmer farmer = new TestFarmer(20);
        Location farmLadderTile = farm.at(1, 1);
        Location minesLadderTile = mines.at(0, 0);
        farm.addActor(farmer, farmLadderTile);
        // Scripted 1 keeps the farmer's footing, isolating the travel itself.
        Ladder ladder = new Ladder(List.of(new FixedDestination(minesLadderTile)), new FixedRandom(1));
        farmLadderTile.setGround(ladder);

        ladder.allowableActions(farmer, farmLadderTile, "").get(0).execute(farmer, farm);

        assertSame(minesLadderTile, mines.locationOf(farmer),
                "Climbing down lands the farmer on the paired ladder in the mines");
    }

    @Test
    void aFallHurtsTheClimberWithoutStoppingTheJourney() throws Exception {
        List<GameMap> maps = TestMaps.linkedDirtMaps(3, 3);
        GameMap farm = maps.get(0);
        GameMap mines = maps.get(1);
        TestFarmer farmer = new TestFarmer(20);
        Location farmLadderTile = farm.at(1, 1);
        Location minesLadderTile = mines.at(0, 0);
        farm.addActor(farmer, farmLadderTile);
        int before = farmer.getStatistic(ActorStatistics.HEALTH);
        // Scripted 0 makes the farmer lose their footing.
        Ladder ladder = new Ladder(List.of(new FixedDestination(minesLadderTile)), new FixedRandom(0));
        farmLadderTile.setGround(ladder);

        ladder.allowableActions(farmer, farmLadderTile, "").get(0).execute(farmer, farm);

        assertSame(minesLadderTile, mines.locationOf(farmer),
                "A fall does not stop the farmer from arriving");
        assertEquals(before - Ladder.FALL_DAMAGE, farmer.getStatistic(ActorStatistics.HEALTH),
                "A fall costs the climber the fall damage");
    }

    @Test
    void keepingOnesFootingCostsNothing() throws Exception {
        List<GameMap> maps = TestMaps.linkedDirtMaps(3, 3);
        GameMap farm = maps.get(0);
        GameMap mines = maps.get(1);
        TestFarmer farmer = new TestFarmer(20);
        Location farmLadderTile = farm.at(1, 1);
        farm.addActor(farmer, farmLadderTile);
        int before = farmer.getStatistic(ActorStatistics.HEALTH);
        Ladder ladder = new Ladder(List.of(new FixedDestination(mines.at(0, 0))), new FixedRandom(1));
        farmLadderTile.setGround(ladder);

        ladder.allowableActions(farmer, farmLadderTile, "").get(0).execute(farmer, farm);

        assertEquals(before, farmer.getStatistic(ActorStatistics.HEALTH),
                "A climber who keeps their footing takes no damage");
    }
}
