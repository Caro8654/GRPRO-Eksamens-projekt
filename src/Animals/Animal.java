package Animals;

import java.util.ArrayList;
import java.util.Set;
import java.util.Random;

import itumulator.world.World;
import itumulator.world.Location;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import Food.Carcass;
import Home.Homes;

/**
 * Animal klassen er en abstrakt superklasse som alle dyrerne arver fra. Den
 * indeholder metoder som dækker over de egenskaber alle dyrerne har. Det er
 * egenskaber såsom om de kan reproducere, og
 * hvis ja, så reproducere sig. Det er også forskellige måder eller steder at
 * bevæge sig mod og andet ift. lokationer. Til sidst er det ting så simple som
 * at de bliver ældre, at de sover eller spiser.
 * 
 */

public abstract class Animal implements Actor, DynamicDisplayInformationProvider {
    private int age;
    private int energy;
    private int maxAge;
    private Random random = new Random();
    private boolean removed;
    private int adultAge;
    private boolean sleeping;

    /**
     * Når et nyt dyr oprettes skal de have givet en maxAge og en adultAge. Dyret
     * starter med en alder på 0 og et energiniveau på 100.
     * 
     * @param maxAge   er den alder de forskellige dyr max kan blive før de dør.
     * @param adultAge er den alder de forskellige dyr bliver voksne på.
     */
    protected Animal(int maxAge, int adultAge) {
        this.age = 0;
        this.energy = 100;
        this.maxAge = maxAge;
        this.adultAge = adultAge;
        this.sleeping = false;
        this.removed = false;
    }

    /**
     * Dyret bliver 1 år ældre og mister dermed også 1 energi.
     */
    protected void ageEnergy() {
        age++;
        energy--;
    }

    /**
     * Metoden returnerer dyrets alder.
     * 
     * @return dyrets alder.
     */
    protected int getAge() {
        return age;
    }

    /**
     * Dyrets energi går ned med 1.
     */
    protected void foodEnergy() {
        energy--;
    }

    /**
     * Metoden tjekker om dyret er voksen ved at se om alderen er større eller det
     * samme som alderen for hvornår dyret skal blive voksen.
     * 
     * @return true hvis dyret er voksen, ellers return false.
     */
    protected boolean isAdult() {
        return age >= adultAge;
    }

    /**
     * Hunt er en abstract metode som alle subklasser skal implementere.
     * Hunt-metoden er en metode hvor dyret søger efter mad eller andre dyr.
     * 
     * @param world verdenen som dyret befinder sig i.
     * @return true hvis dyret fandt noget mad omkring sig, ellers returner false.
     */
    protected abstract boolean hunt(World world);

    /**
     * Metoden eatCarcass tjekker om der på felterne rundt om dyret ligger et ådsel
     * som kan spises. Hvis der gør det spiser dyret en bid af ådslet og får mere
     * energi, og hvis ikke så sker der ikke noget.
     * 
     * @param world verdenen dyret befinder sig i
     * @return true hvis der er et ådsel omkring dyret som det kan spise, ellers
     *         return false.
     */
    protected boolean eatCarcass(World world) {
        Location current = world.getLocation(this);

        for (Location l : world.getSurroundingTiles(current)) {
            Object thing = world.getTile(l);

            if (thing instanceof Carcass carcass) {
                carcass.takeBite();
                addFoodEnergy();
                return true;
            }
        }
        return false;
    }

    /**
     * Metoden addFoodEnergy tillægger dyret 10 energi når det spiser mad.
     */
    protected void addFoodEnergy() {
        energy = energy + 10;
    }

    /**
     * Metoden updateSleeping opdaterer om dyret sover, hvilket det gør når det er
     * nat.
     * 
     * @param world verdenen dyret lever i.
     */
    protected void updateSleeping(World world) {
        sleeping = world.isNight();
    }

    /**
     * Denne metode returnerer om dyret sover.
     * 
     * @return true hvis dyret sover, ellers returner false.
     */
    protected boolean isAsleep() {
        return sleeping;
    }

    // -------------------- LOKATION, BEVÆGELSE OG EKSISTENS

    /**
     * Flytter dyret til et tilfældigt ledigt felt ved siden af sig.
     * 
     * @param world verdenen hvor dyret befinder sig
     */
    protected void move(World world) {
        Location next = randomFreeTile(world, world.getLocation(this));
        if (next != null) {
            world.move(this, next);
        }
    }

    /**
     * Metoden randomFreeTile ser om der er et ledigt felt ved siden af location, og
     * returnerer et tilfældigt ledigt felt hvis der er.
     * 
     * @param world    verdenen dyret befinder sig i.
     * @param location den lokation dyret befinder sig på når den skal finde en
     *                 random free tile.
     * @return et tilfældigt ledigt felt ved siden af dyrets lokation, eller null
     *         hvis der ikke er noget ledigt felt.
     */
    protected Location randomFreeTile(World world, Location location) {
        Set<Location> free = world.getEmptySurroundingTiles(location);
        if (free.isEmpty()) {
            return null;
        }
        ArrayList<Location> options = new ArrayList<>(free);
        return options.get(random.nextInt(options.size()));
    }

    /**
     * Metoden distance måler distancen mellem 2 lokationer.
     * 
     * @param a den første lokation.
     * @param b den anden lokation.
     * @return distancen mellem lokation a og lokation b.
     */
    protected int distance(Location a, Location b) {
        return Math.max(Math.abs(a.getX() - b.getX()), Math.abs(a.getY() - b.getY()));
    }

    /**
     * Metoden moveTowards flytter dyret et skridt mod lokationen, for at
     * komme fra den nuværende lokation, hen til target lokationen.
     * 
     * @param world  verdenen dyret befinder sig i.
     * @param target den lokation dyret gerne vil bevæge sig hen mod.
     */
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

    /**
     * Metoden shallDie tjekker om dyret skal dø af sult eller alderdom, eller om
     * dyret skal leve videre.
     * 
     * @return true hvis dyret skal dø, ellers så returner false.
     */
    protected boolean shallDie() {
        if (age >= maxAge || energy <= 0) {
            return true;
        }
        return false;
    }

    /**
     * Metoden deadAnimalToCarcass tager et dyr der er dødt og sletter det helt fra
     * verden, og sætter et ådsel ind i stedet for det døde dyr.
     * 
     * @param world verdenen som dyret befinder sig i.
     */
    protected void deadAnimalToCarcass(World world) {
        if (!isRemoved()) {
            Location l = world.getLocation(this);

            world.delete(this);
            world.setTile(l, new Carcass(10, false));

        } else if (isRemoved()) {
            world.delete(this);
        }
    }

    /**
     * Metoden isRemoved fortæller om et dyr er fjernet fra verdenen, eksempelvis
     * hvis vi vil tjekke om et dyr er dødt eller om et dyr er nede i dets hul.
     * 
     * @return true hvis dyret er fjernet fra verdenen, ellers return false.
     */
    protected boolean isRemoved() {
        return removed;
    }

    /**
     * Metoden setRemoved sætter dyret til at være removed.
     * 
     * @param removed om removed er true eller false på dyret.
     */
    protected void setRemoved(boolean removed) {
        this.removed = removed;
    }

    // ---------------------- ALT MED REPRODUCERE OG NYE UNGER

    /**
     * Metoden canReproduce tjekker om der er et dyr af samme klasse og at dyret er
     * voksent på et nabofelt. Hvis der er det kan dyrerne reproducere.
     * 
     * @param world verdenen hvor dyret befinder sig.
     * @return true hvis der er et voksent dyr af samme klasse på et nabofelt,
     *         ellers return false.
     */
    protected boolean canReproduce(World world) {
        Location current = world.getLocation(this);

        for (Location l : world.getSurroundingTiles(current)) {
            Object o = world.getTile(l);

            if (o != null && o.getClass() == this.getClass() && ((Animal) o).isAdult()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Metoden giveBirth gør at dyret føder en ny baby på en af de frie
     * omkringliggende felter.
     * 
     * @param world verdenen som dyret befinder sig i.
     */
    protected void giveBirth(World world) {
        Location spot = randomFreeTile(world, world.getLocation(this));
        if (spot != null) {
            world.setTile(spot, addBaby());
        }
    }

    /**
     * Den abstrakte metode addBaby gør at et dyr bliver oprettet, og
     * skal implementeres i alle Animals subklasse.
     * 
     * @return et dyr.
     */
    protected abstract Animal addBaby();

    // ---------------------- DYRERNES HJEM

    /**
     * getHome er en abstrakt metode som skal implementeres i subklasserne.
     * 
     * @return dyrets hjem.
     */
    protected Homes getHome() {
        return null;
    }

    /**
     * Returnerer positionen af dyrets hjem, eller null hvis dyret ikke har et.
     * Som standard er det positionen af dyrets hjem-objekt (hul eller hule).
     * Dyr uden et hjem-objekt, fx bjørnen, kan overskrive metoden.
     *
     * @param world verdenen, dyret befinder sig i
     * @return positionen af hjemmet, eller null
     */
    protected Location getHomeLocation(World world) {
        if (getHome() == null) {
            return null;
        }
        return world.getLocation(getHome());
    }

    /**
     * Metoden hasHome tjekker om dyret overhovedet har et hjem.
     * 
     * @return true hvis dyret har et hjem, return false hvis dyret ikke har et
     *         hjem.
     */
    protected boolean hasHome() {
        return getHome() != null;
    }

    /**
     * Metoden standsOnHome tjekker om dyret allerede står ovenpå sit hjem.
     * 
     * @param world verdenen dyret befinder sig i.
     * @return true hvis dyret allerede står på sit hjem, ellers så return false.
     */
    protected boolean standsOnHome(World world) {
        Location home = getHomeLocation(world);
        if (home == null) {
            return false;
        }
        return world.getLocation(this).equals(home);
    }

    /**
     * Metoden moveToHome gør så hvis dyret ikke har et hjem eller allerede står på
     * sit hjem, så skal der ikke ske noget. Ellers så skal dyret bevæge sig et
     * skridt mod sit hjem.
     * 
     * @param world verden som dyrerne befinder sig i.
     */
    protected void moveToHome(World world) {
        Location home = getHomeLocation(world);
        if (home == null || standsOnHome(world)) {
            return;
        }
        moveTowards(world, home);
    }

    /**
     * Metoden removeAnimal tjekker om dyret står på sit hjem, sover og ikke er
     * fjernet fra verdenen. Hvis alle er sande fjerner metoden dyret fra verdenen,
     * så vi får en illusion af, at dyret kravler ned i sit hul.
     * 
     * @param world verdenen som dyret befinder sig i.
     */
    protected void removeAnimal(World world) {
        if (standsOnHome(world) && isAsleep() && !isRemoved()) {
            world.remove(this);
            setRemoved(true);
        }
    }

    /**
     * Metoden wakeUp gør så dyret der er "nede i hullet", kommer op af hullet
     * igen på en random free tile rundt om hjemmet.
     * 
     * @param world verdenen som dyret befinder sig i.
     */
    private void wakeUp(World world) {
        Location target = getHomeLocation(world);

        if (world.isTileEmpty(target)) {
            world.setTile(target, this);
            setRemoved(false);
            return;
        }

        Location spot = randomFreeTile(world, target);
        if (spot != null) {
            world.setTile(spot, this);
            setRemoved(false);
        }
    }

    /**
     * Metoden sleepOrWakeUp tjekker om dyret skal vågne og altså op af sit hul.
     * 
     * @param world verdenen som dyret befinder sig i.
     * @return true hvis dyret enten skal op eller ned i sit hul (altså fjernes fra
     *         verden midlertidigt), ellers returner false.
     */
    protected boolean sleepOrWakeUp(World world) {
        if (isRemoved()) {
            if (!isAsleep()) {
                wakeUp(world);
            }
            return true;
        }

        if (isAsleep()) {
            if (standsOnHome(world)) {
                removeAnimal(world);
            } else {
                moveToHome(world);
            }
            return true;
        }

        return false;
    }
}