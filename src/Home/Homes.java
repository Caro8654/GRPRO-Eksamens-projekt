package Home;

import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.NonBlocking;

/**
 * Abstrakt superklasse for dyrenes hjem.
 * Danner en fælles type for Burrow og WolfHole.
 *
 * NonBlocking: Dyr kan stå på samme felt som hjemmet.
 * DynamicDisplayInformationProvider: Gør det muligt for
 * underklasserne at definere deres eget visuelle udseende.
 *
 * @see Burrow
 * @see WolfHole
 */
public abstract class Homes implements NonBlocking, DynamicDisplayInformationProvider {
    // Denne superklasse er of dyrernes hjem
    // Klassen er tom da klassen funegre til at danne en fælles type for Burrow og
    // WolfHole
}
