package Animals;

import Home.Homes;
import itumulator.world.World;
import itumulator.world.Location;

public abstract class HomeAnimal extends Animal {

    protected HomeAnimal(int maxAge, int adultAge) {
        super(maxAge, adultAge);
    }

    //Finder dyrets hjem
    protected abstract Homes getHome();

    // Har dyret et hjem
    protected boolean hasHome() {
        return getHome() != null;
    }

    protected boolean standsOnHome(World world) {
        if (!hasHome()) {
            return false;
        }
        return world.getLocation(this).equals(world.getLocation(getHome()));
    }

    protected void moveToHome(World world) {
        if (!hasHome() || standsOnHome(world)) {
            return;
        }
        moveTowards(world, world.getLocation(getHome()));
    }

    // Tager dyret af kortet, når den står på sit hul om natten (den sover i
    // hullet)
    protected void removeAnimal(World world) {
        if (standsOnHome(world) && isAsleep() && !isRemoved()) {
            world.remove(this);
            setRemoved(true);
        }
    }

    // Sætter kaninen tilbage på kortet ved hullet
    private void wakeUp(World world) {
        // Finder hullets position
        Location target = world.getLocation(getHome());

        // Er hullet ledigt, kommer kaninen op på hullet
        if (world.isTileEmpty(target)) {
            world.setTile(target, this);
            setRemoved(false);
            return;
        }

        // Står der en anden kanin på hullet, kommer den op på et tilfældigt ledigt felt
        // ved siden af
        // Ellers er alt omkring hullet optaget, og kaninen bliver nede og prøver igen
        // næste skridt

        Location spot = randomFreeTile(world, target);
        if (spot != null) {
            world.setTile(spot, this);
            setRemoved(false);
        }
    }

    // Hvis kaninen er nede i hullet (fjernet fra kortet), skal den ikke udføre de
        // normale handlinger
        // Når det ikke længere er nat, prøver kaninen at komme op af hullet
    protected boolean sleepOrWakeUp(World world) {
        if (isRemoved()) {
            if (!isAsleep()) {
                wakeUp(world);
            }
            return true;
        }

        // Om natten: står kaninen på sit hul, fjernes den fra kortet (den sover i
        // hullet). Ellers bevæger den sig mod hullet
        if (isAsleep()) {
            if (standsOnHome(world)) {
                removeAnimal(world);
            } else {
                moveToHome(world);
            }
            return true;
        }

        // Hvis det er dag og dyret ikke er fjernet
        return false;
    }

}
