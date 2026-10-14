package game.actors;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actions.DoNothingAction;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.BreakAction;
import game.actions.FeedAction;
import game.items.minerals.Geode;
import game.items.produce.RawParsnip;
import game.statuses.Burning;
import game.support.FixedRandom;
import game.support.TestMaps;
import game.actors.animals.Cow;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnvironmentalDeathTest {
    @Test
    void geodeExplosionKillsAnimalAndItsNextTurnRemovesIt() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Farmer farmer = new Farmer("Test");
        Cow cow = new Cow();
        map.addActor(farmer, map.at(1, 1));
        map.addActor(cow, map.at(1, 0));
        Geode geode = new Geode(new FixedRandom(1));
        farmer.getInventory().add(geode);

        new BreakAction(geode).execute(farmer, map);

        assertFalse(cow.isConscious());
        assertInstanceOf(DoNothingAction.class, cow.playTurn(
                new ActionList(), new DoNothingAction(), map, new Display()));
        assertFalse(map.contains(cow));
    }

    @Test
    void deadAnimalDoesNotOfferFeedingActions() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Cow cow = new Cow();
        map.addActor(cow, map.at(1, 1));
        cow.hurt(100);

        assertEquals(0, new RawParsnip().feedActionsFor(cow, map.at(1, 1)).size());
    }

    @Test
    void feedingCannotReviveAnAnimalKilledByEnvironmentalDamage() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Farmer farmer = new Farmer("Test");
        Cow cow = new Cow();
        map.addActor(farmer, map.at(0, 1));
        map.addActor(cow, map.at(1, 1));
        cow.hurt(100);
        RawParsnip food = new RawParsnip();
        farmer.getInventory().add(food);

        new FeedAction(cow, cow, food, food).execute(farmer, map);

        assertFalse(cow.isConscious());
        assertTrue(farmer.getInventory().getItems().contains(food));
        assertEquals(20, farmer.getStatistic(ActorStatistics.STAMINA));
    }

    @Test
    void burningMerchantStopsTradingAndIsRemovedOnItsTurn() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Farmer farmer = new Farmer("Test");
        Merchant merchant = new Merchant();
        map.addActor(farmer, map.at(0, 1));
        map.addActor(merchant, map.at(1, 1));
        merchant.hurt(95);
        merchant.addStatus(new Burning(5, 3));
        merchant.tickStatuses(map.at(1, 1));

        assertFalse(merchant.isConscious());
        assertEquals(0, merchant.allowableActions(farmer, "West", map).size());
        assertInstanceOf(DoNothingAction.class, merchant.playTurn(
                new ActionList(), new DoNothingAction(), map, new Display()));
        assertFalse(map.contains(merchant));
    }
}
