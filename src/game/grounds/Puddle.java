package game.grounds;

import edu.monash.fit2099.engine.positions.Ground;
import game.capabilities.Chargeable;
import game.capabilities.GroundAbility;
import game.statuses.Charged;

/**
 * A class that represents a puddle.
 *
 * <p>A puddle is the one ground in the current game able to hold an electrical
 * charge, which is why it implements {@link Chargeable}. Charging is an addition on
 * top of the original puddle rather than a change to it: the no-argument constructor
 * is untouched, so everything that simply creates puddles carries on working.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 *
 */
public class Puddle extends Ground implements Chargeable {

    /**
     * The character shown once the puddle is holding a charge.
     */
    public static final char CHARGED_DISPLAY_CHAR = '!';

    /**
     * Constructor.
     */
    public Puddle() {
        super('~', "Puddle");
        this.enableAbility(GroundAbility.EVAPORATES);
    }

    /**
     * Charges this puddle, unless it is already charged.
     *
     * <p>The guard keeps a second charge from stacking a second shock on top of the
     * first, so a puddle beside two copper nodes is no more dangerous than one beside
     * a single node.
     */
    @Override
    public void applyCharge() {
        if (!this.hasStatus(Charged.class)) {
            this.addStatus(new Charged());
        }
    }

    /**
     * Draws the puddle, showing whether it is currently holding a charge.
     *
     * @return the charged character while charged, the ordinary one otherwise
     */
    @Override
    public char getDisplayChar() {
        return this.hasStatus(Charged.class) ? CHARGED_DISPLAY_CHAR : super.getDisplayChar();
    }
}
