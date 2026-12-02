package Fungus;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import Food.Carcass;

import itumulator.world.World;
import itumulator.world.Location;

// Tests for Fungi. Hver test opretter en ny verden i setUp()
public class TestFungi {
    private World world;
    private Location center;

    // ------------------- setUp() kører før hver test
    // -------------------------------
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
    void fungiSpreadsTest() {
        Fungi fungi = new Fungi(false);
        Carcass carcass = new Carcass(10, false);

        world.setTile(center, fungi);
        world.setTile(new Location(6, 5), carcass);

        fungi.act(world);

        assertTrue(carcass.carcassHasFungi());
    }

    @Test
    void fungiDoesNotSpreadTest() {
        Fungi fungi = new Fungi(false);
        Carcass carcass = new Carcass(10, false);

        world.setTile(center, fungi);
        world.setTile(new Location(5, 9), carcass);

        fungi.act(world);

        assertFalse(carcass.carcassHasFungi());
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

        assertTrue(carcass.carcassHasFungi());
        assertTrue(carcass2.carcassHasFungi());
    }
}