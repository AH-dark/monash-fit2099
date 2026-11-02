package game.behaviours;

import edu.monash.fit2099.engine.positions.GameMap;
import game.actors.Crow;
import game.events.WardSurvey;
import game.grounds.crops.ParsnipCrop;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RaidCropBehaviourTest {
    @Test
    void occupiedApproachPreventsRaidingUntilThePathClears() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 1);
        ParsnipCrop crop = new ParsnipCrop();
        map.at(2, 0).setGround(crop);
        Crow crow = new Crow(new WardSurvey(), new FixedRandom());
        TestFarmer blocker = new TestFarmer(10);
        map.addActor(crow, map.at(0, 0));
        map.addActor(blocker, map.at(1, 0));
        RaidCropBehaviour behaviour = new RaidCropBehaviour(new WardSurvey());

        assertNull(behaviour.operate(crow, map.locationOf(crow)));
        assertSame(map.at(0, 0), map.locationOf(crow));
        assertSame(blocker, map.at(1, 0).getActor());
        assertSame(crop, map.at(2, 0).getGround());

        map.removeActor(blocker);
        var approach = behaviour.operate(crow, map.locationOf(crow));
        assertNotNull(approach);
        approach.execute(crow, map);

        assertSame(map.at(1, 0), map.locationOf(crow));
        assertSame(crop, map.at(2, 0).getGround());
    }
}
