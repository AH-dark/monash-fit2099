package game.actions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.grounds.Soil;

import java.util.Objects;

/**
 * A bird eats the crop it is standing on, leaving only tilled soil behind, and
 * flies off with its meal.
 */
public class PeckCropAction extends Action {
    private final Location crop;

    /**
     * Creates an action to eat the crop on a tile.
     *
     * @param crop the tile of the crop to eat
     */
    public PeckCropAction(Location crop) {
        this.crop = Objects.requireNonNull(crop);
    }

    @Override
    public String execute(Actor actor, GameMap map) {
        Ground eaten = crop.getGround();
        crop.setGround(new Soil());
        map.removeActor(actor);
        return actor + " devours the " + eaten + " at " + crop + " and flies off.";
    }

    @Override
    public String menuDescription(Actor actor) {
        return actor + " pecks at the " + crop.getGround();
    }
}
