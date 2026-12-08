package Animals;

import java.awt.Color;
import java.util.Random;

import Food.Carcass;
import Food.Grass;
import Home.Burrow;
import Home.Homes;
import itumulator.world.Location;
import itumulator.world.World;
import itumulator.executable.DisplayInformation;

/**
 * 
 * Rabbit klassen er en subklasse til Animal, da wolf er et dyr og har egenskaberne et dyr har.
 */

public class Rabbit extends HomeAnimal {
    private Burrow burrow;
    private Random random = new Random();

    /**
     * Når der oprettes et nyt dyr sættes maxAge til 100 og voksen alderen sættes
     * til 20. Derudover starter en kanin ikke med at have et hjem.
     */
    public Rabbit() {
        // maxAge = 100, voksen fra alder 20
        super(100, 20);
        this.burrow = null;
    }

    /**
     * Kaninen har forskellige udseende alt efter om den sover og om den er voksen.
     * 
     * @return billede og farve til det vi ser i verdenen.
     * @see itumulator.executable.DynamicDisplayInformationProvider#getInformation()
     */
    @Override
    public DisplayInformation getInformation() {
        // Sover og er voksen
        if (isAsleep() && isAdult()) {
            return new DisplayInformation(Color.GRAY, "rabbit-sleeping");

            // Sover og er ung
        } else if (isAsleep() && !isAdult()) {
            return new DisplayInformation(Color.GRAY, "rabbit-small-sleeping");

            // Vågen og ung
        } else if (!isAdult()) {
            return new DisplayInformation(Color.GRAY, "rabbit-small");

            // Vågen og voksen
        } else {
            return new DisplayInformation(Color.GRAY, "rabbit-large");
        }
    }

    /**
     * Alt der står i act er ting der sker for kaninen, eller som der bliver tjekket
     * for skal ske, for hvert skridt i programmet. Detter er ting som at den bliver
     * ældre, mister energi, tjekker om kaninen skal dø, om der er noget mad omkring
     * den elller hvor den skal bevæge sig hen.
     * 
     * @param world verdenen som dyret befinder sig i.
     * @see itumulator.simulator.Actor#act(itumulator.world.World)
     */
    @Override
    public void act(World world) {
        // Tiden går: alder stiger med 1, mad og energi falder med 1
        ageEnergy();
        foodEnergy();

        updateSleeping(world);

        if (shallDie()) {
            deadAnimalToCarcass(world);
            return;
        }

        if (sleepOrWakeUp(world)) {
            return;
        }

        if (hunt(world)) {
            return;
        }

        if (!hasHome() && random.nextInt(10) == 0) {
            setBurrow(world);
            return;
        }

        if (canReproduce(world) && random.nextInt(10) == 0) {
            giveBirth(world);
            return;
        }

        move(world);
    }

    // ---------------------------- KANINEN SPISER

    /**
     * Hunt-metoden er en metode hvor dyret søger efter græs og spiser det, hvis
     * kaninen står ovenpå et felt med græs.
     * 
     * @see Animals.Animal#hunt(itumulator.world.World)
     * @param world verdenen som dyret befinder sig i.
     * @return true hvis dyret fandt noget mad omkring sig, og slog dyret ihjel,
     *         ellers returner false.
     */
    @Override
    protected boolean hunt(World world) {
        Location current = world.getLocation(this);

        if (world.containsNonBlocking(current)) {
            Object thing = world.getNonBlocking(current);

            if (thing instanceof Grass) {
                world.delete(thing);
                addFoodEnergy();
                return true;
            }
        }
        return false;
    }

    /**
     * Metoden deadAnimalToCarcass sletter det døde dyr og sætter en lille carcass
     * ind i stedet.
     * 
     * @param world verdenen hvor dyret befinder sig.
     * @see Animals.Animal#deadAnimalToCarcass(itumulator.world.World)
     */
    @Override
    protected void deadAnimalToCarcass(World world) {
        if (!isRemoved()) {
            Location l = world.getLocation(this);

            world.delete(this);
            world.setTile(l, new Carcass(5, false));

        } else if (isRemoved()) {
            world.delete(this);
        }
    }

    // ------------------------------- ALT DER HAR MED DYRETS HJEM AT GØRE

    /**
     * Metoden getBurrow returnere dyrets hjem.
     * 
     * @return hjemmet.
     */
    @Override
    protected Homes getHome() {
        return burrow;
    }

    /**
     * Metoden setBurrow tjekker om der er et kaninhul omrkign kaninen, hvis der er
     * det så tildeler den hullet til kaninen. Hvis der ikke er der, så graver
     * kaninen et nyt hul selv.
     * 
     * @param world verdenen som dyret og hullet befinder sig i.
     */
    public void setBurrow(World world) {
        Location current = world.getLocation(this);

        for (Location l : world.getSurroundingTiles(current)) {
            if (world.containsNonBlocking(l) && world.getNonBlocking(l) instanceof Burrow) {
                burrow = (Burrow) world.getNonBlocking(l);
                return;
            }
        }

        if (world.containsNonBlocking(current) && world.getNonBlocking(current) instanceof Grass) {
            world.delete(world.getNonBlocking(current));
        }

        if (!world.containsNonBlocking(current)) {
            burrow = new Burrow();
            world.setTile(current, burrow);
        }
    }

    // ---------------------------- ALT MED DYRETS EKSISTENS I VERDENEN

    /**
     * Metoden her opretter en ny kanin unge.
     * 
     * @see Animals.Animal#addBaby()
     */
    @Override
    protected Animal addBaby() {
        return new Rabbit();
    }

}