package Animals;

import java.awt.Color;
import java.util.Random;

import Food.Berry;
import Food.Grass;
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

    /**
     * Bjørnen har forskellige udseende aAlt efter om den sover og om den er voksen.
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

        if (hunt(world)) {
            return;
        }

        if (eatCarcass(world)) {
            return;
        }

        if (eatPlants(world)) {
            return;
        }

        if (canReproduce(world) && random.nextInt(10) == 0) {
            giveBirth(world);
            return;
        }

        Location here = world.getLocation(this);
        if (world.isNight() || distance(here, territoryCenter) > TERRITORY_RADIUS) {
            moveToHome(world);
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
     * bjørnen, eller græs på feltt hvor bjørnen står. Det er altså en metode der
     * gør, at bjørnen kan spise planter.
     * 
     * @param world verdenen som dyret befinder sig i.
     * @return true hvis der er bær ved siden af bjørnen den spiser, ellers returner
     *         false.
     */
    private boolean eatPlants(World world) {
        Location current = world.getLocation(this);

        for (Location l : world.getSurroundingTiles(current)) {
            Object thing = world.getTile(l);

            if (thing instanceof Berry berry && berry.hasBerries()) {
                berry.eatBerrie();
                addFoodEnergy();
                return true;
            }
        }

        if (world.containsNonBlocking(current) && world.getNonBlocking(current) instanceof Grass) {
            world.delete(world.getNonBlocking(current));
            addFoodEnergy();
            return true;
        }
        return false;
    }

    // ----------------------------- TERRITORIE -----------------------------

    /**
     * @param world verdenen som bjørnens territorie centrum er.
     * @see Animals.Animal#getHomeLocation(itumulator.world.World)
     */
    @Override
    protected Location getHomeLocation(World world) {
        return territoryCenter;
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