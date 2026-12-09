package Food;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;
import itumulator.world.World;

class TestBerry {

    private World world;
    private Location center;
    private Berry berry;

    @BeforeEach
    void setUp() {
        world = new World(10);
        center = new Location(5, 5);
        world.setCurrentLocation(center);
        berry = new Berry();
        world.setTile(center, berry);
    }

    @Test
    void berryRipe() {
        assertFalse(berry.hasBerries(), "Busken bør ikke allerede have bær");
        for (int i = 0; i < 10; i++) {
            berry.act(world);
        }

        assertTrue(berry.hasBerries(), "Busken burde have bær nu");
    }

    @Test
    void berryHasBeenEaten() {
        for (int i = 0; i < 10; i++) {
            berry.act(world);
        }

        assertTrue(berry.hasBerries(), "Busken bør have bær nu");

        berry.eatBerrie();

        assertFalse(berry.hasBerries(), "Buskens bær burde være spist, og der bør dermed ikke være nogle");
    }

    @Test
    void berryRegrows() {
        for (int i = 0; i < 10; i++) {
            berry.act(world);
        }

        assertTrue(berry.hasBerries(), "Busken burde have bær nu");

        berry.eatBerrie();

        assertFalse(berry.hasBerries(), "Busken bør ikke have bær, da de burde være blevet spist");

        for (int i = 0; i < 10; i++) {
            berry.act(world);
        }
        assertTrue(berry.hasBerries(), "Busken burde have groet bærerne tilbage");
    }
}
