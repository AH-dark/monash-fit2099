package game.items.produce;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actors.animals.Chicken;
import game.grounds.facilities.CookingStation;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for Egg when used in cooking
 * Verifies Egg applies its ingredient effect correctly
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-10-31
 */
class EggCookingTest {

    /**
     * Verifies Egg hatches a Chicken when the random value is below 25
     *
     * @throws Exception if test fails
     */
    @Test
    void eggHatchesWhenCook() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        TestFarmer farmer = new TestFarmer(20);
        CookingStation cookingStation = new CookingStation();
        map.addActor(farmer, map.at(1, 1));
        map.at(2, 2).setGround(cookingStation);
        Egg egg = new Egg(new FixedRandom(24, 0));
        egg.applyIngredientEffect(map.at(2, 2));
        int chickens = 0;
        for (Location location : map.at(2, 2).getNearbyLocations(1)) {
            if (location.containsAnActor() && Chicken.class.isInstance(location.getActor())) {
                chickens++;
            }
        }
        assertEquals(1, chickens);
    }

    /**
     * Verifies that Egg does not hatch when cook with 25 random value
     *
     * @throws Exception if test fails
     */
    @Test
    void eggDoesNotHatchWhenCook() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        TestFarmer farmer = new TestFarmer(20);
        CookingStation cookingStation = new CookingStation();
        map.addActor(farmer, map.at(1, 1));
        map.at(2, 2).setGround(cookingStation);
        Egg egg = new Egg(new FixedRandom(25, 0));
        egg.applyIngredientEffect(map.at(2, 2));
        int chickens = 0;
        for (Location location : map.at(2, 2).getNearbyLocations(1)) {
            if (location.containsAnActor() && Chicken.class.isInstance(location.getActor())) {
                chickens++;
            }
        }
        assertEquals(0, chickens);
    }

    /**
     * Verifies that Egg does not hatch when there are no empty locations
     *
     * @throws Exception if test fails
     */
    @Test
    void eggDoesNotHatchWithNoEmptyTile() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        Location cookingStation = map.at(2, 2);
        cookingStation.setGround(new CookingStation());
        for (Location location : cookingStation.getNearbyLocations(1)) {
            map.addActor(new TestFarmer(20), location);
        }
        Egg egg = new Egg(new FixedRandom(24));
        egg.applyIngredientEffect(cookingStation);
        int chickens = 0;
        for (Location chickenLocation : cookingStation.getNearbyLocations(1)) {
            if (chickenLocation.containsAnActor() && Chicken.class.isInstance(chickenLocation.getActor())) {
                chickens++;
            }
        }
        assertEquals(0, chickens);
    }
}
