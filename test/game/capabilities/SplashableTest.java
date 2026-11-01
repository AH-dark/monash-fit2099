package game.capabilities;

import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actors.animals.Chicken;
import game.actors.animals.Cow;
import game.grounds.Dirt;
import game.grounds.Puddle;
import game.grounds.Rock;
import game.items.Fire;
import game.items.potions.SmokePotion;
import game.support.LoopingRandom;
import game.support.SplashTestMaps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * REQ3: the three retrofitted {@code Splashable} reactions: Fire, Rock and Chicken.
 */
class SplashableTest {

    // ---------------- Fire ----------------

    @Test
    @DisplayName("Fire on Dirt goes out and the Dirt becomes a Puddle")
    void fireOnDirtBecomesPuddle() {
        GameMap map = SplashTestMaps.map("...");
        Fire fire = new Fire(3, 5, 3);
        map.at(1, 0).addItem(fire);

        fire.onSplash(new SmokePotion(), map.at(1, 0));

        assertFalse(map.at(1, 0).getItems().contains(fire));
        assertInstanceOf(Puddle.class, map.at(1, 0).getGround());
    }

    @Test
    @DisplayName("Fire on Soil goes out and leaves a Puddle even though Soil is not Waterable")
    void fireOnSoilBecomesPuddleToo() {
        GameMap map = SplashTestMaps.map(",,,");
        Fire fire = new Fire(3, 5, 3);
        map.at(1, 0).addItem(fire);

        fire.onSplash(new SmokePotion(), map.at(1, 0));

        assertFalse(map.at(1, 0).getItems().contains(fire));
        assertInstanceOf(Puddle.class, map.at(1, 0).getGround());
    }

    // ---------------- Rock ----------------

    @Test
    @DisplayName("A Rock cracks into Dirt and drops one Stone on a random adjacent tile")
    void rockCracksIntoDirtAndDropsOneStone() {
        GameMap map = SplashTestMaps.map("...", ".O.", "...");
        Location rockTile = map.at(1, 1);
        Rock rock = new Rock(new LoopingRandom(0));
        rockTile.setGround(rock);

        rock.onSplash(new SmokePotion(), rockTile);

        assertInstanceOf(Dirt.class, rockTile.getGround());
        long totalStones = 0;
        for (Location tile : rockTile.getNearbyLocations(1)) {
            totalStones += countStones(tile);
        }
        assertEquals(1, totalStones);
        assertEquals(0, countStones(rockTile));
    }

    @Test
    @DisplayName("Splashing one Rock does not chain-explode a neighbouring Rock")
    void rockDoesNotChainExplodeNeighbours() {
        GameMap map = SplashTestMaps.map("OO.");
        Location first = map.at(0, 0);

        ((Rock) first.getGround()).onSplash(new SmokePotion(), first);

        assertInstanceOf(Dirt.class, first.getGround());
        assertInstanceOf(Rock.class, map.at(1, 0).getGround());
    }

    // ---------------- Chicken ----------------

    @ParameterizedTest(name = "roll {0}, boxed in = {1} -> {2} egg(s), fled = {3}")
    @DisplayName("A splashed Chicken lays 1-2 eggs and flees if it can")
    @CsvSource({
            "0, false, 1, true",    // typical: one egg, runs away
            "1, false, 2, true",    // upper bound: two eggs
            "1, true, 2, false"     // edge: boxed in by rock, eggs under itself, cannot flee
    })
    void chickenPanics(int roll, boolean boxedIn, int expectedEggs, boolean expectedFled) throws Exception {
        GameMap map = boxedIn
                ? SplashTestMaps.map("OOO", "O.O", "OOO")
                : SplashTestMaps.map("...", "...", "...");
        Location start = map.at(1, 1);
        Chicken chicken = new Chicken(new LoopingRandom(roll, 0, 0, 0));
        map.addActor(chicken, start);

        chicken.onSplash(new SmokePotion(), start);

        int eggs = countEggs(start);
        for (Location tile : start.getNearbyLocations(1)) {
            eggs += countEggs(tile);
        }
        assertEquals(expectedEggs, eggs);
        assertEquals(expectedFled, map.locationOf(chicken) != start);
        if (!expectedFled) {
            assertSame(start, map.locationOf(chicken));
        }
        assertTrue(map.contains(chicken));
    }

    @Test
    @DisplayName("A splashed Chicken never lays an egg on, or flees to, a tile occupied by another actor")
    void chickenAvoidsActorOccupiedAdjacentTiles() throws Exception {
        GameMap map = SplashTestMaps.map("...", "...", "...");
        Location start = map.at(1, 1);
        Chicken chicken = new Chicken(new LoopingRandom(0, 0, 0));
        map.addActor(chicken, start);
        Location blocked = map.at(0, 1);
        map.addActor(new Cow(), blocked);

        chicken.onSplash(new SmokePotion(), start);

        assertEquals(0, countEggs(blocked));
        assertFalse(map.locationOf(chicken) == blocked);
    }

    private static long countStones(Location tile) {
        return tile.getItems().stream().filter(item -> item.toString().equals("Stone")).count();
    }

    private static int countEggs(Location tile) {
        int eggs = 0;
        for (Item item : tile.getItems()) {
            if (item.toString().equals("Egg")) {
                eggs++;
            }
        }
        return eggs;
    }
}
