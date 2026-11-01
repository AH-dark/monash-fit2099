package game.weather.effects;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.Chargeable;
import game.items.Fire;
import game.weather.WeatherEffect;
import game.weather.WeatherReport;
import game.weather.WeatherSnapshot;
import game.weather.WeatherWorldContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Applies lightning strikes during storm weather.
 *
 * <p>A storm strikes up to three distinct farm locations,
 * excluding the Weather Station.
 *
 * <p>Actors standing on struck tiles take 20 damage.
 * Chargeable grounds receive an electrical charge, while
 * other grounds receive a temporary Fire item.
 */
public class StormWeatherEffect implements WeatherEffect {

    private static final int LIGHTNING_DAMAGE = 20;

    private final StormTargetSelector targetSelector =
            new StormTargetSelector();

    /** Creates a storm effect using distinct random farm targets. */
    public StormWeatherEffect() {
    }

    /**
     * Applies the lightning strikes to the farm.
     *
     * @param context the farm and random generator
     * @param snapshot the current weather observation
     * @return messages describing the actual lightning effects
     */
    @Override
    public WeatherReport apply(
            WeatherWorldContext context,
            WeatherSnapshot snapshot) {

        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(snapshot, "snapshot");

        List<Location> targets =
                targetSelector.selectTargets(context);

        List<String> messages = new ArrayList<>();

        for (Location target : targets) {
            StringBuilder message = new StringBuilder("Lightning struck (")
                    .append(target.x()).append(", ").append(target.y()).append(") - ");

            // Actors take damage regardless of the ground type.
            Actor actor = target.getActor();

            if (actor != null) {
                actor.hurt(LIGHTNING_DAMAGE);

                message.append(actor).append(" takes ").append(LIGHTNING_DAMAGE)
                        .append(" damage. ");
            }

            // Chargeable grounds do not receive Fire.
            Chargeable chargeable =
                    target.getGroundAs(Chargeable.class);

            if (chargeable != null) {
                chargeable.applyCharge();

                message.append("the ").append(target.getGround()).append(" is now charged.");
            } else {
                // Standard wildfire: 2 turns, 5 damage,
                // and a 3-turn burning status.
                target.addItem(Fire.wildfire());

                message.append("Fire started.");
            }
            messages.add(message.toString());
        }

        return new WeatherReport(messages);
    }
}
