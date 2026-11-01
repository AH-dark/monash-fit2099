package game.capabilities;

import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actors.animals.Chicken;
import game.grounds.Dirt;
import game.grounds.Puddle;
import game.grounds.Rock;
import game.grounds.Soil;
import game.items.Fire;
import game.items.potions.SmokePotion;
import game.support.LoopingRandom;
import game.support.SplashTestMaps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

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
    @DisplayName("Fire on ground that cannot be watered goes out and leaves the ground alone")
    void fireOnSoilLeavesSoil() {
        GameMap map = SplashTestMaps.map(",,,");
        Fire fire = new Fire(3, 5, 3);
        map.at(1, 0).addItem(fire);

        fire.onSplash(new SmokePotion(), map.at(1, 0));

        assertFalse(map.at(1, 0).getItems().contains(fire));
        assertInstanceOf(Soil.class, map.at(1, 0).getGround());
    }

    // ---------------- Rock ----------------

    @ParameterizedTest(name = "a row of {0} rock(s) leaves {0} Dirt tile(s) and 2 Stones each")
    @DisplayName("A Rock explodes into Dirt and two Stones, and sets off neighbouring Rocks")
    @ValueSource(ints = {1, 2, 4})   // single rock, smallest chain, longer chain
    void rockChainExplodes(int rocks) {
        GameMap map = SplashTestMaps.map("O".repeat(rocks) + "...");
        Location first = map.at(0, 0);

        first.getGround().asCapability(game.capabilities.Splashable.class).orElseThrow()
                .onSplash(new SmokePotion(), first);

        int stones = 0;
        for (int x = 0; x < rocks; x++) {
            assertInstanceOf(Dirt.class, map.at(x, 0).getGround());
            stones += countStones(map.at(x, 0));
        }
        assertEquals(2 * rocks, stones);
    }

    @Test
    @DisplayName("A Rock that has already exploded does nothing if splashed again")
    void explodedRockDoesNotExplodeTwice() {
        GameMap map = SplashTestMaps.map("O..");
        Rock rock = (Rock) map.at(0, 0).getGround();

        rock.onSplash(new SmokePotion(), map.at(0, 0));
        String second = rock.onSplash(new SmokePotion(), map.at(0, 0));

        assertEquals("", second);
        assertEquals(2, countStones(map.at(0, 0)));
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
