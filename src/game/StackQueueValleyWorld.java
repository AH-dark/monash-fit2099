package game;

import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.DefaultGroundCreator;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.World;
import game.actors.Chicken;
import game.actors.Cow;
import game.actors.Farmer;
import game.actors.Merchant;
import game.grounds.Dirt;
import game.grounds.Puddle;
import game.grounds.Soil;
import game.grounds.crops.*;
import game.grounds.facilities.DryingRack;
import game.grounds.facilities.PreservesJar;

import java.util.Arrays;
import java.util.List;

/**
 * Configures the Stack Queue Valley world, map, and starting actors.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class StackQueueValleyWorld extends World {

    /**
     * Constructor.
     *
     * @param display the Display that will display this World.
     */
    public StackQueueValleyWorld(Display display) {
        super(display);
    }

    /**
     * Creates the farm map and places the facilities, animals, and player.
     *
     * @throws Exception if the world cannot be initialised
     */
    public void initialise() throws Exception {
        DefaultGroundCreator groundCreator = new DefaultGroundCreator();
        groundCreator.registerGround('.', Dirt::new);
        groundCreator.registerGround(',', Soil::new);
        groundCreator.registerGround('~', Puddle::new);
        groundCreator.registerGround('P', ParsnipCrop::new);
        groundCreator.registerGround('T', TomatoCrop::new);
        groundCreator.registerGround('J', PreservesJar::new);
        groundCreator.registerGround('R', DryingRack::new);
        groundCreator.registerGround('S', StrawberryCrop::new);
        groundCreator.registerGround('M', MelonCrop::new);
        groundCreator.registerGround('C', CauliflowerCrop::new);



        List<String> farm = Arrays.asList(

                "..P....T..",
                "..C.S.....",
                ".M.....P..",
                "...T......",
                // Both facilities are adjacent to the operating tile at (1,4).
                "J.R.......",
                ".P........",
                ".......T.."
        );

        GameMap farmMap = new GameMap("Stack Queue Valley", groundCreator, farm);
        this.addGameMap(farmMap);
        farmMap.addActor(new Merchant(), farmMap.at(8, 5));
        // Place one Chicken and one Cow on distinct free Dirt tiles.
        farmMap.addActor(new Chicken(), farmMap.at(4, 4));
        farmMap.addActor(new Cow(), farmMap.at(6, 2));

        Farmer farmer = new Farmer("Bob");
        this.addPlayer(farmer, farmMap.at(0, 1));
    }
}
