package game.grounds;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.BreakAction;
import game.capabilities.Chargeable;
import game.items.tools.Pickaxe;
import game.statuses.Charged;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Puddle}, covering the charge it is now able to hold and the
 * behaviour the crop watering in the other requirement still relies on.
 */
class PuddleTest {

    @Test
    void puddleStillHasItsPlainConstructorAndAppearance() {
        Puddle puddle = new Puddle();

        assertEquals('~', puddle.getDisplayChar(),
                "An ordinary puddle still looks like water");
        assertEquals("Puddle", puddle.toString(),
                "An ordinary puddle is still named the same way");
        assertFalse(puddle.hasStatus(Charged.class),
                "A fresh puddle holds no charge");
    }

    @Test
    void puddleCanBeEntered() {
        TestFarmer farmer = new TestFarmer(20);

        assertTrue(new Puddle().canActorEnter(farmer),
                "A puddle can still be walked through, charged or not");
    }

    @Test
    void chargingAPuddleChangesHowItLooks() {
        Puddle puddle = new Puddle();

        puddle.applyCharge();

        assertEquals(Puddle.CHARGED_DISPLAY_CHAR, puddle.getDisplayChar(),
                "A charged puddle is drawn differently so the danger is visible");
    }

    @Test
    void chargedPuddleShocksWhoeverStandsInIt() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location tile = map.at(1, 1);
        Puddle puddle = new Puddle();
        tile.setGround(puddle);
        puddle.applyCharge();
        map.addActor(farmer, tile);
        int before = farmer.getStatistic(ActorStatistics.HEALTH);

        tile.tick();

        assertEquals(before - Charged.DEFAULT_SHOCK_DAMAGE,
                farmer.getStatistic(ActorStatistics.HEALTH),
                "Standing in a charged puddle costs the shock damage");
    }

    @Test
    void chargingAPuddleTwiceDoesNotStackTheShock() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location tile = map.at(1, 1);
        Puddle puddle = new Puddle();
        tile.setGround(puddle);
        puddle.applyCharge();
        puddle.applyCharge();
        map.addActor(farmer, tile);
        int before = farmer.getStatistic(ActorStatistics.HEALTH);

        tile.tick();

        assertEquals(before - Charged.DEFAULT_SHOCK_DAMAGE,
                farmer.getStatistic(ActorStatistics.HEALTH),
                "A puddle charged twice still shocks only once per turn");
    }

    @Test
    void puddleOffersItselfAsSomethingThatCanHoldACharge() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location tile = map.at(1, 1);
        tile.setGround(new Puddle());

        assertNotNull(tile.getGroundAs(Chargeable.class),
                "A puddle answers to the contract that copper nodes look for");
    }

    @Test
    void breakingACopperNodeChargesAnAdjacentPuddle() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.getInventory().add(new Pickaxe());
        map.addActor(farmer, map.at(1, 1));
        Location nodeTile = map.at(0, 1);
        CopperNode node = new CopperNode();
        nodeTile.setGround(node);
        Puddle puddle = new Puddle();
        map.at(0, 0).setGround(puddle);

        new BreakAction(node, nodeTile).execute(farmer, map);

        assertTrue(puddle.hasStatus(Charged.class),
                "A puddle beside a broken copper node ends up charged");
        assertEquals(Puddle.CHARGED_DISPLAY_CHAR, puddle.getDisplayChar(),
                "That puddle is drawn as charged from then on");
    }
}
