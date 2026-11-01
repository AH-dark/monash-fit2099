package game.capabilities;

import edu.monash.fit2099.engine.items.Item;

/**
 * Identifies an item that knows how to replace itself with a fresh copy once it
 * has gone rotten, without the reviver needing to know its concrete type.
 *
 * <p>Every rotten produce type that should respond to a Reviving Potion implements
 * this capability, so new rotten produce can support revival without changing the
 * potion itself.
 */
public interface Revivable {

    /**
     * Creates a fresh replacement for this item.
     *
     * @return a new item of the same kind, no longer rotten
     */
    Item revive();
}
