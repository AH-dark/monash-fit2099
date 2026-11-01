package game.items;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.events.WardSurvey;
import game.grounds.Dirt;
import game.grounds.Puddle;
import game.grounds.Weed;
import game.items.potions.SmokePotion;
import game.statuses.Burning;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link Fire}, covering the burn it applies, its refusal to be picked up,
 * and the way it burns itself out.
 */
class FireTest {

    @Test
    void fireCannotBePickedUp() throws Exception {
        TestFarmer farmer = new TestFarmer(20);

        assertNull(new Fire(2, 5, 3).getPickUpAction(farmer),
                "Fire is not something an actor can carry away");
    }

    @Test
    void fireBurnsWhoeverIsStandingOnIt() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location tile = map.at(1, 1);
        map.addActor(farmer, tile);
        tile.addItem(new Fire(2, 5, 3));

        tile.tick();

        assertTrue(farmer.hasStatus(Burning.class),
                "Standing in fire sets the actor burning");
    }

    @Test
    void standingInFireRenewsTheBurnRatherThanStackingIt() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Location tile = map.at(1, 1);
        map.addActor(farmer, tile);
        tile.addItem(new Fire(5, 5, 3));

        tile.tick();
        tile.tick();
        tile.tick();

        assertEquals(1, farmer.statusesOf(Burning.class).size(),
                "A fire renews one burn instead of piling several on top of each other");
    }

    @Test
    void fireGoesOutOnceItsLifespanIsSpent() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location tile = map.at(1, 1);
        tile.addItem(new Fire(2, 5, 3));

        tile.tick();
        assertFalse(tile.getItems().isEmpty(), "The fire is still burning after one turn");

        tile.tick();
        assertTrue(tile.getItems().isEmpty(), "The fire goes out once its lifespan is spent");
    }

    @Test
    void fireBurnsNobodyWhenTheTileIsEmpty() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location tile = map.at(1, 1);
        tile.addItem(new Fire(3, 5, 3));

        tile.tick();

        assertEquals(1, tile.getItems().size(),
                "An empty burning tile simply keeps burning");
    }

    @Test
    void fireIgnitesAdjacentFlammableGroundLeavingExactlyOneFireBehind() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 1);
        Location fireTile = map.at(0, 0);
        Location weedTile = map.at(1, 0);
        weedTile.setGround(new Weed(new WardSurvey(), new Random()));
        fireTile.addItem(new Fire(3, 5, 3));

        fireTile.tick();

        assertInstanceOf(Dirt.class, weedTile.getGround(),
                "An ordinary fire ignites adjacent weed, the same as a lightning-started one");
        long fireCount = weedTile.getItems().stream().filter(item -> item instanceof Fire).count();
        assertEquals(1, fireCount, "Igniting the weed leaves exactly one fire, never a duplicate");
    }

    @Test
    void fireBurnsTheWeedOnItsOwnTileWithoutDuplicatingItself() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 1);
        Location weedTile = map.at(1, 0);
        weedTile.setGround(new Weed(new WardSurvey(), new Random()));
        Fire fire = new Fire(3, 5, 3);
        weedTile.addItem(fire);

        weedTile.tick();

        assertInstanceOf(Dirt.class, weedTile.getGround(),
                "The fire burns the weed underneath it, not only weeds beside it");
        long fireCount = weedTile.getItems().stream().filter(item -> item instanceof Fire).count();
        assertEquals(1, fireCount,
                "The weed's ignition must not stack a second fire on the tile the first fire is already on");
    }

    @Test
    void remainingLifespanCountsDownOncePerTurnToZero() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Location tile = map.at(1, 1);
        Fire fire = new Fire(2, 5, 3);
        tile.addItem(fire);

        tile.tick();
        assertEquals(1, fire.remainingLifespan(), "One turn of a two turn fire remains");

        tile.tick();
        assertEquals(0, fire.remainingLifespan(), "A spent fire reports no turns left");
        assertFalse(tile.getItems().contains(fire));
    }

    @Test
    void potionPutsOutTheFireAndLeavesAPuddleNoMatterTheGround() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 1);
        Location dirtTile = map.at(0, 0);
        Fire fire = Fire.wildfire();
        dirtTile.addItem(fire);

        fire.onSplash(new SmokePotion(), dirtTile);

        assertFalse(dirtTile.getItems().contains(fire));
        assertInstanceOf(Puddle.class, dirtTile.getGround());
    }

    @Test
    void potionPutsOutTheFireAndLeavesAPuddleEvenOnUnwaterableGround() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 1);
        Location tile = map.at(0, 0);
        tile.setGround(new game.grounds.Rock());
        Fire fire = Fire.wildfire();
        tile.addItem(fire);

        fire.onSplash(new SmokePotion(), tile);

        assertFalse(tile.getItems().contains(fire), "The fire is put out regardless of the ground beneath it");
        assertInstanceOf(Puddle.class, tile.getGround(),
                "The ground always becomes a Puddle, even when it is not Waterable");
    }
}
