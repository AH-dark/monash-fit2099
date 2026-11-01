package game.actors;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actions.DoNothingAction;
import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.FlyAwayAction;
import game.actions.PeckCropAction;
import game.events.WardSurvey;
import game.grounds.Soil;
import game.grounds.crops.ParsnipCrop;
import game.grounds.wards.Scarecrow;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link Crow} and the raid behaviour that drives it: hunting the nearest
 * unprotected crop, eating it, leaving, and being shooed by the farmer.
 */
class CrowTest {

    @Test
    void deadCrowIsRemovedBeforeItCanRaidOrWander() throws Exception {
        GameMap map = TestMaps.dirtMap(2, 1);
        ParsnipCrop crop = new ParsnipCrop();
        map.at(1, 0).setGround(crop);
        Crow crow = new Crow(new WardSurvey(), new FixedRandom());
        map.addActor(crow, map.at(0, 0));
        crow.hurt(5);

        assertInstanceOf(DoNothingAction.class, turn(crow, map));

        assertFalse(map.contains(crow));
        assertFalse(map.at(0, 0).containsAnActor());
        assertSame(crop, map.at(1, 0).getGround());
    }

    private Action turn(Crow crow, GameMap map) {
        return crow.playTurn(new ActionList(), new DoNothingAction(), map, new Display());
    }

    @Test
    void crowStepsTowardsTheNearestUnprotectedCropThenEatsIt() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 1);
        Location crop = map.at(2, 0);
        crop.setGround(new ParsnipCrop());
        Crow crow = new Crow(new WardSurvey(), new FixedRandom());
        map.addActor(crow, map.at(0, 0));

        turn(crow, map).execute(crow, map);
        assertEquals(map.at(1, 0), map.locationOf(crow), "The crow moves one tile closer");

        turn(crow, map).execute(crow, map);
        assertEquals(crop, map.locationOf(crow), "The crow lands on the crop");

        Action peck = turn(crow, map);
        assertInstanceOf(PeckCropAction.class, peck);
        String result = peck.execute(crow, map);
        assertInstanceOf(Soil.class, crop.getGround(), "Only tilled soil is left");
        assertFalse(map.contains(crow), "The crow flies off with its meal");
        assertEquals("Crow (5/5) devours the Parsnip crop at (2, 0) on Test and flies off.", result);
    }

    @Test
    void crowIgnoresCropsAScarecrowProtects() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 1);
        map.at(4, 0).setGround(new ParsnipCrop());
        map.at(3, 0).setGround(new Scarecrow());
        // With no crop worth raiding, the crow falls back to wandering to its only free exit.
        Crow crow = new Crow(new WardSurvey(), new FixedRandom(0));
        map.addActor(crow, map.at(0, 0));

        turn(crow, map).execute(crow, map);

        assertEquals(map.at(1, 0), map.locationOf(crow), "The crow wanders instead of raiding");
        assertInstanceOf(ParsnipCrop.class, map.at(4, 0).getGround());
    }

    @Test
    void crowFliesAwayWhenItsStayIsOver() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 1);
        Crow crow = new Crow(new WardSurvey(), new FixedRandom());
        map.addActor(crow, map.at(0, 0));

        for (int i = 1; i < Crow.DEFAULT_STAY; i++) {
            assertFalse(turn(crow, map) instanceof FlyAwayAction, "The crow stays for its full visit");
        }
        Action last = turn(crow, map);

        assertEquals("Crow (5/5) flies away from the farm.", last.execute(crow, map));
        assertFalse(map.contains(crow));
    }

    @Test
    void onlyTheFarmerCanShooTheCrowAway() throws Exception {
        GameMap map = TestMaps.dirtMap(2, 1);
        Crow crow = new Crow(new WardSurvey(), new FixedRandom());
        Farmer farmer = new Farmer("Bob");
        map.addActor(crow, map.at(1, 0));
        map.addActor(farmer, map.at(0, 0));

        assertTrue(crow.allowableActions(new TestFarmer(10), "East", map).getUnmodifiableActionList().isEmpty(),
                "Other actors cannot shoo the crow");
        Action shoo = crow.allowableActions(farmer, "East", map).get(0);

        assertEquals("Farmer Bob shoos Crow (5/5) away from the farm.", shoo.execute(farmer, map));
        assertFalse(map.contains(crow));
    }
}
