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
        // Returnerer en sort farve og navnet "hole". Navnet bruges til at finde et
        // billede af et hul,
        // og hvis billedet ikke kan findes, tegnes feltet i stedet med den sorte farve
        return new DisplayInformation(Color.BLACK, "hole-small");
    }

}
