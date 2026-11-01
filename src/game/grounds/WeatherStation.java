package game.grounds;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.weather.WeatherController;
import game.weather.WeatherRequest;
import game.weather.WeatherWorldContext;

import java.util.List;

public class WeatherStation extends Ground {
    private final WeatherController controller;
    private final Actor farmer;

    private int ticks = 0;
    private int weatherDay = 0;

    public WeatherStation(WeatherController controller, Actor farmer) {
        super('W', "Weather Station");
        this.controller = controller;
        this.farmer = farmer;
    }

    @Override
    public boolean canActorEnter(Actor actor) {
        return false;
    }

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
