package game.world;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actions.DoNothingAction;
import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.displays.Printable;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.QuitAction;
import game.grounds.crops.Plant;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class WorldRoundLifecycleTest {
    @Test
    void roundsContinueAcrossDuskAndStopWhenThePlayerLeaves() throws Exception {
        StackQueueValleyWorld world = new StackQueueValleyWorld(new SilentDisplay());
        GameMap map = TestMaps.dirtMap(1, 1);
        world.addGameMap(map);
        Plant plant = new Plant('p', "Stationary plant", new Random(0)) {};
        map.at(0, 0).setGround(plant);
        DepartingFarmer farmer = new DepartingFarmer();
        world.addPlayer(farmer, map.at(0, 0));

        // This isolated world uses the production clock and round loop, but has
        // no weather station or randomly acting residents. run() primes previous
        // actions, and fourteen completed rounds cross the standard dusk boundary.
        world.run();

        assertEquals(15, farmer.turns);
        assertEquals(15, plant.getAge());
        assertFalse(map.contains(farmer));
        assertFalse(map.at(0, 0).containsAnActor());
        assertSame(plant, map.at(0, 0).getGround());
    }

    private static class DepartingFarmer extends TestFarmer {
        private int turns;

        DepartingFarmer() {
            super(10);
        }

        @Override
        public Action playTurn(ActionList actions, Action lastAction, GameMap map, Display display) {
            assertInstanceOf(DoNothingAction.class, lastAction);
            turns++;
            return turns == 15 ? new QuitAction() : new DoNothingAction();
        }
    }

    private static class SilentDisplay extends Display {
        @Override
        public void print(Printable printable) {}

        @Override
        public void print(String text) {}

        @Override
        public void endLine() {}
    }
}
