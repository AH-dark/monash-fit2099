package game.actions;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.support.RecordingTravelEffect;
import game.support.TestFarmer;
import game.support.TestMaps;
import game.travel.Destination;
import game.travel.FixedDestination;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link TeleportAction}, the single action shared by every way of
 * travelling. The failure cases matter most: the engine refuses to move an actor onto
 * an occupied tile, so an unguarded journey would crash the game.
 */
class TeleportActionTest {

    /**
     * A destination that never finds anywhere to go, standing in for a blocked map.
     */
    private static final Destination NOWHERE = new Destination() {
        @Override
        public Location resolve(Actor actor, Location origin) {
            return null;
        }

        @Override
        public String describe() {
            return "nowhere";
        }
    };

    @Test
    void teleportMovesTheActorToTheDestination() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        Location target = map.at(2, 2);

        new TeleportAction(new FixedDestination(target), "teleports").execute(farmer, map);

        assertSame(target, map.locationOf(farmer),
                "The actor ends up on the destination tile");
    }

    @Test
    void teleportCarriesTheActorToAnotherMap() throws Exception {
        List<GameMap> maps = TestMaps.linkedDirtMaps(3, 3);
        GameMap above = maps.get(0);
        GameMap below = maps.get(1);
        TestFarmer farmer = new TestFarmer(20);
        above.addActor(farmer, above.at(1, 1));
        Location target = below.at(0, 0);

        new TeleportAction(new FixedDestination(target), "climbs").execute(farmer, above);

        assertSame(target, below.locationOf(farmer),
                "The actor arrives on the other map");
        assertFalse(above.contains(farmer),
                "The actor is no longer on the map they left");
    }

    @Test
    void teleportAppliesItsEffectsAfterArrival() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location origin = map.at(1, 1);
        Location target = map.at(2, 2);
        map.addActor(farmer, origin);
        RecordingTravelEffect effect = new RecordingTravelEffect();

        new TeleportAction(new FixedDestination(target), List.of(effect), "teleports")
                .execute(farmer, map);

        assertTrue(effect.wasApplied(), "The effect runs once the journey succeeds");
        assertSame(origin, effect.recordedOrigin(), "The effect is told where the actor set off from");
        assertSame(target, effect.recordedDestination(), "The effect is told where the actor arrived");
    }

    @Test
    void teleportOntoAnOccupiedTileFailsAndSkipsItsEffects() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        TestFarmer bystander = new TestFarmer(20);
        Location origin = map.at(1, 1);
        Location target = map.at(2, 2);
        map.addActor(farmer, origin);
        map.addActor(bystander, target);
        RecordingTravelEffect effect = new RecordingTravelEffect();

        new TeleportAction(new FixedDestination(target), List.of(effect), "teleports")
                .execute(farmer, map);

        assertSame(origin, map.locationOf(farmer),
                "A blocked journey leaves the actor where they were");
        assertFalse(effect.wasApplied(),
                "A journey that never happened does not apply its effects");
    }

    @Test
    void teleportWithNowhereToGoFailsAndSkipsItsEffects() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location origin = map.at(1, 1);
        map.addActor(farmer, origin);
        RecordingTravelEffect effect = new RecordingTravelEffect();

        String result = new TeleportAction(NOWHERE, List.of(effect), "teleports")
                .execute(farmer, map);

        assertSame(origin, map.locationOf(farmer),
                "With nowhere to go the actor stays put");
        assertFalse(effect.wasApplied(),
                "With nowhere to go no effect is applied");
        assertTrue(result.contains("nowhere"),
                "The failure names the destination that could not be reached, but was: " + result);
    }

    @Test
    void menuDescriptionNamesTheActorAndTheDestination() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));

        String description = new TeleportAction(
                new FixedDestination(map.at(2, 2), "the deep mines"), "climbs")
                .menuDescription(farmer);

        assertEquals("Test Bob climbs to the deep mines", description,
                "The menu entry names the actor, the journey, and where it leads");
    }
}
