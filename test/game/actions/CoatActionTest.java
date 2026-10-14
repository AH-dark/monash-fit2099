package game.actions;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import game.capabilities.Coatable;
import game.capabilities.CoatingSource;
import game.coatings.Coating;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link CoatAction}.
 */
class CoatActionTest {

    @Test
    void coatActionAppliesProvidedCoating() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);

        TestCoating coating = new TestCoating();
        TestCoatable coatable = new TestCoatable();
        TestCoatingSource source = new TestCoatingSource(coating);

        new CoatAction(
                coatable,
                source
        ).execute(farmer, map);

        assertSame(
                coating,
                coatable.appliedCoating
        );
    }

    @Test
    void coatActionNotifiesSourceAfterApplication() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);

        TestCoating coating = new TestCoating();
        TestCoatable coatable = new TestCoatable();
        TestCoatingSource source = new TestCoatingSource(coating);

        new CoatAction(
                coatable,
                source
        ).execute(farmer, map);

        assertTrue(source.applicationHandled);
    }

    @Test
    void menuEntryNamesTheActorTheCoatedObjectAndTheSourceWithoutApplyingAnything() {
        TestFarmer farmer = new TestFarmer(20);
        TestCoatable coatable = new TestCoatable();
        TestCoatingSource source = new TestCoatingSource(new TestCoating());

        String entry = new CoatAction(coatable, source).menuDescription(farmer);

        assertTrue(entry.contains(farmer.toString()) && entry.contains("test weapon")
                && entry.contains("test source"), "Menu entry names all three parties, but was: " + entry);
        assertNull(coatable.appliedCoating, "Listing the action in the menu does not coat anything");
        assertFalse(source.applicationHandled);
    }

    /**
     * Minimal coating used to verify the coating action.
     */
    private static class TestCoating implements Coating {

        @Override
        public String applyOnAttack(Actor attacker, Actor target, GameMap map) {
            return "";
        }
    }

    /**
     * Minimal coatable object used to record the applied coating.
     */
    private static class TestCoatable implements Coatable {

        private Coating appliedCoating;

        @Override
        public void applyCoating(Coating coating) {
            this.appliedCoating = coating;
        }

        @Override
        public String toString() {
            return "test weapon";
        }
    }

    /**
     * Minimal coating source used to verify coating provision and notification.
     */
    private static class TestCoatingSource implements CoatingSource {

        private final Coating coating;
        private boolean applicationHandled;

        TestCoatingSource(Coating coating) {
            this.coating = coating;
        }

        @Override
        public Coating provideCoating() {
            return this.coating;
        }

        @Override
        public void onCoatingApplied(Actor actor, GameMap map) {
            this.applicationHandled = true;
        }

        @Override
        public String toString() {
            return "test source";
        }
    }
}