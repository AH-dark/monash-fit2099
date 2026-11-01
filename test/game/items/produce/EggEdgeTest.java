package game.items.produce;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actors.Farmer;
import game.capabilities.TradeResult;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class EggEdgeTest {
    /** Occupies the sole hatch destination after discovery but before placement. */
    private Random occupyOnSelection(Location destination, Farmer blocker) {
        return new Random() {
            @Override
            public boolean nextBoolean() {
                return true;
            }

            @Override
            public int nextInt(int bound) {
                if (bound == 1) {
                    try {
                        destination.addActor(blocker);
                    } catch (Exception exception) {
                        throw new AssertionError(exception);
                    }
                }
                return 0;
            }
        };
    }

    @Test
    void saleStillPaysWhenTheSelectedHatchTileBecomesOccupied() throws Exception {
        GameMap map = TestMaps.dirtMap(2, 1);
        Farmer blocker = new Farmer("Visitor");
        Location destination = map.at(1, 0);
        Egg egg = new Egg(occupyOnSelection(destination, blocker));

        TradeResult result = egg.sell(new Farmer("Seller"), map.at(0, 0));

        assertEquals(40, result.coins());
        assertTrue(result.message().contains("could not place a Chicken"));
        assertSame(blocker, destination.getActor());
        assertFalse(map.at(0, 0).containsAnActor());
    }

    @Test
    void cookingDoesNotDisplaceAnActorArrivingAfterHatchTileDiscovery() throws Exception {
        GameMap map = TestMaps.dirtMap(2, 1);
        Farmer blocker = new Farmer("Visitor");
        Location destination = map.at(1, 0);
        Egg egg = new Egg(occupyOnSelection(destination, blocker));

        egg.applyIngredientEffect(map.at(0, 0));

        assertSame(blocker, destination.getActor());
        assertFalse(map.at(0, 0).containsAnActor());
    }

    @Test
    void rawEggConsumptionDoesNotHealOrRemoveItAndOffersNoConsumeAction() throws Exception {
        GameMap map = TestMaps.dirtMap(2, 1);
        Farmer farmer = new Farmer("Bob");
        map.addActor(farmer, map.at(0, 0));
        farmer.hurt(20);
        Egg egg = new Egg();
        farmer.getInventory().add(egg);
        int health = farmer.getStatistic(ActorStatistics.HEALTH);

        assertEquals("It is raw", egg.consume(farmer));

        assertEquals(health, farmer.getStatistic(ActorStatistics.HEALTH));
        assertTrue(farmer.getInventory().getItems().contains(egg));
        assertTrue(egg.allowableActions(farmer, map).getUnmodifiableActionList().isEmpty());
    }
}
