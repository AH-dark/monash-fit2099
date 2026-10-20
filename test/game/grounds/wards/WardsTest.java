package game.grounds.wards;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.events.EventKind;
import game.grounds.Dirt;
import game.grounds.crops.ParsnipCrop;
import game.statuses.Burning;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the three wards' own effects: the scarecrow wearing out, the stone path
 * putting out burns, and which events each ward counters.
 */
class WardsTest {

    @Test
    void scarecrowCollapsesIntoDirtAfterItsLastRaid() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 1);
        Location post = map.at(0, 0);
        Location crop = map.at(1, 0);
        crop.setGround(new ParsnipCrop());
        Scarecrow scarecrow = new Scarecrow(2);
        post.setGround(scarecrow);

        String first = scarecrow.intercept(EventKind.CROWS, post, crop);
        assertSame(scarecrow, post.getGround(), "One raid does not wear out a two-raid scarecrow");
        assertFalse(first.contains("collapses"));

        String second = scarecrow.intercept(EventKind.CROWS, post, crop);
        assertInstanceOf(Dirt.class, post.getGround(), "The worn-out scarecrow leaves dirt");
        assertTrue(second.contains("collapses"));
    }

    @Test
    void scarecrowNeedsPositiveDurability() {
        assertThrows(IllegalArgumentException.class, () -> new Scarecrow(0));
    }

    @Test
    void stonePathPutsOutEveryBurnOnTheActorStandingOnIt() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 1);
        Location tile = map.at(0, 0);
        StonePath path = new StonePath();
        tile.setGround(path);
        TestFarmer farmer = new TestFarmer(10);
        farmer.addStatus(new Burning(5, 3));
        farmer.addStatus(new Burning(5, 2));
        map.addActor(farmer, tile);

        path.tick(tile);

        assertFalse(farmer.hasStatus(Burning.class));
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
