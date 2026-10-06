package game.support;

import edu.monash.fit2099.engine.positions.Ground;
import game.capabilities.Chargeable;
import game.statuses.Charged;

/**
 * A plain test ground that is able to hold a charge.
 *
 * <p>It exists so the charging behaviour can be proven against the {@code Chargeable}
 * contract alone, without relying on {@code Puddle}. If the production code ever
 * started checking for a concrete ground type instead of the contract, the tests that
 * use this double would fail.
 */
public class ChargeableDirt extends Ground implements Chargeable {

    /**
     * Constructor.
     */
    public ChargeableDirt() {
        super('.', "Chargeable dirt");
    }

    /**
     * Charges this ground once, ignoring repeat charges.
     */
    @Override
    public void applyCharge() {
        if (!this.hasStatus(Charged.class)) {
            this.addStatus(new Charged());
        }
    }
}
