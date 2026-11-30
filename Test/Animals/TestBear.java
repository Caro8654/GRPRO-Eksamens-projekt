package Animals;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.World;
import itumulator.world.Location;
import Food.Grass;
import Food.Berry;


public class TestBear {
    private World world;
    private Location center;
    private Bear bear;

    @BeforeEach
    void setUp() {
        world = new World(10);
        center = new Location(5, 5);
        world.setCurrentLocation(center);
        bear = new Bear();
        world.setTile(center, bear);
    }

    @Test
    void bearEatsRabbit() {
        Rabbit rabbit = new Rabbit();
        world.setTile(new Location(5,4), rabbit);
        bear.act(world);

        assertFalse(world.contains(rabbit), "Bjørnen har ikke spist kaninen");
    }

    @Test
    void bearEatsWolf() {
        WolfPack pack = new WolfPack();
        Wolf wolf = new Wolf(pack);
        world.setTile(new Location(5,4), wolf);
        bear.act(world);

        assertFalse(world.contains(wolf), "Bjørnen har ikke spist ulven");
    }

    @Test
    void bearEatsGrass() {
        Grass grass = new Grass();
        world.setTile(new Location(5,4), grass);
        bear.act(world);

        assertFalse(world.contains(grass), "Bjørnen har ikke spist græsset");
    }

    @Test
    void bearEatsBerry() {
        Berry berry = new Berry();
        world.setTile(new Location(5,4), berry);
        bear.act(world);

        assertTrue(world.contains(berry), "Bjørnen har ikke spist bærne");
    }

    @Test
    void bearDies() {
        for (int i = 0; i < 100 && world.contains(bear); i++) {
            bear.act(world);
        }

        assertFalse(world.contains(bear), "Bjørnen er ikke død");
    }

    @Test
    void bearMoves() {
        boolean moved = false;
        for (int i = 0; i < 90 && world.contains(bear); i++) {
            bear.act(world);

            if (!world.getLocation(bear).equals(center)) {
                moved = true;
                break;
            }
        }

        assertTrue(moved, "Bjørnen bevæger sig ikke");
    }



   @Test
void bearSleepsAtNightAndWakesUpWhenDay() {
    // Lad bjørnen leve lidt, så den får sat sit territorium
    bear.act(world);

    world.setNight();
    bear.act(world);
    assertTrue(bear.isAsleep(), "Bjørnen sover ikke om natten");

    world.setDay();
    bear.act(world);
    assertFalse(bear.isAsleep(), "Bjørnen er ikke vågnet om dagen");
}

    @Test
    void bearCanReproduceWithAdultNeighbour() {
        Bear bear2 = new Bear();
        world.setTile(new Location(0, 0), bear2);
        for (int i = 0; i < 20; i++) {
            bear2.act(world);
        }

        world.remove(bear2);
        world.setTile(new Location(6, 5), bear2);

        assertTrue(bear.canReproduce(world), "Bjørnen burde kunne formere sig med en voksen nabo");
    }

    //Unhappy test
    @Test
    void bearCannotReproduceWithBabyNeighbour() {
        Bear bear2 = new Bear();
        world.setTile(new Location(6, 5), bear2);

        assertFalse(bear.canReproduce(world), "Bjørnen burde ikke kunne formere sig med en baby nabo");
    }

    @Test
    void bearGivesBirth() {
        bear.giveBirth(world);

        assertEquals(2, countBears(), "Bjørnen bør have født en unge, så der er 2 bjørne");
    }

    private int countBears() {
        int count = 0;
        int size = world.getSize();
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                Location l = new Location(x, y);
                if (world.getTile(l) instanceof Bear) {
                    count++;
                }
            }
        }

        return count;
    }




}
