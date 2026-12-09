package Food;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Animals.Rabbit;
import itumulator.world.Location;
import itumulator.world.World;

class TestGrass {

    private World world;
    private Location center;
    private Grass grass;

    @BeforeEach
    void setUp() {
        world = new World(10);
        grass = new Grass();
        center = new Location(5, 5);
        world.setTile(center, grass);
        world.setCurrentLocation(center);
    }

    @Test
    void grassSpread() {
        for (int i = 0; i < 100; i++) {
            grass.act(world);
        }

        assertTrue(countGrass() > 1, "Græsset burde have spredt");
    }

    private int countGrass() {
        int count = 0;
        int size = world.getSize();
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                Location l = new Location(x, y);
                if (world.containsNonBlocking(l) && world.getNonBlocking(l) instanceof Grass) {
                    count++;
                }
            }
        }

        return count;
    }

    @Test
    void grassIsNonBlocking() {
        Rabbit rabbit = new Rabbit();
        world.setTile(center, rabbit);

        assertSame(rabbit, world.getTile(center), "Kaninen burde stå på feltet");
        assertSame(grass, world.getNonBlocking(center), "Da græs er NonBlocking, burde græsset stadig ligge under kaninen");
    }

    @Test
    void grassDoesNotOverwrite() {
        Grass grass2 = new Grass();
        Location neighbour = new Location(5, 6);
        world.setTile(neighbour, grass2);

        for (int i = 0; i < 100; i++) {
            grass.act(world);
        }

        assertTrue(world.contains(grass2), "Det oprindelige græs på nabofeltet burde stadig findes");
        assertSame(grass2, world.getNonBlocking(neighbour), "Der burde ikke kunne vokse nyt græs oven på eksisterende græs");
    }

    @Test
    void grassDoesNotSpreadWhenSurrounded() {
        for (Location l : world.getSurroundingTiles(center)) {
            world.setTile(l, new Grass());
        }

        int before = countGrass();

        for (int i = 0; i < 100; i++) {
            grass.act(world);
        }

        int after = countGrass();

        assertEquals(before, after, "Græs kan ikke sprede sig, når der allerede er græs på alle de omkringliggende felter");
    }

    @Test
    void grassSpreadsToNeighbour() {
        for (int i = 0; i < 100; i++) {
            grass.act(world);
        }

        int neighbourGrass = 0;

        for (Location l : world.getSurroundingTiles(center)) {
            if (world.containsNonBlocking(l) && world.getNonBlocking(l) instanceof Grass) {
                neighbourGrass++;
            }
        }

        assertTrue(neighbourGrass > 0, "Græs burde sprede sig til mindst et af de omkringliggende felter");
        assertEquals(neighbourGrass + 1, countGrass(), "Græsset burde kun sprede sig til nabofelterne og ikke længere");
    }
}