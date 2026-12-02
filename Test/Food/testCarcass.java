package Food;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;
import itumulator.world.World;

public class testCarcass {
    private World world;
    private Location center;
    private Carcass carcass;

    @BeforeEach 
    void setUp() {
        world = new World(10);
        center = new Location(5, 5);
        world.setCurrentLocation(center);
        carcass = new Carcass(10, false);
        world.setTile(center, carcass);
    }

    @Test 
    void takeBiteReduceMeat() {
        carcass.takeBite();

        assertEquals(9, carcass.getMeat(), "Ådslet burde have 9 køb tilbage");
    }

    @Test 
    void eatenUpCarcassDissapear() {
        for (int i = 0; i < 10; i++) {
            carcass.takeBite();
        }

        assertFalse(world.contains(carcass), "Ådslet burde være væk, når alt kødet er spist");
    }
}
