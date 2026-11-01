package game.items.potions;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actors.Farmer;
import game.capabilities.FoodAbility;
import game.items.produce.RawStrawberry;
import game.statuses.Revived;
import game.support.SplashTestMaps;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * REQ3: the Reviving Potion and the Revived status it puts on crops.
 */
class RevivingPotionTest {

    private GameMap map;
    private Farmer farmer;

    @BeforeEach
    void setUp() throws Exception {
        map = SplashTestMaps.map(
                "........",
                "..S..T..",
                "........",
                "........");
        farmer = new Farmer("Bob");
        map.addActor(farmer, map.at(0, 3));
    }

    @ParameterizedTest(name = "rotten strawberry at ({0},{1}) revived = {2}")
    @DisplayName("Rotten produce inside the 3x3 splash is replaced with a fresh one; outside it is untouched")
    @CsvSource({
            "2, 1, true",    // typical: on the impact tile
            "3, 2, true",    // boundary: diagonal corner of the splash area
            "5, 1, false"    // outside the splash: untouched
    })
    void revivesOnlyInsideTheSplash(int x, int y, boolean revived) {
        Location spot = map.at(x, y);
        RawStrawberry strawberry = new RawStrawberry(true);
        spot.addItem(strawberry);

        new RevivingPotion().splash(map.at(2, 1), farmer);

        boolean stillRotten = spot.getItems().stream()
                .anyMatch(item -> item.hasAbility(FoodAbility.IS_ROTTEN));
        boolean nowFresh = spot.getItems().stream()
                .anyMatch(item -> item.toString().equals("Strawberry"));
        assertEquals(!revived, stillRotten);
        assertEquals(revived, nowFresh);
        assertEquals(!revived, spot.getItems().contains(strawberry));
    }

    @Test
    @DisplayName("Only crops whose produce can rot are Revived")
    void onlyRottableCropsAreRevived() {
        new RevivingPotion().splash(map.at(2, 1), farmer);
        new RevivingPotion().splash(map.at(5, 1), farmer);

        assertTrue(map.at(2, 1).getGround().hasStatus(Revived.class));    // strawberry crop
        assertFalse(map.at(5, 1).getGround().hasStatus(Revived.class));   // tomato crop never rots
    }

    @Test
    @DisplayName("Splashing an already-Revived crop refreshes it instead of stacking a second status")
    void revivingAnAlreadyRevivedCropRefreshesIt() {
        Location crop = map.at(2, 1);
        new RevivingPotion().splash(crop, farmer);

        for (int i = 0; i < 5; i++) {
            crop.getGround().tickStatuses(crop);
        }
        new RevivingPotion().splash(crop, farmer);

        assertEquals(1, crop.getGround().statusesOf(Revived.class).size());
        for (int i = 0; i < 9; i++) {
            crop.getGround().tickStatuses(crop);
        }
        assertTrue(crop.getGround().hasStatus(Revived.class));
    }

    @ParameterizedTest(name = "after {0} turn(s), still revived = {1}")
    @DisplayName("Revived lasts exactly 10 turns")
    @CsvSource({
            "1, true",
            "9, true",     // boundary: last turn it is active
            "10, false"    // expired
    })
    void revivedWearsOffAfterTenTurns(int turns, boolean stillRevived) {
        Location crop = map.at(2, 1);
        new RevivingPotion().splash(crop, farmer);

        for (int i = 0; i < turns; i++) {
            crop.getGround().tickStatuses(crop);
        }

        assertEquals(stillRevived, crop.getGround().hasStatus(Revived.class));
    }

    @Test
    @DisplayName("With nothing to revive in range, no throw is offered")
    void noTargetMeansNoThrow() throws Exception {
        GameMap empty = SplashTestMaps.map("....", "....");
        Farmer bob = new Farmer("Bob");
        empty.addActor(bob, empty.at(0, 0));
        RevivingPotion potion = new RevivingPotion();
        bob.getInventory().add(potion);

        assertEquals(0, potion.allowableActions(bob, empty).getUnmodifiableActionList().size());
    }

    @Test
    void revivesNewProduceThroughItsCapabilityWithoutKnowingItsType() {
        class NewProduce extends edu.monash.fit2099.engine.items.Item
                implements game.capabilities.Revivable {
            NewProduce(boolean rotten) {
                super(rotten ? "Rotten Pear" : "Pear", 'p');
                if (rotten) enableAbility(FoodAbility.IS_ROTTEN);
            }

            @Override
            public edu.monash.fit2099.engine.items.Item revive() {
                return new NewProduce(false);
            }
        }
        Location tile = map.at(2, 1);
        NewProduce rotten = new NewProduce(true);
        tile.addItem(rotten);

        new RevivingPotion().splash(tile, farmer);

        assertFalse(tile.getItems().contains(rotten));
        assertEquals(1, tile.getItems().stream().filter(item -> item.toString().equals("Pear")).count());
        assertFalse(tile.getItems().stream().anyMatch(item -> item.hasAbility(FoodAbility.IS_ROTTEN)));
    }

    @Test
    @DisplayName("A crop that can rot makes a bare tile a valid throw target")
    void rottableCropMakesABareTileAValidTarget() {
        RevivingPotion potion = new RevivingPotion();

        assertTrue(potion.isValidTarget(farmer, map.at(2, 1)));
    }

    @Test
    @DisplayName("Rotten revivable produce makes a crop-free tile a valid throw target")
    void rottenProduceMakesACropFreeTileAValidTarget() {
        Location tile = map.at(2, 2);
        tile.addItem(new RawStrawberry(true));
        RevivingPotion potion = new RevivingPotion();

        assertTrue(potion.isValidTarget(farmer, tile));
    }

    @Test
    @DisplayName("Rotten produce without a way to revive it does not make a tile a valid target")
    void nonRevivableRottenProduceIsNotAValidTarget() {
        edu.monash.fit2099.engine.items.Item rotten =
                new edu.monash.fit2099.engine.items.Item("Rotten Root", 'r') { };
        rotten.enableAbility(FoodAbility.IS_ROTTEN);
        Location tile = map.at(7, 3);
        tile.addItem(rotten);
        RevivingPotion potion = new RevivingPotion();

        assertFalse(potion.isValidTarget(farmer, tile));
        assertTrue(tile.getItems().contains(rotten));
    }

    @Test
    @DisplayName("A splash leaves fresh produce in place while reviving the rotten one")
    void freshProduceSurvivesASplashAlongsideRottenProduce() {
        Location tile = map.at(2, 1);
        RawStrawberry fresh = new RawStrawberry(false);
        RawStrawberry rotten = new RawStrawberry(true);
        tile.addItem(fresh);
        tile.addItem(rotten);

        String result = new RevivingPotion().splash(tile, farmer);

        assertTrue(tile.getItems().contains(fresh));
        assertFalse(tile.getItems().contains(rotten));
        assertEquals(2, tile.getItems().stream()
                .filter(item -> item.toString().equals("Strawberry")).count());
        assertTrue(result.contains("1 rotten item(s) revived"));
    }
}
