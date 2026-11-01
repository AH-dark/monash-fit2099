package game.items.potions;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.FoodAbility;
import game.capabilities.Revivable;
import game.statuses.Revived;

import java.util.List;

/**
 * This potion turns rotten produce fresh again.
 * Every rotten produce item in the splash area is replaced with a fresh one of
 * the same kind, and every crop in the area becomes Revived for a while.
 */
public class RevivingPotion extends Potion {
    /** How many turns a splashed crop stays Revived. */
    public static final int REVIVED_TURNS = 10;

    /**
     * Constructor for a RevivingPotion.
     */
    public RevivingPotion() {
        super("Reviving Potion", '+');
    }

    /**
     * Determines whether this potion can be thrown at a tile.
     *
     * @param thrower the actor throwing the potion
     * @param tile the candidate target
     * @return true if the tile is a valid target
     */
    @Override
    protected boolean isValidTarget(Actor thrower, Location tile) {
        for (Location spot : splashArea(tile)) {
            if (spot.getGround().hasAbility(FoodAbility.CAN_ROT)) {
                return true;
            }
            for (Item item : spot.getItems()) {
                if (item.hasAbility(FoodAbility.IS_ROTTEN)
                        && item.asCapability(Revivable.class).isPresent()) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Applies this potion's specific effect on impact.
     *
     * @param target the impact tile
     * @param thrower the actor who threw the potion
     * @return a description of the effect
     */
    @Override
    protected String affect(Location target, Actor thrower) {
        int produce = 0;
        int crops = 0;
        for (Location tile : splashArea(target)) {
            for (Item item : List.copyOf(tile.getItems())) {
                if (!item.hasAbility(FoodAbility.IS_ROTTEN)) {
                    continue;
                }
                var revivable = item.asCapability(Revivable.class);
                if (revivable.isPresent()) {
                    tile.removeItem(item);
                    tile.addItem(revivable.get().revive());
                    produce++;
                }
            }
            if (tile.getGround().hasAbility(FoodAbility.CAN_ROT)) {
                Revived.applyTo(tile.getGround(), REVIVED_TURNS);
                crops++;
            }
        }
        return this + " shatters at " + target + ": "
                + produce + " rotten item(s) revived, "
                + crops + " crop(s) revived for "
                + REVIVED_TURNS + " turns.";
    }
}
