package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.actors.Merchant;
import game.capabilities.Buyable;

/**
 * An action that allows a farmer to buy a buyable item from a merchant.
 */
public class BuyAction extends Action {
    private final Buyable buyable;
    private final Merchant merchant;

    /**
     * Constructor for a BuyAction Class.
     *
     * @param buyable  the item to be bought.
     * @param merchant the merchant to buy from
     */
    public BuyAction(Buyable buyable, Merchant merchant) {
        this.buyable = buyable;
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
        int cost = buyable.getCost();
        Location merchantLocation = map.locationOf(merchant);

        if (actor.getStatistic(ActorStatistics.MANA) >= cost) {
            actor.modifyStatistic(
                    ActorStatistics.MANA,
                    StatisticOperations.DECREASE,
                    cost
            );

            return buyable.buy(actor, merchantLocation);
        }

        return "The farmer does not have sufficient coins to buy " + buyable;
    }
    /**
     * Describes the selling action in the action menu.
     *
     * @param actor The actor performing the action.
     * @return a description describing the selling action.
     */
    @Override
    public String menuDescription(Actor actor) {
        return "The farmer buys " + buyable + " from the Merchant.";
    }
}