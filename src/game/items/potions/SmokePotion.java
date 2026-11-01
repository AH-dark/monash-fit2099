
package game.items.potions;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.ActorAbility;
import game.capabilities.EffectAbility;
import game.items.SmokeCloud;
import game.statuses.Blinded;

import java.util.List;

/**
 * A potion that bursts into a blinding cloud.
 *
 * <p>Hostile creatures in the splash area are blinded, while smoke clouds
 * remain on enterable tiles. Non-hostile actors are unaffected.</p>
 */
public class SmokePotion extends Potion {
    /** How many turns a blinded hostile creature stays blinded. */
    public static final int BLIND_TURNS = 3;
    /** How many turns a smoke cloud lingers on a tile. */
    public static final int CLOUD_TURNS = 2;

    /**
     * Creates a Smoke Potion.
     */
    public SmokePotion() {
        super("Smoke Potion", '!');
    }

    /**
     * Checks whether the target tile contains a hostile creature.
     *
     * @param thrower the actor throwing the potion
     * @param tile the candidate target tile
     * @return true if a hostile creature is on the tile
     */
    @Override
    protected boolean isValidTarget(Actor thrower, Location tile) {
        return tile.containsAnActor()
                && tile.getActor().hasAbility(ActorAbility.HOSTILE);
    }

    /**
     * Blinds hostile creatures in the splash area and places smoke clouds.
     *
     * @param target the tile where the potion lands
     * @param thrower the actor who threw the potion
     * @return a description of the resulting effects
     */
    @Override
    protected String affect(Location target, Actor thrower) {
        int blinded = 0;
        int clouds = 0;

        for (Location tile : splashArea(target)) {
            if (tile.containsAnActor()
                    && tile.getActor().hasAbility(ActorAbility.HOSTILE)) {
                Blinded.applyTo(tile.getActor(), BLIND_TURNS);
                blinded++;
            }

            if (placeCloud(tile, thrower)) {
                clouds++;
            }
        }

        return String.format(
                "%s shatters at %s: %d hostile creature(s) blinded, smoke covers %d tile(s).",
                this, target, blinded, clouds);
    }

    /**
     * Covers an enterable tile with fresh smoke. Any smoke already on the tile is
     * replaced, so a second Smoke Potion restarts the smoke's full duration.
     *
     * @param tile the tile to cover with smoke
     * @param thrower the actor throwing the potion
     * @return true if smoke was placed on the tile
     */
    private boolean placeCloud(Location tile, Actor thrower) {
        if (!tile.getGround().canActorEnter(thrower)) {
            return false;
        }

        for (Item item : List.copyOf(tile.getItems())) {
            if (item.hasAbility(EffectAbility.CAN_BLIND)) {
                tile.removeItem(item);
            }
        }

        tile.addItem(new SmokeCloud(CLOUD_TURNS));
        return true;
    }
}
