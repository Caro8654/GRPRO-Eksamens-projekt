package Fungus;

import java.awt.Color;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World;
import itumulator.world.Location;
import Food.Carcass;

public class Fungi implements Actor, DynamicDisplayInformationProvider{
    private int maxAge;
    private int age;
    private boolean large;

    public Fungi(boolean large) {
        this.large = large;
        this.maxAge = setMaxAge();
        this.age = 0;
        
    }

    @Override 
    public DisplayInformation getInformation() {
        if (large) {
            return new DisplayInformation(Color.PINK, "fungi");
        } else {
            return new DisplayInformation(Color.PINK, "fungi-small");
        }
    }

    @Override 
    public void act(World world) {
        fungiAge();
        
        spreadToOtherCarcasses(world);

        if (maxAge <= age) {
            fungiDie(world);
        }
    }

    private int setMaxAge(){
        if (large) {
            maxAge = 20;
        } else {
            maxAge = 10;
        }
        return maxAge;
    }

    private void fungiAge() {
        age = age + 1;
    }

    private void fungiDie(World world) {
        world.delete(this);
    }

    private void spreadToOtherCarcasses(World world) {
        Location current = world.getLocation(this);
        
        for (Location l : world.getSurroundingTiles(current, 3)) {
            Object thing = world.getTile(l);

            if (thing instanceof Carcass carcass) {
                carcass.infectCarcass();
            }
        }
    }
}