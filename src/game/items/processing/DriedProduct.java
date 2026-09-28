package game.items.processing;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.items.produce.Product;

/**
 * A processing layer that dries the product, energising the actor.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class DriedProduct extends ProcessedProduct {
    /**
     * Constructor.
     *
     * @param preceding the product this layer wraps
     */
    public DriedProduct(Product preceding) {
        super(preceding);
    }

    /**
     * Returns the display modifier for this processing layer.
     *
     * @return the dried modifier
     */
    @Override
    protected String modifier() {
        return "Dried";
    }

    /**
     * Restores stamina and appends this layer's consumption text.
     *
     * @param actor the actor consuming the product
     * @param precedingText the text returned by the preceding product
     * @return the combined consumption text
     */
    @Override
    protected String applyLayerEffect(Actor actor, String precedingText) {
        actor.modifyStatistic(ActorStatistics.STAMINA, StatisticOperations.INCREASE, 2);
        return precedingText + " It is chewy and energising.";
    }
}
