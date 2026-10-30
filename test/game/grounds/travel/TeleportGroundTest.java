package game.grounds.travel;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.support.TestFarmer;
import game.support.TestMaps;
import game.travel.Destination;
import game.travel.FixedDestination;
import game.travel.TravelEffect;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Tests for {@link TeleportGround}, covering the underfoot rule.
 */
class TeleportGroundTest {

    @Test
    void nullDirectionIsTreatedAsTheGroundUnderfoot() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location tile = map.at(1, 1);
        map.addActor(farmer, tile);
        TestPortal portal = new TestPortal(List.of(new FixedDestination(map.at(2, 2))), List.of());
        tile.setGround(portal);

        portal.allowableActions(farmer, tile, null).get(0).execute(farmer, map);

        assertSame(map.at(2, 2), map.locationOf(farmer));
    }

    /**
     * Minimal travel ground for exercising the shared underfoot rule.
     */
    private static class TestPortal extends TeleportGround {
        TestPortal(List<Destination> destinations, List<TravelEffect> effects) {
            super('^', "Test portal", destinations, effects, "steps");
        }
    }
}
