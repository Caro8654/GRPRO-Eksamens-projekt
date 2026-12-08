package Fungus;

import java.awt.Color;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World;
import itumulator.world.Location;
import Food.Carcass;

/**
 * Klasse for en svamp, som kan sprede sig til omkringliggende kadavere.
 * Svampens størrelse bestemmer dens maksimale levetid.
 * Når svampen når sin maksimale alder, fjernes den fra verdenen.
 */
public class Fungi implements Actor, DynamicDisplayInformationProvider {
    private int maxAge;
    private int age;
    private boolean large;

    /**
     * Initialiserer en svamp med en bestemt størrelse.
     * Svampens maksimale levetid bestemmes ud fra dens størrelse,
     * og dens alder sættes til 0.
     *
     * @param large Angiver, om svampen er stor.
     */
    public Fungi(boolean large) {
        this.large = large;
        this.maxAge = setMaxAge();
        this.age = 0;

    }

    /**
     * Bestemmer svampens visuelle udseende ud fra dens størrelse.
     *
     * @return Svampens visuelle information.
     * @see DynamicDisplayInformationProvider#getInformation()
     */
    @Override
    public DisplayInformation getInformation() {
        if (large) {
            return new DisplayInformation(Color.PINK, "fungi");
        } else {
            return new DisplayInformation(Color.PINK, "fungi-small");
        }
    }

    /**
     * Opdaterer svampen ved hvert simulationstrin.
     * Øger svampens alder og spreder infektionen til omkringliggende kadavere.
     * Svampen fjernes, når dens maksimale alder er nået.
     *
     * @param world Verdenen, som svampen befinder sig i.
     */
    @Override
    public void act(World world) {
        fungiAge();

        spreadToOtherCarcasses(world);

        if (maxAge <= age) {
            fungiDie(world);
        }
    }

    /**
     * Bestemmer svampens maksimale levetid ud fra dens størrelse.
     * Store svampe lever i 20 simulationstrin,
     * mens små svampe lever i 10 simulationstrin.
     *
     * @return Svampens maksimale alder.
     */
    private int setMaxAge() {
        if (large) {
            maxAge = 20;
        } else {
            maxAge = 10;
        }
        return maxAge;
    }

    /**
     * Øger svampens alder med 1.
     */
    private void fungiAge() {
        age = age + 1;
    }

    /**
     * Fjerner svampen fra verdenen.
     *
     * @param world Verdenen, som svampen befinder sig i.
     */
    private void fungiDie(World world) {
        world.delete(this);
    }

    /**
     * Undersøger omkringliggende felter inden for en radius på 3.
     * Hvis der findes et kadaver på et af felterne,
     * inficeres kadaveret med svampe.
     *
     * @param world Verdenen, som svampen befinder sig i.
     */
    private void spreadToOtherCarcasses(World world) {
        Location current = world.getLocation(this);

        for (Location l : world.getSurroundingTiles(current, 3)) {
            Object thing = world.getTile(l);

            if (thing instanceof Carcass carcass) {
                carcass.infectCarcass();
            }
        }
    }
}