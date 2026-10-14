package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.actors.Merchant;
import game.capabilities.Buyable;
import game.capabilities.TradeResult;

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
     * Buys the item from the merchant if the actor can afford its full price, then
     * deducts the coins actually charged by the purchase.
     *
     * @param actor The actor performing the action.
     * @param map   The map the actor is on.
     * @return a description of the buying outcome
     */
    @Override
    public String execute(Actor actor, GameMap map) {
        if (actor.getStatistic(ActorStatistics.MANA) < buyable.getCost()) {
            return "The farmer does not have sufficient coins to buy " + buyable;
        }
        TradeResult result = buyable.buy(actor, map.locationOf(merchant));
        actor.modifyStatistic(ActorStatistics.MANA, StatisticOperations.DECREASE, result.coins());
        return result.message();
    }

    /**
     * Describes the buying action in the action menu.
     *
     * @param actor The actor performing the action.
     * @return a description describing the buying action.
     */
    @Override
    public String menuDescription(Actor actor)
    {
        return "The farmer buys " + buyable + " from the Merchant.";
    }
}