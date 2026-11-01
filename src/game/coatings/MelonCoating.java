package game.coatings;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Exit;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;

/**
 * A coating that creates an explosion around the attack target.
 *
 * <p>The explosion deals 15 damage to every actor standing on a tile
 * adjacent to the target.
 */
public class MelonCoating implements Coating {

    private static final int EXPLOSION_DAMAGE = 15;

    /** Creates a coating that explodes around the attacked actor. */
    public MelonCoating() {
    }

    /**
     * Damages every actor standing adjacent to the target.
     *
     * @param attacker the actor performing the attack
     * @param target the actor targeted by the attack
     * @param map the map where the attack occurs
     * @return a description of the coating effect
     */
    @Override
    public String applyOnAttack(Actor attacker, Actor target, GameMap map) {
        Location targetLocation = map.locationOf(target);

        if (targetLocation == null) {
            return "";
        }

        for (Exit exit : targetLocation.getExits()) {
            Actor adjacentActor = exit.getDestination().getActor();

            if (adjacentActor != null) {
                adjacentActor.hurt(EXPLOSION_DAMAGE);

                if (!adjacentActor.isConscious()) {
                    adjacentActor.unconscious(map);
                }
            }
        }

        return "The melon coating explodes around " + target
                + ", dealing " + EXPLOSION_DAMAGE
                + " damage to adjacent actors.";
    }
}
