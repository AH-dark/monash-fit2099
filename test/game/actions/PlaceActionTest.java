package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.statistics.BaseStatistic;
import game.actors.Merchant;
import game.grounds.crops.ParsnipCrop;
import game.grounds.wards.LightningRod;
import game.grounds.wards.Scarecrow;
import game.grounds.wards.StonePath;
import game.items.WardKit;
import game.items.minerals.Stone;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for placing structures: ward kits bought from the merchant and stones from
 * the mines become wards on neighbouring bare ground.
 */
class PlaceActionTest {

    @Test
    void ownerWhoHasLeftTheMapCannotOfferPlacementActions() throws Exception {
        GameMap map = TestMaps.dirtMap(2, 1);
        TestFarmer farmer = new TestFarmer(10);
        WardKit kit = WardKit.scarecrow();
        farmer.getInventory().add(kit);
        map.addActor(farmer, map.at(0, 0));
        map.removeActor(farmer);

        assertEquals(0, PlaceAction.around(kit, farmer, map).size());
        assertTrue(farmer.getInventory().getItems().contains(kit));
        assertInstanceOf(game.grounds.Dirt.class, map.at(1, 0).getGround());
    }

    @Test
    void placeActionsAreOfferedOnlyForNeighbouringBareGround() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 1);
        TestFarmer farmer = new TestFarmer(10);
        WardKit kit = WardKit.scarecrow();
        farmer.getInventory().add(kit);
        map.addActor(farmer, map.at(1, 0));
        map.at(0, 0).setGround(new ParsnipCrop());

        ActionList actions = kit.allowableActions(farmer, map);

        assertEquals(1, actions.size(), "The crop to the west is not bare, only the east tile is");
        assertTrue(actions.get(0).menuDescription(farmer).endsWith("to the East"));
    }

    @Test
    void placingAKitBuildsItsWardAndUsesUpTheKit() throws Exception {
        GameMap map = TestMaps.dirtMap(2, 1);
        TestFarmer farmer = new TestFarmer(10);
        WardKit kit = WardKit.lightningRod();
        farmer.getInventory().add(kit);
        map.addActor(farmer, map.at(0, 0));

        kit.allowableActions(farmer, map).get(0).execute(farmer, map);

        assertInstanceOf(LightningRod.class, map.at(1, 0).getGround());
        assertFalse(farmer.getInventory().getItems().contains(kit));
    }

    @Test
    void stoneFromTheMinesIsLaidAsAStonePath() throws Exception {
        GameMap map = TestMaps.dirtMap(2, 1);
        TestFarmer farmer = new TestFarmer(10);
        Stone stone = new Stone();
        farmer.getInventory().add(stone);
        map.addActor(farmer, map.at(0, 0));

        String result = stone.allowableActions(farmer, map).get(0).execute(farmer, map);

        assertInstanceOf(StonePath.class, map.at(1, 0).getGround());
        assertTrue(farmer.getInventory().getItems().isEmpty());
        assertEquals("Test Bob sets up a Stone path at (1, 0) on Test.", result);
    }

    @Test
    void placingFailsIfTheTileStoppedBeingBare() throws Exception {
        GameMap map = TestMaps.dirtMap(2, 1);
        TestFarmer farmer = new TestFarmer(10);
        WardKit kit = WardKit.scarecrow();
        farmer.getInventory().add(kit);
        map.addActor(farmer, map.at(0, 0));
        Action place = kit.allowableActions(farmer, map).get(0);
        map.at(1, 0).setGround(new Scarecrow());

        place.execute(farmer, map);

        assertTrue(farmer.getInventory().getItems().contains(kit), "The kit is kept when nothing is built");
    }

    @Test
    void merchantSellsKitsThatArriveInTheBuyersInventory() throws Exception {
        GameMap map = TestMaps.dirtMap(2, 1);
        TestFarmer farmer = new TestFarmer(10);
        farmer.addNewStatistic(ActorStatistics.MANA, new BaseStatistic(WardKit.SCARECROW_COST));
        Merchant merchant = new Merchant();
        map.addActor(farmer, map.at(0, 0));
        map.addActor(merchant, map.at(1, 0));

        new BuyAction(WardKit.scarecrow(), merchant).execute(farmer, map);

        assertEquals(0, farmer.getStatistic(ActorStatistics.MANA));
        assertEquals("Scarecrow kit", farmer.getInventory().getItems().get(0).toString());
    }
}
