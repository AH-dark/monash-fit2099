package game.grounds;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.weather.WeatherController;
import game.weather.WeatherRequest;
import game.weather.WeatherWorldContext;

import java.util.List;

/**
 * A weather station placed on the farm
 * The weather station updates the weather on ticks 1, 11, 21, 31...
 * It retrieves weather data through WeatherController and prints the resulting weather report
 *
 * @author Teresa Hung
 * @version 1.0
 * @since 2026-11-01
 */
public class WeatherStation extends Ground {
    //private attribute
    /**
     * Controller responsible for weather updates
     */
    private final WeatherController controller;
    /**
     * The farmer
     */
    private final Actor farmer;
    /**
     * Number of ticks since the station was created
     */
    private int ticks = 0;
    /**
     * Number of weather updates
     */
    private int weatherDay = 0;

    /**
     * Constructor.WeatherStation
     *
     * @param controller the weather controller
     * @param farmer the farmer
     */
    public WeatherStation(WeatherController controller, Actor farmer) {
        super('W', "Weather Station");
        this.controller = controller;
        this.farmer = farmer;
    }

    /**
     * Prevents actors from entering the weather station tile
     *
     * @param actor the actor attempting to enter
     * @return false actor can't enter
     */
    @Override
    public boolean canActorEnter(Actor actor) {
        return false;
    }

    /**
     * Counts turns and triggers weather updates
     * Ticks 1, 11, 21, 31 and every ten ticks
     * The weather report is printed after the update is processed
     *
     * @param location the station's location
     */
    @Override
    public void tick(Location location) {
        super.tick(location);
        ticks++;
        if ((ticks - 1) % 10 != 0) {
            return;
        }
        weatherDay++;
        int x = 0;
        int y = 0;
        if (location.map().contains(farmer)) {
            Location farmerLocation = location.map().locationOf(farmer);
            x = farmerLocation.x();
            y = farmerLocation.y();
        }
        WeatherRequest request = new WeatherRequest(x, y, weatherDay);
        WeatherWorldContext context = new WeatherWorldContext(location.map(), new java.util.Random(), location);
        List<String> lines = controller.refresh(request, context);
        for (String line : lines) {
            System.out.println(line);
        }
    }
}
