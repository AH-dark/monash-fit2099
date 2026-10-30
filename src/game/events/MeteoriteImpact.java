package game.events;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.areas.AreaShape;
import game.areas.MapCells;
import game.areas.SquareArea;
import game.grounds.Dirt;
import game.grounds.Meteorite;
import game.grounds.crops.Crop;

import java.util.List;
import java.util.Random;

/**
 * A meteorite crashes onto a random patch of bare dirt.
 *
 * <p>The blast flattens the crops around the crater and throws the actors next to
 * it one tile further away; anyone with nowhere to land is slammed instead. The
 * meteorite stays lodged in the crater until someone breaks it open.
 */
public class MeteoriteImpact extends FarmEvent {
    /**
     * The damage dealt to an actor the shockwave cannot throw.
     */
    public static final int SLAM_DAMAGE = 10;

    private final AreaShape blast = new SquareArea(1);

    /**
     * Creates a meteorite impact.
     *
     * @param wards finds the wards that protect a tile
     * @param random chooses where the meteorite lands and what is inside it
     */
    public MeteoriteImpact(WardSurvey wards, Random random) {
        super(EventKind.METEORITE, wards, random);
    }

    @Override
    public String forecast() {
        return "Strange lights streak across the evening sky. Something may fall tonight.";
    }

    /**
     * Aims at one random patch of bare dirt with nobody on it.
     *
     * @param map the map the meteorite falls on
     * @return the crater tile
     */
    @Override
    protected List<Location> chooseTargets(GameMap map) {
        return pickAtRandom(MapCells.bareGround(map), 1);
    }

    /**
     * Flattens crops and pushes back actors around the crater, then lodges the
     * meteorite in it.
     *
     * @param crater the tile the meteorite lands on
     * @return a description of the impact
     */
    @Override
    protected String strike(Location crater) {
        StringBuilder report = new StringBuilder("A meteorite crashes down at ").append(crater).append('.');
        for (Location cell : blast.cells(crater)) {
            if (cell == crater) {
                continue;
            }
            Crop crop = cell.getGroundAs(Crop.class);
            if (crop != null) {
                cell.setGround(new Dirt());
                report.append(" The ").append(crop).append(" at ").append(cell).append(" is flattened.");
            }
            Actor actor = cell.getActor();
            if (actor != null) {
                report.append(' ').append(knockBack(actor, crater, cell));
            }
        }
        crater.setGround(new Meteorite(random));
        return report.toString();
    }

    @Override
    protected String quietOutcome() {
        return "A meteorite streaks overhead and vanishes beyond the hills.";
    }

    /**
     * Throws an actor one more tile away from the crater, or hurts them if that tile
     * is off the map or cannot be entered.
     */
    private String knockBack(Actor actor, Location crater, Location from) {
        GameMap map = from.map();
        int landingX = 2 * from.x() - crater.x();
        int landingY = 2 * from.y() - crater.y();
        if (map.getXRange().contains(landingX) && map.getYRange().contains(landingY)) {
            Location landing = map.at(landingX, landingY);
            if (landing.canActorEnter(actor)) {
                map.moveActor(actor, landing);
                return "The shockwave throws " + actor + " back to " + landing + ".";
            }
        }
        actor.hurt(SLAM_DAMAGE);
        return "The shockwave slams " + actor + " for " + SLAM_DAMAGE + " damage.";
    }
}
