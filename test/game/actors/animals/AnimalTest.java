package game.actors.animals;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actions.DoNothingAction;
import edu.monash.fit2099.engine.actions.MoveActorAction;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.grounds.Rock;
import game.items.produce.Egg;
import game.items.produce.Milk;
import game.support.FixedRandom;
import game.support.ScriptedMenuDisplay;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Animal}, {@link Chicken} and {@link Cow}: wandering and feed produce.
 */
class AnimalTest {

    private static long count(Location tile, Class<? extends Item> type) {
        return tile.getItems().stream().filter(type::isInstance).count();
    }

    private static long countOnMap(GameMap map, Class<? extends Item> type) {
        long total = 0;
        for (int x : map.getXRange()) {
            for (int y : map.getYRange()) {
                total += count(map.at(x, y), type);
            }
        }
        return total;
    }

    @Test
    void animalsHaveTheirNamesAndHealth() {
        Chicken chicken = new Chicken(new FixedRandom());
        Cow cow = new Cow(new FixedRandom());

        assertEquals("Chicken", chicken.toString());
        assertEquals(10, chicken.getMaximumStatistic(ActorStatistics.HEALTH));
        assertEquals("Cow", cow.toString());
        assertEquals(20, cow.getMaximumStatistic(ActorStatistics.HEALTH));
    }

    @Test
    void animalWandersOntoTheOnlyEnterableNeighbour() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Chicken chicken = new Chicken(new FixedRandom());
        map.addActor(chicken, map.at(1, 1));
        Location open = map.at(0, 0);
        for (Location tile : map.at(1, 1).getNearbyLocations(1)) {
            if (tile != open) {
                tile.setGround(new Rock());
            }
        }

        Action action = chicken.playTurn(new ActionList(), new DoNothingAction(), map, new ScriptedMenuDisplay());
        assertInstanceOf(MoveActorAction.class, action);
        action.execute(chicken, map);

        assertSame(open, map.locationOf(chicken));
    }

    @Test
    void animalDoesNothingWhenBoxedInByTerrainAndOtherActors() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Cow cow = new Cow(new FixedRandom());
        map.addActor(cow, map.at(1, 1));
        Location occupied = map.at(2, 1);
        map.addActor(new TestFarmer(20), occupied);
        for (Location tile : map.at(1, 1).getNearbyLocations(1)) {
            if (tile != occupied) {
                tile.setGround(new Rock());
            }
        }

        Action action = cow.playTurn(new ActionList(), new DoNothingAction(), map, new ScriptedMenuDisplay());
        action.execute(cow, map);

        assertInstanceOf(DoNothingAction.class, action);
        assertSame(map.at(1, 1), map.locationOf(cow));
    }

    @Test
    void unconsciousChickenIsRemovedInsteadOfWandering() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Chicken chicken = new Chicken(new FixedRandom());
        map.addActor(chicken, map.at(1, 1));
        chicken.hurt(10);

        Action action = chicken.playTurn(new ActionList(), new DoNothingAction(), map, new ScriptedMenuDisplay());

        assertInstanceOf(DoNothingAction.class, action);
        assertFalse(map.contains(chicken));
    }

    @Test
    void chickenLaysOneEggOnTheChosenNeighbourWhenTheBonusRollFails() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Chicken chicken = new Chicken(new FixedRandom(1, 4));
        Location here = map.at(1, 1);
        map.addActor(chicken, here);
        chicken.hurt(5);

        String result = chicken.applyFeedEffect(new TestFarmer(20), here);

        Location chosen = here.getNearbyLocations(1).get(4);
        assertEquals(1, count(chosen, Egg.class));
        assertEquals(1, countOnMap(map, Egg.class));
        assertEquals(8, chicken.getStatistic(ActorStatistics.HEALTH));
        assertTrue(result.contains("Egg"));
    }

    @Test
    void chickenLaysASecondEggWhenTheBonusRollSucceeds() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Chicken chicken = new Chicken(new FixedRandom(0, 0, 7));
        Location here = map.at(1, 1);
        map.addActor(chicken, here);

        chicken.applyFeedEffect(new TestFarmer(20), here);

        List<Location> nearby = here.getNearbyLocations(1);
        assertEquals(1, count(nearby.get(0), Egg.class));
        assertEquals(1, count(nearby.get(7), Egg.class));
        assertEquals(2, countOnMap(map, Egg.class));
        assertEquals(0, count(here, Egg.class), "Eggs never land under the chicken");
    }

    @Test
    void chickenHealingIsCappedAtItsMaximumHealth() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Chicken chicken = new Chicken(new FixedRandom(1, 0));
        map.addActor(chicken, map.at(1, 1));
        chicken.hurt(1);

        chicken.applyFeedEffect(new TestFarmer(20), map.at(1, 1));

        assertEquals(10, chicken.getStatistic(ActorStatistics.HEALTH));
    }

    @Test
    void cowDropsExactlyOneMilkOnTheChosenNeighbourAndHealsFive() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Cow cow = new Cow(new FixedRandom(6));
        Location here = map.at(1, 1);
        map.addActor(cow, here);
        cow.hurt(12);

        String result = cow.applyFeedEffect(new TestFarmer(20), here);

        assertEquals(1, count(here.getNearbyLocations(1).get(6), Milk.class));
        assertEquals(1, countOnMap(map, Milk.class));
        assertEquals(13, cow.getStatistic(ActorStatistics.HEALTH));
        assertTrue(result.contains("Milk"));
    }

    @Test
    void cowHealingIsCappedAtItsMaximumHealth() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Cow cow = new Cow(new FixedRandom(0));
        map.addActor(cow, map.at(1, 1));
        cow.hurt(2);

        cow.applyFeedEffect(new TestFarmer(20), map.at(1, 1));

        assertEquals(20, cow.getStatistic(ActorStatistics.HEALTH));
    }

    @Test
    void cornerCowOnlyDropsMilkWithinTheMap() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Cow cow = new Cow(new FixedRandom(2));
        Location corner = map.at(0, 0);
        map.addActor(cow, corner);

        cow.applyFeedEffect(new TestFarmer(20), corner);

        assertEquals(3, corner.getNearbyLocations(1).size());
        assertEquals(1, count(map.at(1, 1), Milk.class));
    }
}
