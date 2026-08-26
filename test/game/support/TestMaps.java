package game.support;

import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.DefaultGroundCreator;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.World;
import game.grounds.Dirt;
import game.grounds.Puddle;
import game.grounds.Soil;

import java.util.Arrays;
import java.util.List;

/**
 * Shared helpers for building a small farm map in unit tests.
 */
public final class TestMaps {
    private TestMaps() {
    }

    /**
     * Builds a rectangular all-dirt map of the given size.
     *
     * @param width the map width
     * @param height the map height
     * @return a ready-to-use game map backed entirely by dirt
     * @throws Exception when the engine fails to build the map
     */
    public static GameMap dirtMap(int width, int height) throws Exception {
        DefaultGroundCreator groundCreator = new DefaultGroundCreator();
        groundCreator.registerGround('.', Dirt::new);
        groundCreator.registerGround(',', Soil::new);
        groundCreator.registerGround('~', Puddle::new);

        StringBuilder row = new StringBuilder();
        for (int x = 0; x < width; x++) {
            row.append('.');
        }
        List<String> lines = new java.util.ArrayList<>();
        for (int y = 0; y < height; y++) {
            lines.add(row.toString());
        }
        GameMap map = new GameMap("Test", groundCreator, lines);
        // Adding the map to a World wires its actorLocations, exactly as production does.
        World world = new World(new Display()) {
        };
        world.addGameMap(map);
        return map;
    }
}
