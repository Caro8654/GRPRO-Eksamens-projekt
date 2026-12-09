package Fungus;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import Food.Carcass;

import itumulator.world.World;
import itumulator.world.Location;

public class TestFungi {
    private World world;
    private Location center;


    @BeforeEach
    void setUp() {
        world = new World(10);
        center = new Location(5, 5);
        world.setCurrentLocation(center);
    }

    @Test
    void largeFungiDies() {
        Fungi fungi = new Fungi(true);
        world.setTile(center, fungi);

        for (int i = 0; i < 20 && world.contains(fungi); i++) {
            fungi.act(world);
        }

        assertFalse(world.contains(fungi), "Den store svamp er ikke død efter 20 skridt");
    }

    @Test
    void smallFungiDies() {
        Fungi fungi = new Fungi(false);
        world.setTile(center, fungi);

        for (int i = 0; i < 10 && world.contains(fungi); i++) {
            fungi.act(world);
        }

        assertFalse(world.contains(fungi), "Den lille svamp er ikke død efter 10 skridt");
    }

    @Test
    void largeFungiSurvivesBeforeMaxAge() {
        Fungi fungi = new Fungi(true);
        world.setTile(center, fungi);

        for (int i = 0; i < 19; i++) {
            fungi.act(world);
        }

        assertTrue(world.contains(fungi), "Den store svamp burde stadig leve efter 19 skridt");
    }

    @Test
    void smallFungiSurvivesBeforeMaxAge() {
        Fungi fungi = new Fungi(false);
        world.setTile(center, fungi);

        for (int i = 0; i < 9; i++) {
            fungi.act(world);
        }

        assertTrue(world.contains(fungi), "Den lille svamp burde stadig leve efter 9 skridt");
    }

    @Test
    void fungiSpreads() {
        Fungi fungi = new Fungi(false);
        Carcass carcass = new Carcass(10, false);

        world.setTile(center, fungi);
        world.setTile(new Location(6, 5), carcass);

        fungi.act(world);

        assertTrue(carcass.carcassHasFungi(), "Fungi burde have spredt sig til ådslet");
    }

    @Test
    void fungiDoesNotSpread() {
        Fungi fungi = new Fungi(false);
        Carcass carcass = new Carcass(10, false);

        world.setTile(center, fungi);
        world.setTile(new Location(5, 9), carcass);

        fungi.act(world);

        assertFalse(carcass.carcassHasFungi(), "Fungi burde have spredt sig til ådslet");
    }

    @Test
    void fungiSpreadsToMultipleCarcassesTest() {
        Fungi fungi = new Fungi(false);
        Carcass carcass = new Carcass(10, false);
        Carcass carcass2 = new Carcass(10, false);

        world.setTile(center, fungi);
        world.setTile(new Location(5, 6), carcass);
        world.setTile(new Location(5, 7), carcass2);

        fungi.act(world);

        assertTrue(carcass.carcassHasFungi() && carcass2.carcassHasFungi(), "Fungi burde have spredt sig til alle de omkringliggende ådsler");
    }
}