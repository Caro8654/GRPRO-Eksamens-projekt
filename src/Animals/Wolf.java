package Animals;

import java.awt.Color;
import java.util.Random;

import Food.Grass;
import itumulator.executable.DisplayInformation;
import itumulator.world.World;
import itumulator.world.Location;
import Home.Homes;
import Home.WolfHole;
import Food.Carcass;

/**
 * 
 * Wolf klassen er en subklasse til Animal, da wolf er et dyr og har
 * egenskaberne et dyr har.
 */

public class Wolf extends HomeAnimal {
    private WolfPack pack;
    private Random random = new Random();

    /**
     * Når der oprettes en ulv bliver den tilføjet til en pack. Deruover får den en
     * max age på 100 og en adult age på 20.
     * 
     * @param pack den pack som ulven hører til.
     */
    public Wolf(WolfPack pack) {
        super(100, 20);
        this.pack = pack;
        pack.addMember(this);
    }

    /**
     * Ulven har forskellige udseende alt efter om den sover og om den er voksen.
     * 
     * @return billede og farve til det vi ser i verdenen.
     * @see itumulator.executable.DynamicDisplayInformationProvider#getInformation()
     */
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

    /**
     * Alt der står i act er ting der sker for ulven, eller som der bliver tjekket
     * for skal ske, for hvert skridt i programmet. Dette er ting som at den bliver
     * ældre, mister energi, tjekker om ulven skal dø, om der er noget mad omkring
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

        if (canReproduce(world) && isAsleep() && random.nextInt(20) == 0) {
            giveBirth(world);
        }

        if (sleepOrWakeUp(world)) {
            return;
        }

        if (fightWolf(world)) {
            return;
        }

        if (hunt(world)) {
            eatCarcass(world);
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

    /**
     * Hunt-metoden er en metode hvor dyret søger efter mad eller andre dyr og
     * dræber dem.
     * 
     * @see Animals.Animal#hunt(itumulator.world.World)
     * @param world verdenen som dyret befinder sig i.
     * @return true hvis dyret fandt noget mad omkring sig, og slog dyret ihjel,
     *         ellers returner false.
     */
    protected boolean hunt(World world) {
        Location current = world.getLocation(this);

        // Går alle felter rundt om ulven igennem
        for (Location l : world.getSurroundingTiles(current)) {
            // getTile giver det, der står på feltet (null hvis feltet er tomt)
            Object thing = world.getTile(l);

            if (thing instanceof Rabbit rabbit) {
                rabbit.deadAnimalToCarcass(world);
                return true;
            } else if (thing instanceof Carcass) {
                return true;
            }
        }
        return false;
    }

    /**
     * Metoden nearestPackMember finder den ulv i flokken der er tættest på ulven
     * (udover sig selv).
     * 
     * @param world den verden som ulven befinder sig i.
     * @return den nærmeste anden ulv i flokken.
     */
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

    /**
     * Metoden buildWolfHole gør så en af ulvene bygger et hul til flokken på et
     * tomt felt, som bliver ulveflokkens hjem.
     * 
     * @param world verdenen dyret befinder sig i.
     */
    protected void buildWolfHole(World world) {
        Location current = world.getLocation(this);

        if (world.containsNonBlocking(current) && world.getNonBlocking(current) instanceof Grass) {
            world.delete(world.getNonBlocking(current));
        }

        if (!world.containsNonBlocking(current)) {
            WolfHole wHole = new WolfHole();
            world.setTile(current, wHole);
            pack.setWolfHole(wHole);
        }
    }

    /**
     * Metoden getBurrow returnere dyrets hjem.
     * 
     * @return hjemmet.
     */
    @Override
    protected Homes getHome() {
        return pack.getWolfHole();
    }

    // ----------------- REPRODUKTION -----------------

    /**
     * Metoden canReproduce tjekker om der er en ulv rundt om ulven, at den er i
     * samme flok og at dyret er
     * voksent. Hvis der er det kan ulvene reproducere.
     * 
     * @param world verdenen hvor dyret befinder sig.
     * @return true hvis der er en voksen ulv i samme flok på et nabofelt,
     *         ellers return false.
     */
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

    /**
     * Metoden giveBirth gør at ulven nede i hulen kun, føder en ny baby og sætter
     * den på en af de frie
     * omkringliggende felter.
     * 
     * @param world verdenen som dyret befinder sig i.
     */
    @Override
    protected void giveBirth(World world) {
        Location homeLocation = world.getLocation(getHome());
        Location babyLocation = randomFreeTile(world, homeLocation);

        if (babyLocation != null) {
            world.setTile(babyLocation, addBaby());
        }
        return;
    }

    /**
     * Metoden her opretter en ny ulve unge.
     * 
     * @see Animals.Animal#addBaby()
     */
    @Override
    protected Animal addBaby() {
        return new Wolf(pack);
    }

    // ------------- KAMP MED FJENDER/ANDRE ULVE ---------------

    /**
     * Metoden isEnemyOf tjekker for om 2 ulve er i den samme flok.
     * 
     * @param other den anden ulv.
     * @return true hvis den anden ulv ikke er en del af flokken, ellers så returner
     *         false.
     */
    private boolean isEnemyOf(Wolf other) {
        return !pack.getMembers().contains(other);
    }

    /**
     * Metoden fightWolf gør så 2 ulve fra forskellige flokke de kæmper, og med en
     * tilfældighed hvem af dem der vinder. Derefter bliver den døde ulv lavet til
     * et ådsel.
     * 
     * @param world verdenen som ulven befinder sig i.
     * @return true hvis der er en enemy ulv på de omkringliggende felter, ellers returner false.
     */
    private boolean fightWolf(World world) {
        Location wolfLocation = world.getLocation(this);

        for (Location l : world.getSurroundingTiles(wolfLocation)) {

            Object wolf = world.getTile(l);

            if (wolf instanceof Wolf enemy && isEnemyOf(enemy)) {
                if (random.nextInt(2) == 0) {
                    deadAnimalToCarcass(world);
                } else {
                    enemy.deadAnimalToCarcass(world);
                }
                return true;
            }
        }
        return false;
    }

    // ---------- Ulvens eksistens ----------

    /**
     * Metoden deadAnimalToCarcass tager ulv der er død og sletter den helt fra
     * verden, og sætter et ådsel ind i stedet for den døde ulv. Derudover fjerner
     * den også ulven fra flokken, da den jo er død.
     * 
     * @param world verdenen som dyret befinder sig i.
     */
    @Override
    protected void deadAnimalToCarcass(World world) {
        super.deadAnimalToCarcass(world);
        pack.removeMember(this);
    }

}
