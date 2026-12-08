package Animals;

import Home.Homes;
import itumulator.world.World;
import itumulator.world.Location;

/**
 * 
 * HomeAnimal klassen er en abstrakt klasse der arver fra Animal. Derudover er
 * klassen en superklasse til klasserne Rabbit og Wolf. Klassen er til for de
 * dyr som har et hjem de skal ned i. Der kan være ting som at skulle
 * "forsvinde" ned i hullerne eller komme frem fra hullerne igen.
 */

public abstract class HomeAnimal extends Animal {

    /**
     * Når et nyt dyr oprettes skal de have givet en maxAge og en adultAge. Dyret
     * starter med en alder på 0 og et energiniveau på 100.
     * 
     * @param maxAge   er den alder de forskellige dyr max kan blive før de dør.
     * @param adultAge er den alder de forskellige dyr bliver voksne på.
     */
    protected HomeAnimal(int maxAge, int adultAge) {
        super(maxAge, adultAge);
    }

    /**
     * getHome er en abstrakt metode som skal implementeres i subklasserne.
     * 
     * @return dyrets hjem.
     */
    protected abstract Homes getHome();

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
        if (!hasHome()) {
            return false;
        }
        return world.getLocation(this).equals(world.getLocation(getHome()));
    }

    /**
     * Metoden moveToHome gør så hvis dyret ikke har et hjem eller allerede står på
     * sit hjem, så skal der ikke ske noget. Ellers så skal dyret bevæge sig et
     * skridt mod sit hjem.
     * 
     * @param world verden som dyrerne befinder sig i.
     */
    protected void moveToHome(World world) {
        if (!hasHome() || standsOnHome(world)) {
            return;
        }
        moveTowards(world, world.getLocation(getHome()));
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
        Location target = world.getLocation(getHome());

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
