package Animals;

import java.awt.Color;
import java.util.Random;

import Food.Berry;
import itumulator.executable.DisplayInformation;
import itumulator.world.World;
import itumulator.world.Location;

/**
 * Bear klassen er en subklasse til Animal som har et territorie med en radius
 * på 3 felter fra hvor bjørnene er. Bjørne har intet specifikt hjem som et hul,
 * men bruger her sit territorie. Bjørnen kan formere sig og spiser bær og
 * ådsler, og der jager kaniner og ulve.
 * 
 */

public class Bear extends Animal {
    private static final int TERRITORY_RADIUS = 3;

    private Location territoryCenter;
    private Random random = new Random();

    /**
     * Når der oprettes en ny bjørn starter den på alder 0, bliver voksen når den er
     * 20 og dør når den er 100.
     */
    public Bear() {
        super(100, 20);
    }

    // ----------------------------- Udseende -----------------------------

    /**
     * Bjørnen har forskellige udseende alt efter om den sover og om den er voksen.
     * 
     * @return billede og farve til det vi ser i verdenen.
     * @see itumulator.executable.DynamicDisplayInformationProvider#getInformation()
     */
    @Override
    public DisplayInformation getInformation() {
        // Sover og er voksen
        if (isAsleep() && isAdult()) {
            return new DisplayInformation(Color.GRAY, "bear-sleeping");

            // Sover og er ung
        } else if (isAsleep() && !isAdult()) {
            return new DisplayInformation(Color.GRAY, "bear-small-sleeping");

            // Vågen og ung
        } else if (!isAdult()) {
            return new DisplayInformation(Color.GRAY, "bear-small");

            // Vågen og voksen
        } else {
            return new DisplayInformation(Color.GRAY, "bear");
        }
    }

    // ----------------------- Ting bjørnen gør hvert skridt -----------------------

    /**
     * Alt der står i act er ting der sker for bjørnen, eller som der bliver tjekket
     * for skal ske, for hvert skridt i programmet. Detter er ting som at den bliver
     * ældre, mister energi, tjekker om bjørnen skal dø, om der er noget mad omkring
     * den elller hvor den skal bevæge sig hen.
     * 
     * @param world verdenen som dyret befinder sig i.
     * @see itumulator.simulator.Actor#act(itumulator.world.World)
     */
    @Override
    public void act(World world) {

        ageEnergy();
        foodEnergy();

        updateSleeping(world);

        if (shallDie()) {
            deadAnimalToCarcass(world);
            return;
        }

        if (territoryCenter == null) {
            territoryCenter = world.getLocation(this);
        }

        if (eatCarcass(world)) {
            return;
        }

        if (eatBerries(world)) {
            return;
        }

        if (hunt(world)) {
            return;
        }

        if (canReproduce(world) && random.nextInt(10) == 0) {
            giveBirth(world);
            return;
        }

        Location here = world.getLocation(this);
        if (world.isNight() || distance(here, territoryCenter) > TERRITORY_RADIUS) {
            moveToTerritory(world);
        } else {
            move(world);
        }
    }

    // ----------------------------- Jagt og mad -----------------------------

    /**
     * Hunt-metoden er en metode hvor dyret søger efter mad eller andre dyr og
     * dræber
     * dem.
     * 
     * @see Animals.Animal#hunt(itumulator.world.World)
     * @param world verdenen som dyret befinder sig i.
     * @return true hvis dyret fandt noget mad omkring sig, og slog dyret ihjel,
     *         ellers returner false.
     */
    @Override
    protected boolean hunt(World world) {
        Location current = world.getLocation(this);

        // Går alle felter rundt om bjørnen igennem
        for (Location l : world.getSurroundingTiles(current)) {
            Object thing = world.getTile(l);

            if (thing instanceof Rabbit rabbit) {
                rabbit.deadAnimalToCarcass(world);
                return true;
            }

            if (thing instanceof Wolf wolf) {
                // Ulvens egen deadAnimalToCarcass fjerner den også fra dens flok
                wolf.deadAnimalToCarcass(world);
                return true;
            }
        }
        return false;
    }

    /**
     * Metoden eatBerries tjekker om der er modne bær på et felt ved siden af
     * bjørnen.
     * 
     * @param world verdenen som dyret befinder sig i.
     * @return true hvis der er bær ved siden af bjørnen den spiser, ellers returner
     *         false.
     */
    private boolean eatBerries(World world) {
        Location current = world.getLocation(this);

        for (Location l : world.getSurroundingTiles(current)) {
            Object thing = world.getTile(l);

            if (thing instanceof Berry berry && berry.hasBerries()) {
                berry.eatBerrie();
                addFoodEnergy();
                return true;
            }
        }
        return false;
    }

    // ----------------------------- TERRITORIE -----------------------------

    /**
     * Metoden moveToTerritory gør så bjørnen et skridt af gangen bevæger sig mod
     * sit territorie.
     * 
     * @param world verdenen som dyret befinder sig i.
     */
    private void moveToTerritory(World world) {
        if (territoryCenter != null) {
            moveTowards(world, territoryCenter);
        }
    }

    // ----------------------------- REPRODUKTON -----------------------------

    /**
     * Metoden her opretter en ny bjørne unge.
     * 
     * @see Animals.Animal#addBaby()
     */
    @Override
    protected Animal addBaby() {
        return new Bear();
    }
}