package game.grounds.facilities;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.ProcessAction;
import game.items.processing.DriedProduct;
import game.items.processing.PreservedProduct;
import game.items.produce.RawParsnip;
import game.items.produce.RawTomato;
import game.items.tools.Hoe;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the drying rack and preserves jar through the actions they offer.
 */
class ProcessingFacilityTest {

    private static TestFarmer farmerBeside(GameMap map, ProcessingFacility facility) throws Exception {
        map.at(1, 1).setGround(facility);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 1));
        return farmer;
    }

    @Test
    void facilitiesCannotBeWalkedOnto() throws Exception {
        for (ProcessingFacility facility : List.of(new DryingRack(), new PreservesJar())) {
            GameMap map = TestMaps.dirtMap(3, 3);
            TestFarmer farmer = farmerBeside(map, facility);

            assertFalse(map.at(1, 1).canActorEnter(farmer), facility.toString());
        }
    }

    @Test
    void offersOneProcessActionPerCarriedProductAndIgnoresOtherItems() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        DryingRack rack = new DryingRack();
        TestFarmer farmer = farmerBeside(map, rack);
        RawParsnip parsnip = new RawParsnip();
        RawTomato tomato = new RawTomato();
        farmer.getInventory().add(parsnip);
        farmer.getInventory().add(new Hoe());
        farmer.getInventory().add(tomato);

        ActionList actions = rack.allowableActions(farmer, map.at(1, 1), "East");

        assertEquals(2, actions.size());
        assertTrue(actions.getUnmodifiableActionList().stream().allMatch(ProcessAction.class::isInstance));
        assertTrue(actions.get(0).menuDescription(farmer).contains("Parsnip"));
        assertTrue(actions.get(1).menuDescription(farmer).contains("Tomato"));
    }

    @Test
    void offersNothingWhenFarmerCarriesNoProduce() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        PreservesJar jar = new PreservesJar();
        TestFarmer farmer = farmerBeside(map, jar);
        farmer.getInventory().add(new Hoe());

        assertEquals(0, jar.allowableActions(farmer, map.at(1, 1), "East").size());
    }

    @Test
    void offersNothingWithoutADirection() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        DryingRack rack = new DryingRack();
        TestFarmer farmer = farmerBeside(map, rack);
        farmer.getInventory().add(new RawParsnip());

        assertEquals(0, rack.allowableActions(farmer, map.at(1, 1), "").size());
    }

    @Test
    void dryingRackTurnsTheCarriedProductIntoADriedOne() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        DryingRack rack = new DryingRack();
        TestFarmer farmer = farmerBeside(map, rack);
        RawParsnip parsnip = new RawParsnip();
        farmer.getInventory().add(parsnip);

        rack.allowableActions(farmer, map.at(1, 1), "East").get(0).execute(farmer, map);

        List<Item> items = farmer.getInventory().getItems();
        assertEquals(1, items.size());
        assertInstanceOf(DriedProduct.class, items.get(0));
        assertEquals("Dried Parsnip", items.get(0).toString());
        assertEquals(parsnip.getDisplayChar(), items.get(0).getDisplayChar());
        assertFalse(items.contains(parsnip));
    }

    @Test
    void preservesJarTurnsTheCarriedProductIntoAPreservedOne() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        PreservesJar jar = new PreservesJar();
        TestFarmer farmer = farmerBeside(map, jar);
        RawTomato tomato = new RawTomato();
        farmer.getInventory().add(tomato);

        jar.allowableActions(farmer, map.at(1, 1), "East").get(0).execute(farmer, map);

        List<Item> items = farmer.getInventory().getItems();
        assertEquals(1, items.size());
        assertInstanceOf(PreservedProduct.class, items.get(0));
        assertEquals("Preserved Tomato", items.get(0).toString());
    }

    @Test
    void processedProduceCanBeProcessedAgainAtAnotherFacility() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        DryingRack rack = new DryingRack();
        TestFarmer farmer = farmerBeside(map, rack);
        PreservesJar jar = new PreservesJar();
        map.at(0, 0).setGround(jar);
        farmer.getInventory().add(new RawParsnip());

        rack.allowableActions(farmer, map.at(1, 1), "East").get(0).execute(farmer, map);
        Action preserve = jar.allowableActions(farmer, map.at(0, 0), "North").get(0);
        preserve.execute(farmer, map);

        List<Item> items = farmer.getInventory().getItems();
        assertEquals(1, items.size());
        assertEquals("Preserved Dried Parsnip", items.get(0).toString());
        farmer.hurt(10);
        farmer.modifyStatistic(ActorStatistics.STAMINA,
                edu.monash.fit2099.engine.statistics.StatisticOperations.DECREASE, 5);
        items.get(0).allowableActions(farmer, map).get(0).execute(farmer, map);
        // parsnip heals 1, drying restores 2 stamina, preserving heals 1
        assertEquals(92, farmer.getStatistic(ActorStatistics.HEALTH));
        assertEquals(17, farmer.getStatistic(ActorStatistics.STAMINA));
        assertTrue(farmer.getInventory().getItems().isEmpty());
    }
}
