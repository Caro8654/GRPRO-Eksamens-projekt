package Food;

import itumulator.world.NonBlocking;
import itumulator.world.World;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import java.awt.Color;
import itumulator.simulator.Actor;

/**
 * Klasse for en busk, hvor bær vokser og kan spises af dyr.
 * Busken implementerer tre interfaces:
 *
 * NonBlocking: Andre objekter kan stå på samme felt som busken.
 * DynamicDisplayInformationProvider: Bestemmer buskens udseende.
 * Actor: Busken opdateres ved hvert simulationstrin.
 */
public class Berry implements NonBlocking, DynamicDisplayInformationProvider, Actor {
    // Hvor modne bærrene er. Starter på 0 og stiger med 1 pr. skridt
    int ripe = 0;
    // Når ripe når maxRipe, er bærrene modne og kan spises
    int maxRipe = 10;

    /**
     * Øger bærrenes modenhed med 1 ved hvert simulationstrin,
     * indtil bærrene er fuldt modne.
     *
     * @param world Simulationens verden.
     */
    @Override
    public void act(World world) {
        if (ripe < maxRipe) {
            ripe++;
        }
    }

    /**
     * Bestemmer buskens udseende afhængigt af,
     * om bærrene er modne.
     *
     * @return Buskens visuelle information.
     * @see itumulator.executable.DynamicDisplayInformationProvider#getInformation()
     */
    @Override
    public DisplayInformation getInformation() {
        // Modne bær: rød busk med bær
        if (hasBerries()) {
            return new DisplayInformation(Color.RED, "bush-berries");
        }
        // Ellers: grøn busk uden bær
        return new DisplayInformation(Color.GREEN, "bush");
    }

    /**
     * Tjekker om bærrene er modne.
     *
     * @return true hvis bærrene er modne, ellers false.
     */
    public boolean hasBerries() {
        return ripe >= maxRipe;
    }

    /**
     * Nulstiller bærrenes modenhed, når de bliver spist,
     * så bærrene kan vokse frem igen.
     */
    public void eatBerrie() {
        ripe = 0;
    }

}