package game;

import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.DefaultGroundCreator;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.World;
import game.actors.Farmer;
import game.grounds.Dirt;
import game.grounds.Puddle;
import game.grounds.Soil;
import game.grounds.crops.ParsnipCrop;
import game.grounds.crops.TomatoCrop;

import java.util.Arrays;
import java.util.List;

public class StackQueueValleyWorld extends World {

    /**
     * Constructor.
     *
     * @param display the Display that will display this World.
     */
    public StackQueueValleyWorld(Display display) {
        super(display);
    }

    public void initialise() throws Exception {
        DefaultGroundCreator groundCreator = new DefaultGroundCreator();
        groundCreator.registerGround('.', Dirt::new);
        groundCreator.registerGround(',', Soil::new);
        groundCreator.registerGround('~', Puddle::new);
        groundCreator.registerGround('P', ParsnipCrop::new);
        groundCreator.registerGround('T', TomatoCrop::new);

        List<String> farm = Arrays.asList(
                "..P....T..",
                "..........",
                ".......P..",
                "...T......",
                "..........",
                ".P........",
                ".......T.."
        );

        GameMap farmMap = new GameMap("Stack Queue Valley", groundCreator, farm);
        this.addGameMap(farmMap);

        Farmer farmer = new Farmer("Bob");
        this.addPlayer(farmer, farmMap.at(0, 1));
    }
}
