package Food;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World;

import java.awt.Color;

public class Carcass implements Actor, DynamicDisplayInformationProvider{
    private int decay;
    private int age;

    public Carcass() {
        this.decay = 20;
        this.age = 0;
    }
    
    @Override
    public DisplayInformation getInformation() {
        return new DisplayInformation(Color.ORANGE, "carcass");
    }

    @Override 
    public void act(World world) {

    }
}
