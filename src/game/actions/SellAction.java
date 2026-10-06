package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.actors.Merchant;
import game.capabilities.Sellable;

/**
 * An action that allows a farmer to sell a sellable item to a merchant.
 */
public class SellAction extends Action {
    private final Sellable sellable;
    private final Merchant merchant;

    /**
     * Constructor for a SellAction Class.
     * @param sellable the item to be sold.
     * @param merchant the merchant to sell to
     */
    public SellAction(Sellable sellable, Merchant merchant) {
        this.sellable = sellable;
        this.merchant = merchant;
    }

    /**
     * Sells the item to the merchant and increases the farmer's coins by its selling price,
     * up to the farmer's maximum coin limit.
     *
     * @param actor The actor performing the action.
     * @param map   The map the actor is on.
     * @return a description of the selling outcome
     */
    @Override
    public String execute(Actor actor, GameMap map) {
        int price = sellable.getSellingPrice();
        actor.modifyStatistic(
                ActorStatistics.MANA,
                StatisticOperations.INCREASE,
                price
        );
        actor.getInventory().remove((Item) sellable);
        merchant.getInventory().add((Item) sellable);

        return sellable.sell(actor, map.locationOf(merchant));
    }

    /**
     * Describes the selling action in the action menu.
     *
     * @param actor The actor performing the action.
     * @return a description describing the selling action.
     */
    @Override
    public String menuDescription(Actor actor) {
        return "The farmer sells " + sellable + " to the Merchant.";
    }
}
