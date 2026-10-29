package game.items;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.ActorAbility;
import game.capabilities.EffectAbility;
import game.items.potions.SmokePotion;
import game.statuses.Blinded;

/**
 * Smoke left behind by a Smoke Potion.
 *
 * Each turn it blinds any hostile creature standing in it.
 * It disappears once its time runs out, and it cannot be picked up.
 */
public class SmokeCloud extends Item {
    private int remainingTurns;

    /**
     * Constructor for a Smoke Cloud Item.
     *
     * @param duration how many turns the smoke lasts
     */
    public SmokeCloud(int duration) {
        super("Smoke Cloud", '%');
        this.remainingTurns = duration;
        makeNonPortable();
        enableAbility(EffectAbility.CAN_BLIND);
    }

    /**
     * Blinds a hostile creature standing in the smoke, then counts down and removes
     * the smoke once its time is up.
     *
     * @param currentLocation the tile the smoke is on
     */
    @Override
    public void tick(Location currentLocation) {
        Actor occupant = currentLocation.getActor();
        if (occupant != null && occupant.hasAbility(ActorAbility.HOSTILE)) {
            Blinded.applyTo(occupant, SmokePotion.BLIND_TURNS);
        }

        remainingTurns--;
        if (remainingTurns <= 0) {
            currentLocation.removeItem(this);
        }
    }
}
