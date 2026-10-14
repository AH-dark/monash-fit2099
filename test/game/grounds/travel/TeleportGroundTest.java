package game.grounds.travel;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.support.RecordingTravelEffect;
import game.support.TestFarmer;
import game.support.TestMaps;
import game.travel.Destination;
import game.travel.FixedDestination;
import game.travel.TravelEffect;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests for {@link TeleportGround}, covering the underfoot rule and the isolation of its configuration.
 */
class TeleportGroundTest {

    /**
     * Minimal travel ground that lets the test reach the protected accessors.
     */
    private static class TestPortal extends TeleportGround {
        TestPortal(List<Destination> destinations, List<TravelEffect> effects) {
            super('^', "Test portal", destinations, effects, "steps");
        }

        List<Destination> configuredDestinations() {
            return destinations();
        }

        List<TravelEffect> configuredEffects() {
            return effects();
        }
    }

    @Test
    void nullDirectionIsTreatedAsTheGroundUnderfoot() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location tile = map.at(1, 1);
        map.addActor(farmer, tile);
        TestPortal portal = new TestPortal(List.of(new FixedDestination(map.at(2, 2))), List.of());

        assertEquals(1, portal.allowableActions(farmer, tile, null).size());
    }

    @Test
    void changingTheListsAfterConstructionDoesNotChangeTheJourneysOffered() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location tile = map.at(1, 1);
        map.addActor(farmer, tile);
        List<Destination> destinations = new ArrayList<>(List.of(new FixedDestination(map.at(2, 2))));
        List<TravelEffect> effects = new ArrayList<>(List.of(new RecordingTravelEffect()));
        TestPortal portal = new TestPortal(destinations, effects);

        destinations.add(new FixedDestination(map.at(0, 0)));
        effects.clear();

        assertEquals(1, portal.allowableActions(farmer, tile, "").size(),
                "Journeys added to the caller's list later are not offered");
        assertEquals(1, portal.configuredEffects().size(), "Effects cleared from the caller's list remain");
    }

    @Test
    void subclassesCannotAlterTheConfiguredJourneysOrEffects() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestPortal portal = new TestPortal(List.of(new FixedDestination(map.at(2, 2))),
                List.of(new RecordingTravelEffect()));

        assertThrows(UnsupportedOperationException.class,
                () -> portal.configuredDestinations().add(new FixedDestination(map.at(0, 0))));
        assertThrows(UnsupportedOperationException.class, () -> portal.configuredEffects().clear());
    }
}
