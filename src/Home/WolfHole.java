package Home;

import itumulator.executable.DisplayInformation;

import java.awt.Color;

/**
 * Klasse for et ulvehul, som kan benyttes af ulve.
 * Klassen nedarver fra Homes.
 * Ulvehullet er NonBlocking, så dyr kan stå på samme felt
 * som hullet.
 */
public class WolfHole extends Homes {

    /**
     * Bestemmer ulvehullets visuelle udseende.
     * Hvis billedet ikke findes, vises hullet med en sort farve.
     *
     * @return Ulvehullets visuelle information.
     * @see itumulator.executable.DynamicDisplayInformationProvider#getInformation()
     */
    @Override
    public DisplayInformation getInformation() {
        return new DisplayInformation(Color.BLACK, "hole");
    }
}
