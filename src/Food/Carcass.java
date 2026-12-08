package Food;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World;
import itumulator.world.Location;
import Fungus.Fungi;

import java.awt.Color;

/**
 * Klasse for et kadaver, som kan spises af rovdyr.
 * Kadaveret nedbrydes over tid og kan inficeres af svampe.
 * Inficerede kadavere nedbrydes dobbelt så hurtigt
 * og omdannes til svampe, når de er helt nedbrudt.
 */
public class Carcass implements Actor, DynamicDisplayInformationProvider {
    private int maxDecay;
    private int decay;
    private int meat;
    private boolean hasFungi;
    private boolean large;

    /**
     * Initialiserer et kadaver med en bestemt mængde kød
     * og angiver, om kadaveret er inficeret med svampe.
     * Kadaveret klassificeres som stort ved mindst 10 enheder kød.
     *
     * @param meat     Mængden af kød på kadaveret.
     * @param hasFungi Angiver, om kadaveret er inficeret med svampe.
     */
    public Carcass(int meat, boolean hasFungi) {
        this.maxDecay = 20;
        this.decay = 0;
        this.meat = meat;
        this.hasFungi = hasFungi;
        this.large = meat >= 10;
    }

    /**
     * Bestemmer kadaverets visuelle udseende.
     * Hvis kadaveret oprindeligt havde mindst 10 enheder kød,
     * vises et stort kadaver, ellers vises et lille kadaver.
     *
     * @return Kadaverets visuelle information.
     * @see DynamicDisplayInformationProvider#getInformation()
     */
    @Override
    public DisplayInformation getInformation() {
        if (large) {
            return new DisplayInformation(Color.ORANGE, "carcass");
        } else {
            return new DisplayInformation(Color.ORANGE, "carcass-small");
        }
    }

    /**
     * Opdaterer kadaverets nedbrydning ved hvert simulationstrin.
     * Inficerede kadavere nedbrydes dobbelt så hurtigt.
     * Kadaveret fjernes, hvis det er spist op eller helt nedbrudt.
     * Hvis et inficeret kadaver nedbrydes helt uden at være spist op,
     * erstattes det af en svamp.
     *
     * @param world Verdenen, som kadaveret befinder sig i.
     */
    @Override
    public void act(World world) {

        carcassHasFungi();

        if (carcassHasFungi()) {
            carcassDecay();
            carcassDecay();
        } else {
            carcassDecay();
        }

        if (isCarcassEatenUp()) {
            world.delete(this);
            return;
        }

        if (isCarcassDecayed() && carcassHasFungi()) {
            decayedCarcassFungiToFungi(world);
            return;
        } else if (isCarcassDecayed()) {
            world.delete(this);
            return;
        }
    }

    /**
     * Reducerer mængden af kød på kadaveret med 1, hvis der er kød tilbage.
     */
    public void takeBite() {
        if (meat > 0) {
            meat = meat - 1;
        }
    }

    /**
     * Returnerer den resterende mængde kød på kadaveret.
     *
     * @return Mængden af kød, der er tilbage.
     */
    public int getMeat() {
        return meat;
    }

    /**
     * Tjekker om kadaveret er spist op.
     *
     * @return true hvis der ikke er mere kød tilbage,
     *         ellers false.
     */
    public boolean isCarcassEatenUp() {
        if (meat <= 0) {
            return true;
        }
        return false;
    }

    /**
     * Øger kadaverets nedbrydning med 1.
     *
     * @return Kadaverets opdaterede nedbrydningsværdi.
     */
    private int carcassDecay() {
        decay = decay + 1;
        return decay;
    }

    /**
     * Tjekker, om kadaveret er helt nedbrudt.
     *
     * @return true hvis den maksimale nedbrydning er nået,
     *         ellers false.
     */
    private boolean isCarcassDecayed() {
        if (decay >= maxDecay) {
            return true;
        }
        return false;
    }

    /**
     * Tjekker, om kadaveret er inficeret med svampe.
     *
     * @return true hvis kadaveret er inficeret,
     *         ellers false.
     */
    public boolean carcassHasFungi() {
        return hasFungi;
    }

    /**
     * Erstatter et nedbrudt, inficeret kadaver med en svamp
     * på samme position i verdenen.
     * Svampens størrelse bestemmes af kadaverets størrelse.
     *
     * @param world Verdenen, som kadaveret befinder sig i.
     */
    private void decayedCarcassFungiToFungi(World world) {
        Location l = world.getLocation(this);

        // delete fjerner det inficerede ådsel helt fra verdenen, og tilføjer en svamp
        world.delete(this);
        world.setTile(l, new Fungi(large));
    }

    /**
     * Inficerer kadaveret med svampe.
     */
    public void infectCarcass() {
        hasFungi = true;
    }
}