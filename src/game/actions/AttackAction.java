package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.weapons.Weapon;
import game.capabilities.AttackReactive;

/**
 * An action that allows an actor to attack another actor using a weapon.
 *
 * <p>After the weapon attack is performed, targets that support
 * {@link AttackReactive} are given an opportunity to react before
 * unconscious targets are removed from the map.
 */
public class AttackAction extends Action {

    private final Actor target;
    private final Weapon weapon;
    private final String direction;

    /**
     * Constructor.
     *
     * @param target the actor being attacked
     * @param weapon the weapon used for the attack
     * @param direction the direction of the target
     */
    public AttackAction(Actor target, Weapon weapon, String direction) {
        this.target = target;
        this.weapon = weapon;
        this.direction = direction;
    }

    /**
     * Performs the attack and then allows the target to react to being attacked.
     *
     * @param actor the actor performing the attack
     * @param map the map where the attack occurs
     * @return a description of the attack and its effects
     */
    @Override
    public String execute(Actor actor, GameMap map) {
        Location targetLocation = map.locationOf(this.target);

        StringBuilder result = new StringBuilder(
                this.weapon.attack(actor, this.target, map)
        );

        this.target.asCapability(AttackReactive.class).ifPresent(reaction -> {
            String reactionResult = reaction.reactToAttack(actor, map, targetLocation);

            if (reactionResult != null && !reactionResult.isBlank()) {
                result.append(System.lineSeparator()).append(reactionResult);
            }
        });

        if (!this.target.isConscious()) {
            result.append(System.lineSeparator())
                    .append(this.target.unconscious(actor, map));
        }

        return result.toString();
    }

    /**
     * Describes this attack action.
     *
     * @param actor the actor performing the attack
     * @return the action description
     */
    @Override
    public String menuDescription(Actor actor) {
        return actor + " attacks " + this.target
                + " to the " + this.direction
                + " with " + this.weapon;
    }
}
