package game.weapons;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.actions.AttackAction;
import game.actions.BuyAction;
import game.actors.Farmer;
import game.actors.Merchant;
import game.actors.creatures.Bat;
import game.actors.creatures.Slime;
import game.coatings.ChargedCoating;
import game.coatings.Coating;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for REQ4 sword combat.
 */
class SwordTest {

    @Test
    void swordDealsTwentyDamageWhenAttackHits() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        TestFarmer farmer = new TestFarmer(20);
        Bat bat = new Bat();

        map.addActor(farmer, map.at(1, 2));
        map.addActor(bat, map.at(1, 1));

        Sword sword = new Sword(new FixedRandom(84));

        sword.attack(farmer, bat, map);

        assertEquals(
                30,
                bat.getStatistic(ActorStatistics.HEALTH)
        );
    }

    @Test
    void swordMissesAtEightyFive() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        TestFarmer farmer = new TestFarmer(20);
        Bat bat = new Bat();

        map.addActor(farmer, map.at(1, 2));
        map.addActor(bat, map.at(1, 1));

        Sword sword = new Sword(new FixedRandom(85));

        sword.attack(farmer, bat, map);

        assertEquals(
                50,
                bat.getStatistic(ActorStatistics.HEALTH)
        );
    }

    @Test
    void coatingStillAppliesWhenSwordMisses() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        TestFarmer farmer = new TestFarmer(20);
        Bat bat = new Bat();

        map.addActor(farmer, map.at(1, 2));
        map.addActor(bat, map.at(1, 1));

        Sword sword = new Sword(new FixedRandom(85));
        RecordingCoating coating = new RecordingCoating();

        sword.applyCoating(coating);
        sword.attack(farmer, bat, map);

        assertTrue(coating.applied);

        assertEquals(
                45,
                bat.getStatistic(ActorStatistics.HEALTH)
        );
    }

    @Test
    void coatingPersistsAcrossMultipleAttacks() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        TestFarmer farmer = new TestFarmer(20);
        Bat bat = new Bat();

        map.addActor(farmer, map.at(1, 2));
        map.addActor(bat, map.at(1, 1));

        Sword sword = new Sword(new FixedRandom(85));
        RecordingCoating coating = new RecordingCoating();

        sword.applyCoating(coating);

        sword.attack(farmer, bat, map);
        sword.attack(farmer, bat, map);

        assertEquals(
                40,
                bat.getStatistic(ActorStatistics.HEALTH)
        );
    }

    @Test
    void applyingNewCoatingReplacesExistingCoating() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        TestFarmer farmer = new TestFarmer(20);
        Bat bat = new Bat();

        map.addActor(farmer, map.at(1, 2));
        map.addActor(bat, map.at(1, 1));

        Sword sword = new Sword(new FixedRandom(85));

        RecordingCoating firstCoating = new RecordingCoating();
        RecordingCoating secondCoating = new RecordingCoating();

        sword.applyCoating(firstCoating);
        sword.applyCoating(secondCoating);

        sword.attack(farmer, bat, map);

        assertFalse(firstCoating.applied);
        assertTrue(secondCoating.applied);

        assertEquals(
                45,
                bat.getStatistic(ActorStatistics.HEALTH)
        );
    }

    @Test
    void chargedCoatingAddsThirtyDamageOnTopOfSwordDamage() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        TestFarmer farmer = new TestFarmer(20);
        Slime slime = new Slime();

        map.addActor(farmer, map.at(1, 2));
        map.addActor(slime, map.at(1, 1));

        Sword sword = new Sword(new FixedRandom(84));
        sword.applyCoating(new ChargedCoating());

        sword.attack(farmer, slime, map);

        assertEquals(
                100,
                slime.getStatistic(ActorStatistics.HEALTH)
        );
    }

    @Test
    void swordOffersAttackAgainstAdjacentHostile() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        TestFarmer farmer = new TestFarmer(20);
        Bat bat = new Bat();
        Sword sword = new Sword();

        map.addActor(farmer, map.at(1, 1));
        map.addActor(bat, map.at(1, 2));

        farmer.getInventory().add(sword);

        ActionList actions = sword.allowableActions(farmer, map);

        assertEquals(1, actions.size());
        assertInstanceOf(AttackAction.class, actions.get(0));
    }

    @Test
    void swordDoesNotOfferAttackAgainstNonHostile() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        TestFarmer farmer = new TestFarmer(20);
        TestFarmer otherActor = new TestFarmer(20);
        Sword sword = new Sword();

        map.addActor(farmer, map.at(1, 1));
        map.addActor(otherActor, map.at(1, 2));

        farmer.getInventory().add(sword);

        ActionList actions = sword.allowableActions(farmer, map);

        assertEquals(0, actions.size());
    }

    @Test
    void buyingSwordWhenMerchantHandsItOverChargesCostAndGivesSword() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Farmer farmer = new Farmer("Test");
        Merchant merchant = new Merchant();
        map.addActor(farmer, map.at(0, 1));
        map.addActor(merchant, map.at(1, 1));
        int coinsBefore = farmer.getStatistic(ActorStatistics.MANA);
        // Scripted 0 makes the merchant hand the sword over.
        Sword sword = new Sword(new game.support.FixedRandom(), new game.support.FixedRandom(0));

        new BuyAction(sword, merchant).execute(farmer, map);

        assertEquals(coinsBefore - 3000, farmer.getStatistic(ActorStatistics.MANA),
                "A sword costs 3000 coins");
        assertTrue(farmer.getInventory().getItems().contains(sword),
                "The farmer receives the sword");
    }

    @Test
    void merchantCanKeepThePaymentAndGiveNothing() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Farmer farmer = new Farmer("Test");
        Merchant merchant = new Merchant();
        map.addActor(farmer, map.at(0, 1));
        map.addActor(merchant, map.at(1, 1));
        int coinsBefore = farmer.getStatistic(ActorStatistics.MANA);
        // Scripted 1 makes the merchant keep the coins.
        Sword sword = new Sword(new game.support.FixedRandom(), new game.support.FixedRandom(1));

        new BuyAction(sword, merchant).execute(farmer, map);

        assertEquals(coinsBefore - 3000, farmer.getStatistic(ActorStatistics.MANA),
                "The payment is taken even when nothing is handed over");
        assertFalse(farmer.getInventory().getItems().contains(sword),
                "The farmer does not receive the sword");
    }

    @Test
    void farmerOneCoinShortCannotBuySword() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Farmer farmer = new Farmer("Test");
        Merchant merchant = new Merchant();
        map.addActor(farmer, map.at(0, 1));
        map.addActor(merchant, map.at(1, 1));
        int coins = farmer.getStatistic(ActorStatistics.MANA);
        farmer.modifyStatistic(ActorStatistics.MANA, StatisticOperations.DECREASE, coins - 2999);
        // An empty script proves no purchase roll is ever made.
        Sword sword = new Sword(new game.support.FixedRandom(), new game.support.FixedRandom());

        new BuyAction(sword, merchant).execute(farmer, map);

        assertEquals(2999, farmer.getStatistic(ActorStatistics.MANA),
                "No coins are taken from a farmer who cannot afford the sword");
        assertFalse(farmer.getInventory().getItems().contains(sword));
    }

    @Test
    void attackingNonHostileActorDealsNoDamageAndDoesNotTriggerCoating() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        TestFarmer friend = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 2));
        map.addActor(friend, map.at(1, 1));
        Sword sword = new Sword(new game.support.FixedRandom());
        RecordingCoating coating = new RecordingCoating();
        sword.applyCoating(coating);

        String result = sword.attack(farmer, friend, map);

        assertEquals(100, friend.getStatistic(ActorStatistics.HEALTH));
        assertFalse(coating.applied, "A refused attack never activates the coating");
        assertTrue(result.contains("cannot attack"), "The refusal is reported, but was: " + result);
    }

    @Test
    void silentCoatingAddsNoExtraLineToTheAttackReport() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Bat bat = new Bat();
        map.addActor(farmer, map.at(1, 2));
        map.addActor(bat, map.at(1, 1));
        Sword sword = new Sword(new FixedRandom(84));
        sword.applyCoating((attacker, target, gameMap) -> "   ");

        String result = sword.attack(farmer, bat, map);

        assertFalse(result.contains(System.lineSeparator()),
                "A coating with nothing to say leaves the report on one line, but was: " + result);
        assertEquals(30, bat.getStatistic(ActorStatistics.HEALTH));
    }

    @Test
    void coatingThatReturnsNullAddsNoExtraLineToTheAttackReport() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Bat bat = new Bat();
        map.addActor(farmer, map.at(1, 2));
        map.addActor(bat, map.at(1, 1));
        Sword sword = new Sword(new FixedRandom(85));
        sword.applyCoating((attacker, target, gameMap) -> null);

        String result = sword.attack(farmer, bat, map);

        assertFalse(result.contains(System.lineSeparator()));
        assertFalse(result.contains("null"), "A null coating report is not printed, but was: " + result);
    }

    @Test
    void swordCarriedByActorOffTheMapOffersNothing() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(new Bat(), map.at(1, 1));
        Sword sword = new Sword();
        farmer.getInventory().add(sword);

        assertEquals(0, sword.allowableActions(farmer, map).size());
    }

    private static class FixedRandom extends Random {

        private final int value;

        FixedRandom(int value) {
            this.value = value;
        }

        @Override
        public int nextInt(int bound) {
            return value % bound;
        }
    }

    private static class RecordingCoating implements Coating {

        private boolean applied;

        @Override
        public String applyOnAttack(
                Actor attacker,
                Actor target,
                GameMap map
        ) {
            this.applied = true;
            target.hurt(5);
            return "Test coating applied.";
        }
    }
}
