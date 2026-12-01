package Animals;

import java.util.ArrayList;
import java.util.Set;
import java.util.Random;

import itumulator.world.World;
import itumulator.world.Location;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import Food.Carcass;

public abstract class Animal implements Actor, DynamicDisplayInformationProvider {
    private int age;
    private int energy;
    private int food;
    private int maxAge;
    private Random random = new Random();
    private boolean removed;
    private int adultAge;
    private boolean sleeping;

    protected Animal(int maxAge, int adultAge) {
        this.age = 0;
        this.energy = 100;
        this.food = 100;
        this.maxAge = maxAge;
        this.adultAge = adultAge;
        this.sleeping = false;
        this.removed = false;
    }

    // Alderen stiger med 1
    protected void ageEnergy() {
        age++;
        energy--;
    }

    // Gør alderen tilgængelig for andre dyr
    protected int getAge() {
        return age;
    }

    // Maden falder med 1
    protected void foodEnergy() {
        energy--;
    }

    protected boolean isAdult() {
        return age >= adultAge;
    }

    // Tjekker om dyrene kan spise, og gør så dyrene spiser maden
    protected abstract boolean hunt(World world);

    protected boolean eatCarcass(World world) {
        Location current = world.getLocation(this);

        // Går alle felter rundt om ulven igennem
        for (Location l : world.getSurroundingTiles(current)) {
            // getTile giver det, der står på feltet (null hvis feltet er tomt)
            Object thing = world.getTile(l);
        
            if (thing instanceof Carcass carcass) {
                carcass.takeBite();
                addFoodEnergy();
                return true;
            }
        }
        return false;
    }

    // Giver dyrene mere mad
    protected void addFoodEnergy() {
        energy = energy + 10;
    }

    // Tjekker om dyret sover, hvilket det gør når det er nat
    protected void updateSleeping(World world) {
        sleeping = world.isNight();
    }

    // Returnere om dyret sover
    protected boolean isAsleep() {
        return sleeping;
    }

    // ---------------------------------- LOKATION, BEVÆGELSE OG EKSISTENS
    // ---------------------------------------

    // Flytter dyret til et tilfældigt ledigt felt ved siden af sig
    protected void move(World world) {
        Location next = randomFreeTile(world, world.getLocation(this));
        if (next != null) {
            world.move(this, next);
        }
    }

    // Returnerer et tilfældigt ledigt felt ved siden af location, eller null hvis
    // der ikke er noget
    protected Location randomFreeTile(World world, Location location) {
        Set<Location> free = world.getEmptySurroundingTiles(location);
        if (free.isEmpty()) {
            return null;
        }
        ArrayList<Location> options = new ArrayList<>(free);
        return options.get(random.nextInt(options.size()));
    }

    protected int distance(Location a, Location b) {
        return Math.max(Math.abs(a.getX() - b.getX()), Math.abs(a.getY() - b.getY()));
    }

    protected void moveTowards(World world, Location target) {
        Location here = world.getLocation(this);
        Location best = null;
        int bestDist = distance(here, target);

        for (Location l : world.getEmptySurroundingTiles(here)) {
            int d = distance(l, target);
            if (d < bestDist) {
                best = l;
                bestDist = d;
            }
        }

        if (best != null) {
            world.move(this, best);
        }
    }

    // Dyret dør af sult eller alderdom. Returnerer true, hvis den døde.
    protected boolean shallDie(World world) {
        // Maden er brugt op, eller alderen har nået maksimum
        if (age >= maxAge || energy <= 0) {
            return true;
        }
        return false;
    }

    protected void deadAnimalToCarcass(World world) {
        if (!isRemoved()) {
            Location l = world.getLocation(this);

            // delete fjerner dyret helt fra verdenen, og tilføjer en carcass
            world.delete(this);
            world.setTile(l, new Carcass(10, false));

        } else if (isRemoved()) {
            world.delete(this);
        }
    }

    // Fortæller, om dyret er nede i hullet og dermed midlertidigt forsvundet fra
    // hvad vi kan se
    protected boolean isRemoved() {
        return removed;
    }

    protected void setRemoved(boolean removed) {
        this.removed = removed;
    }

    // ---------------------- ALT MED REPRODUCERE OG NYE UNGER
    // ------------------------------------------

    protected boolean canReproduce(World world) {
        Location current = world.getLocation(this);

        for (Location l : world.getSurroundingTiles(current)) {
            Object o = world.getTile(l);

            // Samme klasse som dyret selv, og voksen
            if (o != null && o.getClass() == this.getClass() && ((Animal) o).isAdult()) {
                return true;
            }
        }
        return false;
    }

    // Placerer en unge på et tilfældigt ledigt nabofelt.
    // Er der ingen ledige felter, bliver der ikke født en unge dette trin
    protected void giveBirth(World world) {
        Location spot = randomFreeTile(world, world.getLocation(this));
        if (spot != null) {
            world.setTile(spot, addBaby());
        }
    }

    protected abstract Animal addBaby();

}