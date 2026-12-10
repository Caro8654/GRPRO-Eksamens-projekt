package Home;

import itumulator.executable.DisplayInformation;
import java.awt.Color;

/**
 * Klasse for et kaninhul, som kan benyttes af kaniner.
 * Klassen nedarver fra Homes.
 * Kaninhullet er NonBlocking, så dyr kan stå på samme felt
 * som hullet.
 */
public class Burrow extends Homes {

    /**
     * Bestemmer kaninhullets visuelle udseende.
     * Hvis billedet ikke findes, vises hullet med en sort farve.
     *
     * @return Kaninhullets visuelle information.
     * @see itumulator.executable.DynamicDisplayInformationProvider#getInformation()
     */
    @Override
    public DisplayInformation getInformation() {
        return new DisplayInformation(Color.BLACK, "hole-small");
    }

}
