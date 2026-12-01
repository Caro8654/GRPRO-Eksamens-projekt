package Food;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World;
import itumulator.world.Location;
import Fungus.Fungi;

import java.awt.Color;

public class Carcass implements Actor, DynamicDisplayInformationProvider{
    private int maxDecay;
    private int decay;
    private int meat;
    private boolean hasFungi;
    private boolean large;

    public Carcass(int meat, boolean hasFungi) {
        this.maxDecay = 20;
        this.decay = 0;
        this.meat = meat;
        this.hasFungi = hasFungi;
        this.large = meat >= 10;
    }
    
    @Override
    public DisplayInformation getInformation() {
        if (large) {
            return new DisplayInformation(Color.ORANGE, "carcass");
        } else {
            return new DisplayInformation(Color.ORANGE, "carcass-small");
        }
    }

    @Override 
    public void act(World world) {

        carcassHasFungi();

        if (carcassHasFungi()) {
            carcassDecay();
            carcassDecay();
        } else {
            carcassDecay();
        }
        
        if (isCarcassEatenUp()) {
            world.delete(this);
            return;
        }

        if (isCarcassDecayed() && carcassHasFungi()) {
            decayedCarcassFungiToFungi(world);
            return;
        } else if (isCarcassDecayed()) {
            world.delete(this);
            return;
        }
    }

    public void takeBite() {
        if (meat > 0) {
            meat = meat - 1;
        }
    }

    public int getMeat() {
        return meat;
    }

    public boolean isCarcassEatenUp() {
        if (meat <= 0) {
            return true;
        }
        return false;
    }

    private int carcassDecay() {
        decay = decay + 1;
        return decay;
    }

    private boolean isCarcassDecayed() {
        if (decay >= maxDecay) {
            return true;
        }
        return false;
    }

    private boolean carcassHasFungi() {
        return hasFungi;
    }

    private void decayedCarcassFungiToFungi(World world) {
            Location l = world.getLocation(this);

            // delete fjerner det inficerede ådsel helt fra verdenen, og tilføjer en svamp
                world.delete(this);
                world.setTile(l, new Fungi(large));
    }

    public void infectCarcass() {
        hasFungi = true;
    }
}