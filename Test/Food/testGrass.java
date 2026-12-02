package Food;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import Animals.Rabbit;
import itumulator.world.Location;
import itumulator.world.World;

class testGrass {

    @Test
    void grassSpread() {
        int size = 10;
        World w = new World(10);
        Grass grass = new Grass();
        Location start = new Location(2, 2);
        w.setTile(start, grass);
        w.setCurrentLocation(start);

        for (int i = 0; i < 1000; i++) {
            grass.act(w);
        }

        assertTrue(countGrass(w, size) > 1, "Græsset burde have spredt sig efter 100 skridt");
    }

    private int countGrass(World w, int size) {
        int count = 0;
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                Location l = new Location(x, y);
                if (w.containsNonBlocking(l) && w.getNonBlocking(l) instanceof Grass) {
                    count++;
                }
            }
        }

        return count;
    }

    @Test
    void grassIsNonBlockingTest() {
        World w = new World(10);
        Grass grass = new Grass();
        Location start = new Location(5, 5);
        Rabbit rabbit = new Rabbit();
        w.setTile(start, grass);
        w.setTile(start, rabbit);
        w.contains(grass);
        w.contains(rabbit);
        assertTrue(w.contains(grass));
        assertTrue(w.contains(rabbit));
    }

    @Test
    void grassDoesNotOverwriteTest() {
        World w = new World(10);
        Grass grass1 = new Grass();
        Grass grass2 = new Grass();
        Location start = new Location(5, 5);
        Location neighbour = new Location(5, 6);
        w.setTile(start, grass1);
        w.setTile(neighbour, grass2);

        for (int i = 0; i < 1000; i++) {
            grass1.act(w);
        }
        assertTrue(w.contains(grass2));
        assertTrue(w.getNonBlocking(neighbour) == grass2);
    }

    @Test
    void grassDoesNotSpreadWhenSurroundedTest() {
        World w = new World(10);
        Grass grass = new Grass();
        Location start = new Location(5, 5);
        w.setTile(start, grass);

        for (Location l : w.getSurroundingTiles(start)) {
            w.setTile(l, new Grass());
        }

        int before = countGrass(w, 10);

        for (int i = 0; i < 1000; i++) {
            grass.act(w);
        }

        int after = countGrass(w, 10);

        assertTrue(before == after);
    }

    @Test
    void grassSpreadsToNeighbourTest() {
        World w = new World(10);
        Grass grass = new Grass();
        Location start = new Location(5, 5);
        w.setTile(start, grass);

        for (int i = 0; i < 1000; i++) {
            grass.act(w);
        }

        int neighbourGrass = 0;

        for (Location l : w.getSurroundingTiles(start)) {
            if (w.containsNonBlocking(l) &&
                    w.getNonBlocking(l) instanceof Grass) {
                neighbourGrass++;
            }
        }

        assertTrue(neighbourGrass > 0);
        assertTrue(countGrass(w, 10) == neighbourGrass + 1);
    }

}
