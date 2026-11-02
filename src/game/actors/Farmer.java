package game.actors;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actions.DoNothingAction;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.displays.Menu;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.statistics.BaseStatistic;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.actions.QuitAction;
import game.capabilities.ActorAbility;
import game.items.produce.RawMelon;
import game.items.tools.Hoe;
import game.items.tools.Pickaxe;
import game.items.tools.WateringCan;

/**
 * The player-controlled farmer in Stack Queue Valley.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class Farmer extends Actor {
    /**
     * Constructor.
     *
     * @param name the farmer's name
     */
    public Farmer(String name) {
        super("Farmer " + name, '@', 100);
        this.addNewStatistic(ActorStatistics.STAMINA, new BaseStatistic(20));
        this.addNewStatistic(ActorStatistics.MANA, new BaseStatistic(10000));
        this.getInventory().add(new Hoe());
        this.getInventory().add(new WateringCan());
        this.getInventory().add(new Pickaxe());
        this.getInventory().add(new RawMelon());
        this.getInventory().add(new RawMelon());
        this.enableAbility(ActorAbility.FARMER);
    }

    /**
     * Returns the farmer's display name.
     *
     * @return the farmer's name
     */
    @Override
    public String toString() {
        return this.name;
    }

    /**
     * Selects the farmer's action for the current turn.
     *
     * @param actions available actions for this turn
     * @param lastAction the action performed on the previous turn
     * @param map the map containing the farmer
     * @param display the display used for game output
     * @return the selected action
     */
    @Override
    public Action playTurn(ActionList actions, Action lastAction, GameMap map, Display display) {
        if (!this.isConscious()) {
            this.unconscious(map);
            return new DoNothingAction();
        }

        this.modifyStatistic(ActorStatistics.STAMINA, StatisticOperations.INCREASE, 1);
        display.println(this.toString());
        display.println("HP: " + this.getStatistic(ActorStatistics.HEALTH));
        display.println("SP: " + this.getStatistic(ActorStatistics.STAMINA));
        display.println("Coins: " + this.getStatistic(ActorStatistics.MANA));


        StringBuilder inventory = new StringBuilder("Inventory: [");
        for (Item item : this.getInventory().getItems()) {
            inventory.append(item).append(", ");
        }
        inventory.append(']');
        display.println(inventory.toString());

        if (lastAction.getNextAction() != null) {
            return lastAction.getNextAction();
        }

        actions.add(new QuitAction());
        Menu menu = new Menu(actions);
        return menu.showMenu(this, display);
    }
}
