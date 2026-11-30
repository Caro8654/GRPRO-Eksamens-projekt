package Animals;

import java.awt.Color;
import java.util.Random;

import Food.Grass;
import itumulator.executable.DisplayInformation;
import itumulator.world.World;
import itumulator.world.Location;
import Home.Homes;
import Home.WolfHole;

public class Wolf extends HomeAnimal {
    private WolfPack pack;
    private Random random = new Random();

    public Wolf(WolfPack pack) {
        super(100, 20);
        this.pack = pack;
        pack.addMember(this);
    }

    // ----------- Udseende af ulven ---------------------------

    @Override
    public DisplayInformation getInformation() {
        // Sover og er voksen
        if (isAsleep() && isAdult()) {
            return new DisplayInformation(Color.GRAY, "wolf-sleeping");

            // Sover og er ung
        } else if (isAsleep() && !isAdult()) {
            return new DisplayInformation(Color.GRAY, "wolf-small-sleeping");

            // Vågen og ung
        } else if (!isAdult()) {
            return new DisplayInformation(Color.GRAY, "wolf-small");

            // Vågen og voksen
        } else {
            return new DisplayInformation(Color.GRAY, "wolf");
        }
    }

    // Ting der sker eller tjekkes ved ulven i hvert skridt

    @Override
    public void act(World world) {
        // Tiden går: alder stiger med 1, mad og energi falder med 1
        ageEnergy();
        foodEnergy();

        updateSleeping(world);

        // Tjekker om ulven dør (sult eller alderdom)
        if (shallDie(world)) {
            deadAnimalToCarcass(world);
            // Ulven er død, stop her
            return;
        }

        if (canReproduce(world) && isAsleep() && random.nextInt(20) == 0) {
            giveBirth(world);
        }

        if (sleepOrWakeUp(world)) {
            return;
        }

        if (fightWolf(world)) {
            return;
        }

        if (eat(world)) {
            return;
        }

        if (!hasHome() && random.nextInt(10) == 0) {
            buildWolfHole(world);
            return;
        }

        Location friend = nearestPackMember(world);

        if (friend != null && distance(world.getLocation(this), friend) > 2) {
            moveTowards(world, friend);
        } else {
            move(world);
        }

    }

    // ----------------- Spiser kanin ------------------
    @Override
    protected boolean eat(World world) {
        Location current = world.getLocation(this);

        // Går alle felter rundt om ulven igennem
        for (Location l : world.getSurroundingTiles(current)) {
            // getTile giver det, der står på feltet (null hvis feltet er tomt)
            Object thing = world.getTile(l);

            if (thing instanceof Rabbit) {
                world.delete(thing);
                addFoodEnergy();
                return true;
            }
        }
        return false;
    }

    // -------------- Finder nærmeste ulv i flokken --------------------
    protected Location nearestPackMember(World world) {
        Location here = world.getLocation(this);
        Location nearest = null;

        for (Wolf other : pack.getMembers()) {
            if (other != this && world.isOnTile(other)) {
                Location l = world.getLocation(other);
                if (nearest == null || distance(here, l) < distance(here, nearest)) {
                    nearest = l;
                }
            }
        }
        return nearest;
    }

    // --------------------------- Ulvens hjem ----------------------

    // Ulven bygger et hjem til flokken
    protected void buildWolfHole(World world) {
        Location current = world.getLocation(this);

        if (world.containsNonBlocking(current) && world.getNonBlocking(current) instanceof Grass) {
            world.delete(world.getNonBlocking(current));
        }

        // Hvis feltet nu ikke har et NonBlocking-objekt, graves et nyt hul på kaninens
        // felt, og det bliver kaninens hul
        if (!world.containsNonBlocking(current)) {
            WolfHole wHole = new WolfHole();
            world.setTile(current, wHole);
            pack.setWolfHole(wHole);
        }
    }

    @Override
    protected Homes getHome() {
        return pack.getWolfHole();
    }

    // ----------------- Ulvens reproduktion -----------------

    // Tjekker om ulven er i stadn til at reproducere med et pack member
    @Override
    protected boolean canReproduce(World world) {

        if (!hasHome() || !isRemoved() || !isAdult()) {
            return false;
        }

        for (Wolf member : pack.getMembers()) {
            if (member != this && member.isRemoved() && member.isAdult()) {
                return true;
            }
        }
        return false;
    }

    // Ulven føder en baby ved siden af hulen
    @Override
    protected void giveBirth(World world) {
        Location homeLocation = world.getLocation(getHome());
        Location babyLocation = randomFreeTile(world, homeLocation);

        if (babyLocation != null) {
            world.setTile(babyLocation, addBaby());
        }
        return;
    }

    @Override
    protected Animal addBaby() {
        return new Wolf(pack);
    }

    // ------------- Kamp med andre ulve ---------------

    private boolean isEnemyOf(Wolf other) {
        return !pack.getMembers().contains(other);
    }

    private boolean fightWolf(World world) {
        Location wolfLocation = world.getLocation(this);

        for (Location l : world.getSurroundingTiles(wolfLocation)) {

            Object wolf = world.getTile(l);

            if (wolf instanceof Wolf enemy && isEnemyOf(enemy)) {
                if (random.nextInt(2) == 0) {
                    world.delete(this);
                    pack.removeMember(this);
                } else {
                    world.delete(enemy);
                    enemy.pack.removeMember(enemy);
                }
                return true;
            }
        }
        return false;
    }

}
