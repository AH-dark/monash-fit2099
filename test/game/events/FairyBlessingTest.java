package game.events;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.grounds.Soil;
import game.grounds.crops.*;
import game.grounds.wards.LightningRod;
import game.grounds.wards.Scarecrow;
import game.grounds.wards.StonePath;
import game.support.FixedRandom;
import game.support.TestMaps;
import game.time.DayPhase;
import game.time.FarmClock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class FairyBlessingTest {
    private static Stream<Arguments> growthStages() {
        return Stream.of(
                Arguments.of(new StrawberrySeedling(new FixedRandom()), StrawberrySprout.class),
                Arguments.of(new StrawberrySprout(new FixedRandom()), StrawberryCrop.class),
                Arguments.of(new CauliflowerSprout(new FixedRandom()), CauliflowerCrop.class),
                Arguments.of(new MelonSprout(new FixedRandom()), MelonCrop.class));
    }

    @ParameterizedTest
    @MethodSource("growthStages")
    void blessingAdvancesExactlyOneStageWithoutAgeOrChanceChecks(
            Plant original, Class<? extends Plant> expected) throws Exception {
        GameMap farm = TestMaps.dirtMap(3, 3);
        Location target = farm.at(1, 1);
        target.setGround(original);

        new FairyBlessing(new WardSurvey(), new FixedRandom(0)).unfold(farm);

        Plant grown = assertInstanceOf(expected, target.getGround());
        assertEquals(0, grown.getAge());
        assertEquals(0, original.getAge());
        target.tick();
        assertEquals(1, grown.getAge());
    }

    @Test
    void blessingCoversOnlyTheThreeByThreePatchIncludingDiagonals() throws Exception {
        GameMap farm = TestMaps.dirtMap(5, 5);
        Location centre = farm.at(2, 2);
        Location diagonal = farm.at(3, 3);
        Location outside = farm.at(4, 2);
        centre.setGround(new StrawberrySeedling(new FixedRandom()));
        diagonal.setGround(new CauliflowerSprout(new FixedRandom()));
        MelonSprout untouched = new MelonSprout(new FixedRandom());
        outside.setGround(untouched);
        Soil soil = new Soil();
        farm.at(1, 2).setGround(soil);
        StrawberryCrop mature = new StrawberryCrop(new FixedRandom());
        farm.at(2, 3).setGround(mature);
        mature.tick(farm.at(2, 3));

        new FairyBlessing(new WardSurvey(), new FixedRandom(0)).unfold(farm);

        assertInstanceOf(StrawberrySprout.class, centre.getGround());
        assertInstanceOf(CauliflowerCrop.class, diagonal.getGround());
        assertSame(untouched, outside.getGround());
        assertSame(soil, farm.at(1, 2).getGround());
        assertSame(mature, farm.at(2, 3).getGround());
        assertEquals(1, mature.getAge());
        for (int x : farm.getXRange()) {
            for (int y : farm.getYRange()) {
                assertTrue(farm.at(x, y).getItems().isEmpty(), "Blessings must not produce items");
            }
        }
    }

    @Test
    void blessingClipsThePatchAtMapEdges() throws Exception {
        GameMap farm = TestMaps.dirtMap(3, 3);
        farm.at(0, 0).setGround(new MelonSprout(new FixedRandom()));
        farm.at(1, 1).setGround(new StrawberrySeedling(new FixedRandom()));
        CauliflowerSprout outside = new CauliflowerSprout(new FixedRandom());
        farm.at(2, 0).setGround(outside);

        new FairyBlessing(new WardSurvey(), new FixedRandom(0)).unfold(farm);

        assertInstanceOf(MelonCrop.class, farm.at(0, 0).getGround());
        assertInstanceOf(StrawberrySprout.class, farm.at(1, 1).getGround());
        assertSame(outside, farm.at(2, 0).getGround());
    }

    @Test
    void wardsNeitherBlockBlessingsNorConsumeTheirEffects() throws Exception {
        GameMap farm = TestMaps.dirtMap(3, 3);
        farm.at(1, 1).setGround(new MelonSprout(new FixedRandom()));
        Scarecrow scarecrow = new Scarecrow(1);
        LightningRod rod = new LightningRod();
        StonePath path = new StonePath();
        farm.at(0, 1).setGround(scarecrow);
        farm.at(1, 0).setGround(rod);
        farm.at(2, 1).setGround(path);

        new FairyBlessing(new WardSurvey(), new FixedRandom(0)).unfold(farm);

        assertInstanceOf(MelonCrop.class, farm.at(1, 1).getGround());
        assertSame(scarecrow, farm.at(0, 1).getGround());
        assertSame(rod, farm.at(1, 0).getGround());
        assertSame(path, farm.at(2, 1).getGround());
        assertTrue(farm.at(1, 0).getItems().isEmpty());
        scarecrow.intercept(EventKind.CROWS, farm.at(0, 1), farm.at(1, 1));
        scarecrow.wear(farm.at(0, 1));
        assertInstanceOf(game.grounds.Dirt.class, farm.at(0, 1).getGround(),
                "The scarecrow must retain its full durability until an actual crow raid");
    }

    @Test
    void matureOnlyFarmStaysUnchangedWithoutDrawingATarget() throws Exception {
        GameMap farm = TestMaps.dirtMap(1, 1);
        StrawberryCrop mature = new StrawberryCrop(new FixedRandom());
        farm.at(0, 0).setGround(mature);
        mature.tick(farm.at(0, 0));

        new FairyBlessing(new WardSurvey(), new FixedRandom()).unfold(farm);

        assertSame(mature, farm.at(0, 0).getGround());
        assertEquals(1, mature.getAge());
        assertTrue(farm.at(0, 0).getItems().isEmpty());
    }

    @Test
    void forecastDoesNotGrowPlantsAndNightUsesCurrentPlantsOnTheFarmOnly() throws Exception {
        List<GameMap> maps = TestMaps.linkedDirtMaps(2, 2);
        GameMap farm = maps.get(0);
        GameMap mines = maps.get(1);
        StrawberrySeedling original = new StrawberrySeedling(new FixedRandom());
        farm.at(0, 0).setGround(original);
        MelonSprout minePlant = new MelonSprout(new FixedRandom());
        mines.at(0, 0).setGround(minePlant);
        FarmEventScheduler scheduler = new FarmEventScheduler(farm,
                List.of(new FairyBlessing(new WardSurvey(), new FixedRandom(0))),
                new FixedRandom(0, 0));

        scheduler.onPhaseStart(DayPhase.DUSK, FarmClock.standard());
        assertSame(original, farm.at(0, 0).getGround());

        CauliflowerSprout replacement = new CauliflowerSprout(new FixedRandom());
        farm.at(0, 0).setGround(replacement);
        scheduler.onPhaseStart(DayPhase.NIGHT, FarmClock.standard());
        Plant grown = assertInstanceOf(CauliflowerCrop.class, farm.at(0, 0).getGround());
        assertEquals(0, grown.getAge());
        assertSame(minePlant, mines.at(0, 0).getGround());

        StrawberrySeedling later = new StrawberrySeedling(new FixedRandom());
        farm.at(0, 0).setGround(later);
        scheduler.onPhaseStart(DayPhase.NIGHT, FarmClock.standard());
        assertSame(later, farm.at(0, 0).getGround(), "A forecast may unfold only once");
    }

    @Test
    void losingTheLastYoungPlantAfterForecastLeavesTheFarmUnchanged() throws Exception {
        GameMap farm = TestMaps.dirtMap(1, 1);
        farm.at(0, 0).setGround(new MelonSprout(new FixedRandom()));
        FarmEventScheduler scheduler = new FarmEventScheduler(farm,
                List.of(new FairyBlessing(new WardSurvey(), new FixedRandom())),
                new FixedRandom(0, 0));
        scheduler.onPhaseStart(DayPhase.DUSK, FarmClock.standard());
        Soil replacement = new Soil();
        farm.at(0, 0).setGround(replacement);

        scheduler.onPhaseStart(DayPhase.NIGHT, FarmClock.standard());

        assertSame(replacement, farm.at(0, 0).getGround());
        assertTrue(farm.at(0, 0).getItems().isEmpty());
    }
}
