package game.grounds.wards;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.events.CrowRaid;
import game.events.EventKind;
import game.events.WardSurvey;
import game.grounds.Dirt;
import game.grounds.crops.ParsnipCrop;
import game.statuses.Burning;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the three wards' own effects: the scarecrow wearing out once per raid
 * regardless of how many crops it protected that raid, the stone path putting out
 * burns before their damage lands, and which events each ward counters.
 */
class WardsTest {

    @Test
    void scarecrowProtectsBothTargetsOnEachOfThreeRaidsThenCollapsesLeavingLaterRaidsUnprotected()
            throws Exception {
        GameMap map = TestMaps.dirtMap(5, 1);
        Location post = map.at(0, 0);
        Location cropA = map.at(1, 0);
        Location cropB = map.at(2, 0);
        cropA.setGround(new ParsnipCrop());
        cropB.setGround(new ParsnipCrop());
        post.setGround(new Scarecrow());
        WardSurvey wards = new WardSurvey();
        // Two crop picks per raid, three raids: always picks cropA then cropB.
        CrowRaid raid = new CrowRaid(wards, new FixedRandom(0, 0, 0, 0, 0, 0));

        for (int raidNumber = 1; raidNumber <= 2; raidNumber++) {
            List<String> report = raid.unfold(map);
            assertEquals(2, report.size(), "Both targeted crops are scared off in raid " + raidNumber);
            for (String line : report) {
                assertTrue(line.startsWith("The Scarecrow at (0, 0)"), "Raid " + raidNumber + " is intercepted");
                assertFalse(line.contains("collapses"), "Raid " + raidNumber + " does not wear the scarecrow out");
            }
            assertInstanceOf(Scarecrow.class, post.getGround(), "The scarecrow still stands after raid " + raidNumber);
        }

        List<String> thirdRaid = raid.unfold(map);
        assertEquals(3, thirdRaid.size(), "Both crops are protected this raid, plus the collapse report");
        assertTrue(thirdRaid.get(0).startsWith("The Scarecrow at (0, 0)"), "The first crop is protected");
        assertTrue(thirdRaid.get(1).startsWith("The Scarecrow at (0, 0)"), "The second crop is protected too");
        assertTrue(thirdRaid.get(2).contains("collapses"), "Durability is spent once per raid, after both targets are resolved");
        assertInstanceOf(Dirt.class, post.getGround(), "The third raid wears the scarecrow out after protecting both crops");

        assertFalse(wards.isGuarded(EventKind.CROWS, cropA), "With the scarecrow gone, a later raid finds the crop unprotected");
        assertFalse(wards.isGuarded(EventKind.CROWS, cropB));

        List<String> fourthRaid = new CrowRaid(wards, new FixedRandom(0, 0, 0, 0)).unfold(map);
        assertEquals(2, fourthRaid.size());
        assertTrue(fourthRaid.stream().allMatch(line -> line.startsWith("A Crow lands")));
        assertInstanceOf(game.actors.Crow.class, post.getActor());
        assertInstanceOf(game.actors.Crow.class, cropA.getActor());
    }

    @Test
    void scarecrowNeedsPositiveDurability() {
        assertThrows(IllegalArgumentException.class, () -> new Scarecrow(0));
    }

    @Test
    void stonePathExtinguishesBurningBeforeItsExactLethalDamage() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 1);
        Location tile = map.at(0, 0);
        tile.setGround(new StonePath());
        TestFarmer farmer = new TestFarmer(10);
        map.addActor(farmer, tile);
        // Bring health down to exactly the burn's damage, so a one-turn-late cure would kill.
        farmer.hurt(farmer.getStatistic(ActorStatistics.HEALTH) - 5);
        farmer.addStatus(new Burning(5, 3));

        // The real map ticks actor statuses before grounds, so this exercises that order.
        map.tick();

        assertEquals(5, farmer.getStatistic(ActorStatistics.HEALTH),
                "The Stone path extinguishes the burn before this turn's damage, not after it");
        assertTrue(farmer.isConscious());
        assertFalse(farmer.hasStatus(Burning.class));
    }

    @Test
    void burningStillDamagesTheSameVictimOnOrdinaryGround() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 1);
        Location tile = map.at(0, 0);
        TestFarmer farmer = new TestFarmer(10);
        map.addActor(farmer, tile);
        farmer.hurt(farmer.getStatistic(ActorStatistics.HEALTH) - 5);
        farmer.addStatus(new Burning(5, 3));

        map.tick();

        assertEquals(0, farmer.getStatistic(ActorStatistics.HEALTH),
                "Dirt does not extinguish burning, so the same burn costs its full damage");
        assertTrue(farmer.hasStatus(Burning.class), "Two of the burn's three turns remain");
    }

    @Test
    void eachWardCountersExactlyOneKindOfEvent() {
        assertTrue(new Scarecrow().counters(EventKind.CROWS));
        assertTrue(new LightningRod().counters(EventKind.LIGHTNING));
        assertTrue(new StonePath().counters(EventKind.WEEDS));
        for (EventKind kind : EventKind.values()) {
            int counteredBy = (new Scarecrow().counters(kind) ? 1 : 0)
                    + (new LightningRod().counters(kind) ? 1 : 0)
                    + (new StonePath().counters(kind) ? 1 : 0);
            assertTrue(counteredBy <= 1, kind + " is countered by at most one ward");
        }
        assertFalse(new Scarecrow().counters(EventKind.METEORITE), "Nothing stops a meteorite");
    }

    @Test
    void solidWardsBlockMovementButTheStonePathCanBeWalkedOn() {
        TestFarmer farmer = new TestFarmer(10);

        assertFalse(new Scarecrow().canActorEnter(farmer));
        assertFalse(new LightningRod().canActorEnter(farmer));
        assertTrue(new StonePath().canActorEnter(farmer));
    }
}
