package game.events;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.areas.AreaShape;
import game.areas.MapCells;
import game.areas.SquareArea;
import game.behaviours.PlantBehaviourResult;
import game.grounds.crops.Plant;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A beneficial night event that advances plants in a 3-by-3 patch by one stage.
 * Mature plants are left untouched; wards do not counter fairy magic.
 */
public class FairyBlessing extends FarmEvent {
    private final AreaShape area = new SquareArea(1);

    /**
     * Creates a blessing using the farm's ward survey and random source.
     *
     * @param wards the shared ward survey
     * @param random the source for choosing the centre plant
     */
    public FairyBlessing(WardSurvey wards, Random random) {
        super(EventKind.FAIRY_BLESSING, wards, random);
    }

    @Override
    public String forecast() {
        return "Fairies are approaching. They will bless a patch of young plants tonight.";
    }

    @Override
    protected List<Location> chooseTargets(GameMap map) {
        List<Location> candidates = new ArrayList<>();
        for (Location cell : MapCells.of(map)) {
            if (canGrowAt(cell)) {
                candidates.add(cell);
            }
        }
        if (candidates.isEmpty()) {
            return List.of();
        }

        Location centre = candidates.get(random.nextInt(candidates.size()));
        List<Location> targets = new ArrayList<>();
        for (Location cell : area.cells(centre)) {
            if (canGrowAt(cell)) {
                targets.add(cell);
            }
        }
        return targets;
    }

    private boolean canGrowAt(Location cell) {
        Plant plant = cell.getGroundAs(Plant.class);
        return plant != null && plant.canGrow();
    }

    @Override
    protected String strike(Location target) {
        Plant plant = target.getGroundAs(Plant.class);
        return "Fairy magic: " + plant.advanceGrowth(target)
                .flatMap(PlantBehaviourResult::immediateMessage).orElseThrow();
    }

    @Override
    protected String quietOutcome() {
        return "Fairies visit the farm, but no plants need another growth stage.";
    }
}
