package Food;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World;

import java.awt.Color;

public class Carcass implements Actor, DynamicDisplayInformationProvider{
    private int decay;
    private int age;
    private int meat;

    public Carcass(int meat) {
        this.decay = 20;
        this.age = 0;
        this.meat = meat;
    }
    
    @Override
    public DisplayInformation getInformation() {
        if (meat == 5) {
            return new DisplayInformation(Color.ORANGE, "carcass");
        } else {
            return new DisplayInformation(Color.ORANGE, "carcass-small");
        }
    }

    @Override 
    public void act(World world) {
        if (isCarcassEatenUp()) {
            world.delete(this);
        }
    }

    public void takeBite() {
        if (meat > 0) {
            meat = meat - 1;
        }
    }

    public boolean isCarcassEatenUp() {
        if (meat <= 0) {
            return true;
        }
        return false;
    }
}
