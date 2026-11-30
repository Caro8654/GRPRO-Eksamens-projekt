package Animals;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.World;
import itumulator.world.Location;

import Home.WolfHole;

public class TestWolf {
    private World world;
    private Location center;
    private Wolf wolf;
    private WolfPack pack;

    @BeforeEach
    void setUp() {
        world = new World(10);
        center = new Location(5, 5);
        world.setCurrentLocation(center);
        pack = new WolfPack();
        wolf = new Wolf(pack);
        world.setTile(center, wolf);
    }

    @Test
    void wolfEatsRabbit() {
        Rabbit rabbit = new Rabbit();
        world.setTile(new Location(5,4), rabbit);
        wolf.act(world);

        assertFalse(world.contains(rabbit), "Ulven har ikke spist kaninen");
    }

    @Test
    void rabbitDies() {
        for (int i = 0; i < 100 && world.contains(wolf); i++) {
            wolf.act(world);
        }

        assertFalse(world.contains(wolf), "Ulven er ikke død");
    }

    @Test
    void rabbitMoves() {
        boolean moved = false;
        for (int i = 0; i < 90 && world.contains(wolf); i++) {
            wolf.act(world);

            if (!world.getLocation(wolf).equals(center)) {
                moved = true;
                break;
            }
        }

        assertTrue(moved, "Ulven bevæger sig ikke");
    }

    @Test
    void wolfDigsHole() {
        boolean dug = false;

        for (int i = 0; i < 90 && world.contains(wolf); i++) {
            wolf.act(world);

            if (countHoles() > 0) {
                dug = true;
                break;
            }
        }

        assertTrue(dug, "Ulven har ikke gravet et hul efter 100 skridt");
    }

    private int countHoles() {
        int count = 0;
        int size = world.getSize();
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                Location l = new Location(x, y);
                if (world.containsNonBlocking(l) && world.getNonBlocking(l) instanceof WolfHole) {
                    count++;
                }
            }
        }

        return count;
    }

    @Test
    void wolfGoesIntoHoleAtNight() {
        wolf.buildWolfHole(world);

        world.setNight();
        wolf.act(world);

        assertTrue(wolf.isRemoved(), "Ulven er ikke gået ned i sit hul");
    }

    @Test
    void rabbitWakesUpWhenDay() {
        for (int i = 0; i < 90 && countHoles() == 0; i++) {
            wolf.act(world);
        }

        world.setNight();
        wolf.act(world);

        assertTrue(wolf.isRemoved(), "Ulven er ikke gået ned i sit hul, så testen kan ikke foretages");

        world.setDay();
        wolf.act(world);

        assertFalse(wolf.isRemoved(), "Ulven er ikke vågnet om dagen");
    }

    @Test
    void wolfCanReproduceWithAdultMemberInHole() {
        Wolf wolf2 = new Wolf(pack);

        world.setTile(new Location(6, 5), wolf2);
        
        for (int i = 0; i < 20; i++) {
            wolf.act(world);
            wolf2.act(world);
        }

        pack.setWolfHole(new WolfHole());

        wolf.setRemoved(true);
        wolf2.setRemoved(true);

        assertTrue(wolf.canReproduce(world), "Ulven burde kunne formere sig med en voksen nabo");
    }

    //Unhappy test
    @Test
    void wolfCanReproduceWithBabyMemberInHole() {
        Wolf wolf2 = new Wolf(pack);
        world.setTile(new Location(6, 5), wolf2);

        pack.setWolfHole(new WolfHole());

        wolf.setRemoved(true);
        wolf2.setRemoved(true);

        assertFalse(wolf.canReproduce(world), "Ulven burde ikke kunne formere sig med en baby nabo");
    }

    @Test
    void wolfGivesBirth() {
        WolfHole hole = new WolfHole();
        world.setTile(center, hole);
        pack.setWolfHole(hole);

        wolf.giveBirth(world);

        assertEquals(2, countRabbits(), "Kaninen bø have født en unge, så der er 2 kaniner");
    }

    private int countRabbits() {
        int count = 0;
        int size = world.getSize();
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                Location l = new Location(x, y);
                if (world.getTile(l) instanceof Wolf) {
                    count++;
                }
            }
        }

        return count;
    }

    @Test 
    void nearestPackmemberIsClosest() {
        Wolf wolf2 = new Wolf(pack);
        world.setTile(new Location(5,4), wolf2);

        Wolf wolf3 = new Wolf(pack);
        world.setTile(new Location(0,0), wolf3);

        assertEquals(new Location(5,4), wolf.nearestPackMember(world), "Ulvene finder ikke den tætteste i flokken");
    }

    @Test 
    void wolfMovesTowardsClosestPackMember() {

    }

    @Test 
    void wolvesFromDifferentPacksFight() {
        WolfPack pack2 = new WolfPack();
        Wolf wolf2 = new Wolf(pack2);
        world.setTile(new Location(5, 4), wolf2);

        wolf.act(world);

        assertTrue(world.contains(wolf) != world.contains(wolf2), "Ulve fra 2 forskellige flokke kæmper ikke");
    }
}
