package game.actions;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.World;
import game.actors.Farmer;
import game.actors.Merchant;
import game.support.ScriptedMenuDisplay;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link QuitAction}: leaving the valley removes the farmer and ends the game.
 */
class QuitActionTest {

    @Test
    void quittingRemovesOnlyTheFarmerFromTheMapAndNamesThem() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Farmer farmer = new Farmer("Bob");
        Merchant merchant = new Merchant();
        map.addActor(farmer, map.at(1, 1));
        map.addActor(merchant, map.at(2, 1));

        String result = new QuitAction().execute(farmer, map);

        assertFalse(map.contains(farmer));
        assertFalse(map.at(1, 1).containsAnActor());
        assertTrue(map.contains(merchant));
        assertTrue(result.contains("Farmer Bob"));
        assertTrue(result.contains("leaves the valley"));
    }

    @Test
    void menuDescriptionNamesTheLeavingActor() {
        Farmer farmer = new Farmer("Bob");

        String description = new QuitAction().menuDescription(farmer);

        assertTrue(description.contains("Farmer Bob"));
        assertTrue(description.contains("leaves the valley"));
    }

    @Test
    void choosingQuitFromTheFarmersMenuEndsTheGameLoop() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        ScriptedMenuDisplay display = new ScriptedMenuDisplay("leaves the valley");
        World world = new World(display) {
        };
        world.addGameMap(map);
        Farmer farmer = new Farmer("Bob");
        world.addPlayer(farmer, map.at(1, 1));
        map.addActor(new Merchant(), map.at(0, 0));

        world.run();

        assertFalse(map.contains(farmer));
        List<String> lines = display.lines();
        assertTrue(lines.stream().anyMatch(line -> line.startsWith("Farmer Bob") && line.contains("leaves the valley")),
                "The executed quit result is printed, not just the menu option");
        assertEquals("Game Over", lines.get(lines.size() - 1));
    }
}
