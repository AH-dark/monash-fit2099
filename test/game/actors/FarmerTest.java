package game.actors;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actions.DoNothingAction;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.actions.QuitAction;
import game.capabilities.ActorAbility;
import game.capabilities.ToolAbility;
import game.items.produce.Egg;
import game.items.tools.Hoe;
import game.items.tools.Pickaxe;
import game.items.tools.WateringCan;
import game.support.ScriptedMenuDisplay;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Farmer}, covering its starting kit and how it plays a turn.
 */
class FarmerTest {

    @Test
    void farmerStartsWithPickaxe() {
        Farmer farmer = new Farmer("Bob");

        assertTrue(farmer.hasAbility(ToolAbility.CAN_BREAK),
                "The farmer starts carrying a pickaxe");
    }

    @Test
    void farmerKeepsAssignmentOneTools() {
        Farmer farmer = new Farmer("Bob");

        assertTrue(farmer.hasAbility(ToolAbility.CAN_TILL),
                "The farmer still starts carrying a hoe");
        assertTrue(farmer.hasAbility(ToolAbility.CAN_WATER),
                "The farmer still starts carrying a watering can");
    }

    @Test
    void farmerStartsWithFullStatsExactlyThreeToolsAndTheFarmerRole() {
        Farmer farmer = new Farmer("Bob");

        assertEquals("Farmer Bob", farmer.toString());
        assertEquals(100, farmer.getStatistic(ActorStatistics.HEALTH));
        assertEquals(20, farmer.getStatistic(ActorStatistics.STAMINA));
        assertEquals(20, farmer.getMaximumStatistic(ActorStatistics.STAMINA));
        assertEquals(10000, farmer.getStatistic(ActorStatistics.MANA));
        assertTrue(farmer.hasAbility(ActorAbility.FARMER));
        assertFalse(farmer.hasAbility(ActorAbility.HOSTILE));
        List<Item> items = farmer.getInventory().getItems();
        assertEquals(3, items.size());
        assertEquals(1, items.stream().filter(item -> item instanceof Hoe).count());
        assertEquals(1, items.stream().filter(item -> item instanceof WateringCan).count());
        assertEquals(1, items.stream().filter(item -> item instanceof Pickaxe).count());
    }

    @Test
    void eachTurnRestoresOneStaminaAndReportsTheFarmersStatus() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Farmer farmer = new Farmer("Bob");
        map.addActor(farmer, map.at(1, 1));
        farmer.modifyStatistic(ActorStatistics.STAMINA, StatisticOperations.DECREASE, 5);
        farmer.hurt(30);
        farmer.modifyStatistic(ActorStatistics.MANA, StatisticOperations.DECREASE, 250);
        Egg egg = new Egg();
        farmer.getInventory().add(egg);
        ScriptedMenuDisplay display = new ScriptedMenuDisplay("leaves the valley");

        farmer.playTurn(new ActionList(), new DoNothingAction(), map, display);

        assertEquals(16, farmer.getStatistic(ActorStatistics.STAMINA));
        List<String> lines = display.lines();
        assertTrue(lines.contains("Farmer Bob"));
        assertTrue(lines.contains("HP: 70"));
        assertTrue(lines.contains("SP: 16"));
        assertTrue(lines.contains("Coins: 9750"));
        String inventory = lines.stream().filter(line -> line.startsWith("Inventory:")).findFirst().orElseThrow();
        for (Item item : farmer.getInventory().getItems()) {
            assertTrue(inventory.contains(item.toString()), "Inventory line lists " + item);
        }
    }

    @Test
    void staminaRegenerationNeverExceedsTheMaximum() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Farmer farmer = new Farmer("Bob");
        map.addActor(farmer, map.at(1, 1));

        farmer.playTurn(new ActionList(), new DoNothingAction(), map,
                new ScriptedMenuDisplay("leaves the valley"));

        assertEquals(20, farmer.getStatistic(ActorStatistics.STAMINA));
    }

    @Test
    void menuOffersTheEngineActionsPlusAQuitOptionAndReturnsTheChosenOne() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Farmer farmer = new Farmer("Bob");
        map.addActor(farmer, map.at(1, 1));
        DoNothingAction wait = new DoNothingAction();
        ActionList actions = new ActionList();
        actions.add(wait);
        ScriptedMenuDisplay display = new ScriptedMenuDisplay(wait.menuDescription(farmer));

        Action chosen = farmer.playTurn(actions, new DoNothingAction(), map, display);

        assertSame(wait, chosen);
        List<String> options = display.lastMenuOptions();
        assertEquals(2, options.size());
        assertTrue(options.stream().anyMatch(option -> option.contains("Farmer Bob")
                && option.contains("leaves the valley")));
    }

    @Test
    void choosingQuitFromTheMenuReturnsAQuitAction() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Farmer farmer = new Farmer("Bob");
        map.addActor(farmer, map.at(1, 1));

        Action chosen = farmer.playTurn(new ActionList(), new DoNothingAction(), map,
                new ScriptedMenuDisplay("leaves the valley"));

        assertInstanceOf(QuitAction.class, chosen);
    }

    @Test
    void aPendingFollowUpActionIsReturnedWithoutShowingTheMenu() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Farmer farmer = new Farmer("Bob");
        map.addActor(farmer, map.at(1, 1));
        DoNothingAction followUp = new DoNothingAction();
        Action previous = new DoNothingAction() {
            @Override
            public Action getNextAction() {
                return followUp;
            }
        };
        ScriptedMenuDisplay display = new ScriptedMenuDisplay();

        Action chosen = farmer.playTurn(new ActionList(), previous, map, display);

        assertSame(followUp, chosen);
        assertTrue(display.lastMenuOptions().isEmpty(), "No menu is shown for a follow-up action");
        assertTrue(display.lines().contains("SP: 20"), "Status is still reported");
    }

    @Test
    void unconsciousFarmerIsRemovedAndDoesNothingWithoutPromptingOrRegenerating() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Farmer farmer = new Farmer("Bob");
        map.addActor(farmer, map.at(1, 1));
        farmer.modifyStatistic(ActorStatistics.STAMINA, StatisticOperations.DECREASE, 5);
        farmer.hurt(100);
        ScriptedMenuDisplay display = new ScriptedMenuDisplay();

        Action chosen = farmer.playTurn(new ActionList(), new DoNothingAction(), map, display);

        assertInstanceOf(DoNothingAction.class, chosen);
        assertFalse(map.contains(farmer));
        assertFalse(map.at(1, 1).containsAnActor());
        assertEquals(15, farmer.getStatistic(ActorStatistics.STAMINA));
        assertTrue(display.lines().isEmpty());
    }
}
