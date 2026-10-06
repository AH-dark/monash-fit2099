package game.grounds.crops;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.grounds.Dirt;
import game.items.produce.RawMelon;

public class MelonCrop extends Crop{
    private Location location;
    private int wateredAmount;

    public MelonCrop() {
        super('M', "Melon");
    }

    @Override
    public int harvestStaminaCost() {
        return 5;
    }

    @Override
    public String harvest(Actor actor, Location location) {
        location.setGround(new Dirt());

        if (random.nextInt(100) < 50) {
            int damage = Math.max(0, 20 - wateredAmount);
            explode(location, damage);
            return actor + " harvests " + this + " and it exploded";
        }

        actor.getInventory().add(new RawMelon());
        return actor + " harvests " + this;
    }

    private void explode(Location crop, int damage) {
        if (crop.containsAnActor()) {
            crop.getActor().hurt(damage);
        }
        for (Location adjacent : crop.getNearbyLocations(1)) {
            if  (adjacent.containsAnActor()) {
                adjacent.getActor().hurt(damage);
            }
        }
    }

    @Override
    public Ground wateredResult() {
        wateredAmount++;
        return this;
    }

    @Override
    public String wateredBy(Actor actor, Location location) {
        if (random.nextInt(100) < 50) {
            actor.modifyStatisticMaximum(ActorStatistics.STAMINA, StatisticOperations.INCREASE, 1);
        }
        return "";
    }

    @Override
    public int waterStaminaCost() {
        return 1;
    }

    @Override
    public int waterHealAmount() {
        return 0;
    }
}
