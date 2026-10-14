package game.weapons;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.AttackAction;
import game.actors.creatures.Bat;
import game.coatings.Coating;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;
import game.actors.creatures.Slime;
import game.coatings.ChargedCoating;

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