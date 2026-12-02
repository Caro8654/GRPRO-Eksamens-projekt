package Fungus;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.World;
import itumulator.world.Location;
import Food.Carcass;


// Tests for Fungi. Hver test opretter en ny verden i setUp()
public class TestFungi {
    private World world;
    private Location center;

    // ------------------- setUp() kører før hver test -------------------------------
    @BeforeEach
    void setUp() {
        // Verden på 10x10, og svampen placeres midt i den på (5,5) i de enkelte tests
        world = new World(10);
        center = new Location(5, 5);
        world.setCurrentLocation(center);
    }

    // Stor svamp har maxAge 20, så efter 20 skridt skal den være død og fjernet
    @Test
    void largeFungiDies() {
        Fungi fungi = new Fungi(true);
        world.setTile(center, fungi);

        for (int i = 0; i < 20 && world.contains(fungi); i++) {
            fungi.act(world);
        }

        assertFalse(world.contains(fungi), "Den store svamp er ikke død efter 20 skridt");
    }

    // Lille svamp har maxAge 10, så efter 10 skridt skal den være død og fjernet
    @Test
    void smallFungiDies() {
        Fungi fungi = new Fungi(false);
        world.setTile(center, fungi);

        for (int i = 0; i < 10 && world.contains(fungi); i++) {
            fungi.act(world);
        }

        assertFalse(world.contains(fungi), "Den lille svamp er ikke død efter 10 skridt");
    }

    // Unhappy test: svampen må ikke dø før den har nået sin maxAge
    @Test
    void largeFungiSurvivesBeforeMaxAge() {
        Fungi fungi = new Fungi(true);
        world.setTile(center, fungi);

        for (int i = 0; i < 19; i++) {
            fungi.act(world);
        }

        assertTrue(world.contains(fungi), "Den store svamp burde stadig leve efter 19 skridt");
    }

    // Unhappy test: den lille svamp må heller ikke dø for tidligt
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
    void fungiSpreadsToOtherCarcass() {
        Fungi fungi = new Fungi(true);
        world.setTile(center, fungi);

        Carcass carcass1 = new Carcass(10, false);
        world.setTile(new Location(5,6), carcass1);

        Carcass carcass2 = new Carcass(10, false);
        world.setTile(new Location(5,7), carcass2);

        Carcass carcass3 = new Carcass(10, false);
        world.setTile(new Location(5,8), carcass3);

        fungi.act(world);

        assertTrue(carcass1.carcassHasFungi(), "Fungi burde kunne smitte omkringliggende carcass med radius 3");
        assertTrue(carcass2.carcassHasFungi(), "Fungi burde kunne smitte omkringliggende carcass med radius 3");
        assertTrue(carcass3.carcassHasFungi(), "Fungi burde kunne smitte omkringliggende carcass med radius 3");
    }

    @Test 
    void fungiDoesNotSpreadToMoreThan3Radius() {
        Fungi fungi = new Fungi(true);
        world.setTile(center, fungi);

        Carcass carcass = new Carcass(10, false);
        world.setTile(new Location(5,9), carcass);

        fungi.act(world);

        assertFalse(carcass.carcassHasFungi(), "Fungi burde ikke kunne smitte ådsler der er mere en 3 radius væk");
    }
}