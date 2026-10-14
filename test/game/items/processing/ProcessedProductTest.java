package game.items.processing;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.actions.ConsumeAction;
import game.items.produce.RawMelon;
import game.items.produce.RawParsnip;
import game.items.produce.RawStrawberry;
import game.items.produce.RawTomato;
import game.statuses.Healing;
import game.statuses.Rotting;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests eating dried and preserved produce, which layers effects over the raw produce.
 */
class ProcessedProductTest {

    private static TestFarmer tiredHurtFarmer(GameMap map) throws Exception {
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        farmer.hurt(10);
        farmer.modifyStatistic(ActorStatistics.STAMINA, StatisticOperations.DECREASE, 5);
        return farmer;
    }

    private static String eat(TestFarmer farmer, GameMap map, ProcessedProduct product) {
        farmer.getInventory().add(product);
        ActionList actions = product.allowableActions(farmer, map);
        assertEquals(1, actions.size());
        ConsumeAction consume = assertInstanceOf(ConsumeAction.class, actions.get(0));
        String result = consume.execute(farmer, map);
        assertFalse(farmer.getInventory().getItems().contains(product));
        return result;
    }

    @Test
    void driedParsnipHealsOneAndRestoresTwoStamina() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = tiredHurtFarmer(map);

        String result = eat(farmer, map, new DriedProduct(new RawParsnip()));

        assertEquals(91, farmer.getStatistic(ActorStatistics.HEALTH));
        assertEquals(17, farmer.getStatistic(ActorStatistics.STAMINA));
        assertTrue(result.contains("Parsnip"));
    }

    @Test
    void driedProduceCannotPushStaminaAboveItsMaximum() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));

        eat(farmer, map, new DriedProduct(new RawParsnip()));

        assertEquals(20, farmer.getStatistic(ActorStatistics.STAMINA));
    }

    @Test
    void preservedTomatoRaisesMaxHealthByTwoWithoutTouchingStamina() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = tiredHurtFarmer(map);

        eat(farmer, map, new PreservedProduct(new RawTomato()));

        assertEquals(102, farmer.getMaximumStatistic(ActorStatistics.HEALTH));
        assertEquals(102, farmer.getStatistic(ActorStatistics.HEALTH));
        assertEquals(15, farmer.getStatistic(ActorStatistics.STAMINA));
    }

    @Test
    void driedMelonKeepsTheMelonMaxHealthBonus() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = tiredHurtFarmer(map);

        eat(farmer, map, new DriedProduct(new RawMelon()));

        assertEquals(110, farmer.getMaximumStatistic(ActorStatistics.HEALTH));
        assertEquals(17, farmer.getStatistic(ActorStatistics.STAMINA));
    }

    @Test
    void dryingARottenStrawberryDoesNotStopItRotting() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = tiredHurtFarmer(map);

        eat(farmer, map, new DriedProduct(new RawStrawberry(true)));

        assertTrue(farmer.hasStatus(Rotting.class));
        assertFalse(farmer.hasStatus(Healing.class));
        assertEquals(17, farmer.getStatistic(ActorStatistics.STAMINA));
    }

    @Test
    void preservedFreshStrawberryStillHealsOverTime() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = tiredHurtFarmer(map);

        eat(farmer, map, new PreservedProduct(new RawStrawberry(false)));

        assertTrue(farmer.hasStatus(Healing.class));
        assertFalse(farmer.hasStatus(Rotting.class));
        assertEquals(91, farmer.getStatistic(ActorStatistics.HEALTH));
    }

    @Test
    void namesAndDisplayCharactersComeFromTheWrappedProduce() {
        ProcessedProduct dried = new DriedProduct(new RawStrawberry(true));
        ProcessedProduct layered = new PreservedProduct(new DriedProduct(new RawTomato()));

        assertEquals("Dried Rotten Strawberry", dried.toString());
        assertEquals('s', dried.getDisplayChar());
        assertEquals("Preserved Dried Tomato", layered.toString());
        assertEquals('o', layered.getDisplayChar());
    }

    @Test
    void layeredProduceAppliesEveryLayerOnce() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = tiredHurtFarmer(map);

        eat(farmer, map, new DriedProduct(new PreservedProduct(new RawParsnip())));

        assertEquals(92, farmer.getStatistic(ActorStatistics.HEALTH));
        assertEquals(17, farmer.getStatistic(ActorStatistics.STAMINA));
    }
}
