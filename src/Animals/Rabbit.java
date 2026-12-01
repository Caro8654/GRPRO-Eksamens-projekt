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

// kanin er 2 ting:
// - Actor: kaninen har en act-metode, som kaldes ved hvert simulationstrin 
// - DynamicDisplayInformationProvider: kaninen leverer selv sit udseende til det grafiske vindue
// - (Blocking: andre kan ikke stå på samme felt som kaninen, fordi den ikke implementerer NonBlocking)
public class Rabbit extends HomeAnimal {
    private Burrow burrow;
    private Random random = new Random();

    public Rabbit() {
        // maxAge = 100, voksen fra alder 20
        super(100, 20);
        this.burrow = null;
    }

    // Metode fra DynamicDisplayInformationProvider. Vælger billede efter kaninens
    // tilstand.
    // Farven (grå) bruges, hvis billedet ikke findes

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

    // ------------------- act() bliver kaldt ved hvert skridt. Kaninen gør kun en ting pr. skridt. ------------------------------
    @Override
    public void act(World world) {
        // Tiden går: alder stiger med 1, mad og energi falder med 1
        ageEnergy();
        foodEnergy();

        updateSleeping(world);

        // Tjekker om kaninen dør (sult eller alderdom)
        if (shallDie(world)) {
            deadAnimalToCarcass(world);
            // kaninen er død, stop her
            return;
        }

        if (sleepOrWakeUp(world)) {
            return;
        }

        // dag: gør én ting, i prioriteret rækkefølge
        // 1. Spis græs, hvis den kan
        if (hunt(world)) {
            return;
        }

        // 2. Hvis den ikke har et hul, er der 1/10 chance for, at den graver eller
        // deler et hul
        if (!hasHome() && random.nextInt(10) == 0) {
            setBurrow(world);
            return;
        }
        // 3. Hvis den kan reproducere, er der 1/10 chance for, at den får en unge
        if (canReproduce(world) && random.nextInt(10) == 0) {
            giveBirth(world);
            return;
        }
        // 4. Ellers flytter den sig
        move(world);
    }

    // ------------------------------- Kaninen spiser ------------------------------------------

    @Override
    // Spiser græs, hvis kaninen står på noget. Returnerer true, hvis den spiste.
    protected boolean hunt(World world) {
        Location current = world.getLocation(this);

        // Tjekker om der ligger et NonBlocking-objekt på kaninens eget felt
        if (world.containsNonBlocking(current)) {
            Object thing = world.getNonBlocking(current);

            // Hvis det er græs: slet græsset, giv kaninen mad og returnér true
            if (thing instanceof Grass) {
                world.delete(thing);
                addFoodEnergy();
                return true;
            }
        }
        return false;
    }

    @Override
    protected void deadAnimalToCarcass(World world) {
        if (!isRemoved()) {
            Location l = world.getLocation(this);

            // delete fjerner dyret helt fra verdenen, og tilføjer en carcass
            world.delete(this);
            world.setTile(l, new Carcass(5, false));

        } else if (isRemoved()) {
            world.delete(this);
        }
    }

    // ------------------------------- ALT DER HAR MED DYRETS HJEM AT GØRE ------------------------------------


    public Burrow getBurrow() {
        return burrow;
    }

    // Del et hul i nærheden, ellers grav et nyt
    public void setBurrow(World world) {
        Location current = world.getLocation(this);

        // Først kigger kaninen på nabofelterne. Er der et hul, bliver det kaninens hul
        // (deling af hul), og metoden stopper
        for (Location l : world.getSurroundingTiles(current)) {
            if (world.containsNonBlocking(l) && world.getNonBlocking(l) instanceof Burrow) {
                burrow = (Burrow) world.getNonBlocking(l);
                return;
            }
        }

        // Findes der intet hul i nærheden, og kaninen står på græs, slettes græsset, så
        // der bliver plads til et hul
        if (world.containsNonBlocking(current) && world.getNonBlocking(current) instanceof Grass) {
            world.delete(world.getNonBlocking(current));
        }

        // Hvis feltet nu ikke har et NonBlocking-objekt, graves et nyt hul på kaninens
        // felt, og det bliver kaninens hul
        if (!world.containsNonBlocking(current)) {
            burrow = new Burrow();
            world.setTile(current, burrow);
        }
    }
    
    @Override
    protected Homes getHome() {
        return burrow;
    }

    // ---------------------------- ALT MED DYRETS EKSISTENS I VERDENEN ----------------------------------

    @Override
    protected Animal addBaby() {
        return new Rabbit();
    }

}