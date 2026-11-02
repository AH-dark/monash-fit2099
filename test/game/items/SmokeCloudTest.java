package game.items;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actors.Farmer;
import game.actors.creatures.Slime;
import game.statuses.Blinded;
import game.support.SplashTestMaps;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * REQ3: the Smoke Cloud left behind by a Smoke Potion.
 */
class SmokeCloudTest {

    private GameMap map;
    private Location here;

    @BeforeEach
    void setUp() throws Exception {
        map = SplashTestMaps.map("...");
        here = map.at(1, 0);
    }

    @Test
    @DisplayName("A hostile creature standing in the smoke is blinded each tick")
    void blindsAHostileOccupant() throws Exception {
        Slime slime = new Slime();
        map.addActor(slime, here);
        SmokeCloud cloud = new SmokeCloud(2);
        here.addItem(cloud);

        cloud.tick(here);

        assertTrue(slime.hasStatus(Blinded.class));
    }

    @Test
    @DisplayName("The Farmer standing in the smoke is never blinded")
    void doesNotBlindTheFarmer() throws Exception {
        Farmer farmer = new Farmer("Bob");
        map.addActor(farmer, here);
        SmokeCloud cloud = new SmokeCloud(2);
        here.addItem(cloud);

        cloud.tick(here);

        assertFalse(farmer.hasStatus(Blinded.class));
    }

    @Test
    @DisplayName("Ticking an empty tile does nothing and does not throw")
    void tickingAnEmptyTileDoesNothing() {
        SmokeCloud cloud = new SmokeCloud(2);
        here.addItem(cloud);

        cloud.tick(here);

        assertTrue(here.getItems().contains(cloud));
    }

    @Test
    @DisplayName("The smoke disappears once its duration runs out, not before")
    void disappearsAfterItsDuration() {
        SmokeCloud cloud = new SmokeCloud(2);
        here.addItem(cloud);

        cloud.tick(here);
        assertTrue(here.getItems().contains(cloud));

        cloud.tick(here);
        assertFalse(here.getItems().contains(cloud));
    }
}
