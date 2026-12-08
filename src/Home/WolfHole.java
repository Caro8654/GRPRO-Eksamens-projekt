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
        // Returnerer en sort farve og navnet "hole". Navnet bruges til at finde et
        // billede af et hul,
        // og hvis billedet ikke kan findes, tegnes feltet i stedet med den sorte farve
        return new DisplayInformation(Color.BLACK, "hole");
    }
}
