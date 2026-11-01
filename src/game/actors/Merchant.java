package game.actors;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actions.DoNothingAction;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.behaviours.Behaviour;
import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.BuyAction;
import game.actions.SellAction;
import game.behaviours.WanderBehaviour;
import game.capabilities.Sellable;
import game.grounds.crops.ParsnipCrop;
import game.grounds.crops.TomatoCrop;
import game.items.WardKit;
import game.weapons.Sword;

import java.util.Map;
import java.util.TreeMap;

/**
 * A Merchant that wanders around the map and allows the Farmer
 * to buy and sell items when adjacent.
 */
public class Merchant extends Actor {
    /** Merchant behaviours, ordered from highest to lowest priority. */
    protected final Map<Integer, Behaviour<Actor, Action>> behaviours = new TreeMap<>();

    /**
     * The constructor of the Actor class.
     */
    public Merchant() {
        super("Merchant", 'm', 100);
        this.behaviours.put(999, new WanderBehaviour());
    }

    /**
     * Selects an action for the Merchant to perform on the current turn.
     *
     * @param actions collection of possible Actions for this Actor
     * @param lastAction the Action this Actor took last turn
     * @param map the map containing the Actor
     * @param display the I/O object used to display game information
     * @return the Action to be performed, or null if no behaviour provides an action
     */
    @Override
    public Action playTurn(ActionList actions, Action lastAction, GameMap map, Display display) {
        if (!this.isConscious()) {
            this.unconscious(map);
            return new DoNothingAction();
        }
        for (Behaviour<Actor, Action> behaviour : behaviours.values()) {
            Action action = behaviour.operate(this, map.locationOf(this));
            if (action != null) {
                return action;
            }
        }
        return new DoNothingAction();
    }

    /**
     *
     * Returns the trading actions available to an adjacent actor.
     * Sellable items in the actor's inventory are offered for sale,
     * while the Merchant offers parsnip crops, tomato crops, swords, scarecrow kits
     * and lightning rod kits for purchase.
     *
     * @param actor the actor interacting with the Merchant
     * @param direction the direction of the Merchant from the actor
     * @param map the map containing the Merchant
     * @return the available buying and selling actions
     */
    @Override
    public ActionList allowableActions(Actor actor, String direction, GameMap map) {
        // when adjacent add trading action
        ActionList actions = new ActionList();
        if (!this.isConscious()) {
            return actions;
        }
        for (Item item : actor.getInventory().getItems()) {
            item.asCapability(Sellable.class)
                    .ifPresent(sellable -> actions.add(new SellAction(sellable, this)));
        }
        actions.add(new BuyAction(new ParsnipCrop(), this));
        actions.add(new BuyAction(new TomatoCrop(), this));
        actions.add(new BuyAction(new Sword(), this));
        actions.add(new BuyAction(WardKit.scarecrow(), this));
        actions.add(new BuyAction(WardKit.lightningRod(), this));
        return actions;
    }
}
