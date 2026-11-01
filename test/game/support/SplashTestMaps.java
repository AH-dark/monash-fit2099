package game.support;

import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.DefaultGroundCreator;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.World;
import game.grounds.Dirt;
import game.grounds.Rock;
import game.grounds.Soil;
import game.grounds.crops.StrawberryCrop;
import game.grounds.crops.TomatoCrop;

import java.util.Arrays;

/**
 * Builds small, self-contained maps for tests, so no test depends on the real game world.
 *
 * <p>Ground key: {@code .} Dirt, {@code ,} Soil, {@code O} Rock,
 * {@code S} Strawberry crop, {@code T} Tomato crop.</p>
 */
public final class SplashTestMaps {

    private SplashTestMaps() {
    }

    /**
     * Creates a map from rows of ground characters and registers it with a throwaway world,
     * which the engine needs before actors can be added.
     *
     * @param rows the map, one string per row
     * @return the new map
     */
    public static GameMap map(String... rows) {
        try {
            DefaultGroundCreator grounds = new DefaultGroundCreator();
            grounds.registerGround('.', Dirt::new);
            grounds.registerGround(',', Soil::new);
            grounds.registerGround('O', Rock::new);
            grounds.registerGround('S', StrawberryCrop::new);
            grounds.registerGround('T', TomatoCrop::new);
            GameMap map = new GameMap("Test", grounds, Arrays.asList(rows));
            new World(new Display()) { }.addGameMap(map);
            return map;
        } catch (Exception e) {
            throw new IllegalStateException("Could not build test map", e);
        }
    }
}
