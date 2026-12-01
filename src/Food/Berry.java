package Food;

import itumulator.world.NonBlocking;
import itumulator.world.World;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import java.awt.Color;
import itumulator.simulator.Actor;

// busk med bær er 3 ting:
// - NonBlocking: andre kan stå på samme felt som busken
// - DynamicDisplayInformationProvider: busken leverer selv sit udseende til det grafiske vindue
// - Actor: busken har en act-metode, som kaldes ved hvert simulationstrin
public class Berry implements NonBlocking, DynamicDisplayInformationProvider, Actor{
    // Hvor modne bærrene er. Starter på 0 og stiger med 1 pr. skridt
    int ripe = 0;
    // Når ripe når maxRipe, er bærrene modne og kan spises
    int maxRipe = 10;

    // ------------------- act() bliver kaldt ved hvert skridt. -------------------------------
    @Override
    public void act(World world) {
        // Bærrene bliver modnere, indtil de når maxRipe
        if(ripe < maxRipe) {
            ripe++;
        }
    }

    // Metode fra DynamicDisplayInformationProvider. Vælger billede efter om der er bær.
    // Farven bruges, hvis billedet ikke findes
    @Override
    public DisplayInformation getInformation() {
        // Modne bær: rød busk med bær
        if(hasBerries()) {
            return new DisplayInformation(Color.RED, "bush-berries");
        }
        // Ellers: grøn busk uden bær
        return new DisplayInformation(Color.GREEN, "bush");
    }

    // Returnerer true, hvis bærrene er modne
    public boolean hasBerries() {
        return ripe >= maxRipe;
    }

    // Bruges, når nogen spiser bærrene. Nulstiller modningen, så de skal gro igen
    public void eatBerrie() {
        ripe = 0;
    }

    
}