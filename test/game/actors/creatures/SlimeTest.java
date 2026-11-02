package game.actors.creatures;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.Exit;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.AttackAction;
import game.actors.Farmer;
import game.capabilities.ActorAbility;
import game.grounds.Rock;
import game.support.TestMaps;
import game.weapons.CreatureIntrinsicWeapon;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link Slime}.
 */
class SlimeTest {

    @Test
    void slimeHasRequiredHealthAndHostileAbility() {
        Slime slime = new Slime();

        assertEquals(
                150,
                slime.getMaximumStatistic(ActorStatistics.HEALTH)
        );

        assertEquals(
                150,
                slime.getStatistic(ActorStatistics.HEALTH)
        );

        assertTrue(
                slime.hasAbility(ActorAbility.HOSTILE)
        );
    }

    @Test
    void slimeWeaponDealsRequiredDamage() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        Slime slime = new Slime(
                new FixedRandom(0),
                new FixedRandom(50)
        );

        Farmer farmer = new Farmer("Bob");

        int before =
                farmer.getStatistic(ActorStatistics.HEALTH);

        slime.getIntrinsicWeapon().attack(
                slime,
                farmer,
                map
        );

        assertEquals(
                before - 15,
                farmer.getStatistic(ActorStatistics.HEALTH)
        );
    }

    @Test
    void slimeSpawnsAnotherSlimeWhenReactionSucceeds() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        Slime slime = new Slime(
                new FixedRandom(0),
                new FixedRandom(0)
        );

        Farmer attacker = new Farmer("Bob");

        map.addActor(
                slime,
                map.at(1, 1)
        );

        slime.reactToAttack(
                attacker,
                map,
                map.locationOf(slime)
        );

        int adjacentSlimes = 0;

        for (Exit exit : map.locationOf(slime).getExits()) {
            if (exit.getDestination().getActor() instanceof Slime) {
                adjacentSlimes++;
            }
        }

        assertEquals(1, adjacentSlimes);
    }

    @Test
    void slimeDoesNotSpawnWhenReactionFails() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        Slime slime = new Slime(
                new FixedRandom(0),
                new FixedRandom(50)
        );

        Farmer attacker = new Farmer("Bob");

        map.addActor(
                slime,
                map.at(1, 1)
        );

        slime.reactToAttack(
                attacker,
                map,
                map.locationOf(slime)
        );

        int adjacentSlimes = 0;

        for (Exit exit : map.locationOf(slime).getExits()) {
            if (exit.getDestination().getActor() instanceof Slime) {
                adjacentSlimes++;
            }
        }

        assertEquals(0, adjacentSlimes);
    }

    @Test
    void successfulSplitRollSpawnsNothingWhenEveryNeighbourIsBlocked() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        Slime slime = new Slime(new FixedRandom(0), new FixedRandom(0));
        Farmer attacker = new Farmer("Bob");

        map.addActor(slime, map.at(1, 1));
        for (Location tile : map.at(1, 1).getNearbyLocations(1)) {
            tile.setGround(new Rock());
        }

        String reaction = slime.reactToAttack(attacker, map, map.at(1, 1));

        assertEquals("", reaction);
        for (Location tile : map.at(1, 1).getNearbyLocations(1)) {
            assertFalse(tile.containsAnActor());
        }
    }

    @Test
    void successfulSplitIsReportedAndTheNewSlimeIsAtFullHealth() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        Slime slime = new Slime(new FixedRandom(0), new FixedRandom(0));
        map.addActor(slime, map.at(1, 1));
        slime.hurt(100);

        String reaction = slime.reactToAttack(new Farmer("Bob"), map, map.at(1, 1));

        assertTrue(reaction.contains("splits"));
        Slime spawned = null;
        for (Exit exit : map.at(1, 1).getExits()) {
            if (exit.getDestination().getActor() instanceof Slime other) {
                spawned = other;
            }
        }
        assertTrue(spawned != null && spawned != slime);
        assertEquals(150, spawned.getStatistic(ActorStatistics.HEALTH));
    }

    @Test
    void lethalAttackStillAllowsASplitBeforeTheOriginalSlimeIsRemoved() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Slime slime = new Slime(new FixedRandom(0), new FixedRandom(0));
        map.addActor(slime, map.at(1, 1));
        Farmer attacker = new Farmer("Bob");

        new AttackAction(slime,
                new CreatureIntrinsicWeapon(150, "smashes", 100, "hammer", new FixedRandom(0)),
                "east").execute(attacker, map);

        assertFalse(slime.isConscious());
        assertFalse(map.contains(slime));
        assertFalse(map.at(1, 1).containsAnActor());
        assertEquals(1, countSlimes(map));
        Slime spawned = map.at(1, 1).getExits().stream()
                .map(exit -> exit.getDestination().getActor())
                .filter(Slime.class::isInstance).map(Slime.class::cast)
                .findFirst().orElseThrow();
        assertEquals(150, spawned.getStatistic(ActorStatistics.HEALTH));
    }

    private static int countSlimes(GameMap map) {
        int count = 0;
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                if (map.at(x, y).getActor() instanceof Slime) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Random generator that always returns a predictable value.
     */
    private static class FixedRandom extends Random {

        private final int value;

        FixedRandom(int value) {
            this.value = value;
        }

        @Override
        public int nextInt(int bound) {
            return this.value % bound;
        }
    }
}
