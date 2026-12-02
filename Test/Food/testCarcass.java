package Food;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;
import itumulator.world.World;
import Fungus.Fungi;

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

        carcass.act(world);

        assertFalse(world.contains(carcass), "Ådslet burde være væk, når alt kødet er spist");
    }

    @Test 
    void carcassDecaysAndDissapears() {
        for (int i = 0; i < 20; i++) {
            carcass.act(world);
        }

        assertFalse(world.contains(carcass), "Ådslet burde være væk, når kødet er decayed op");
    }

    @Test 
    void carcassWithFungiDecaysFasterAndDissapears() {
        world.delete(carcass);

        carcass = new Carcass(10, true);
        world.setTile(center, carcass);
        
        for (int i = 0; i < 10; i++) {
            carcass.act(world);
        }

        assertFalse(world.contains(carcass), "Ådslet med fungi burde være decayed of forsvundet på halv tid");
    }

    @Test 
    void carcassWithFungiBecomesAFungiWhenDecayed() {
        world.delete(carcass);

        carcass = new Carcass(10, true);
        world.setTile(center, carcass);

        for (int i = 0; i < 10; i++) {
            carcass.act(world);
        }

        Object thing = world.getTile(center);

        assertTrue(thing instanceof Fungi, "Ådslet med fungi burde blive til en svamp når ådslet er decayed");
    }

    @Test 
    void carcassWithoutFungiDontBecomeFungi() {
        for (int i = 0; i < 20; i++) {
            carcass.act(world);
        }

        Object thing = world.getTile(center);

        assertFalse(thing instanceof Fungi, "Ådslet uden fungi skal ikke sætte en fungi når den er decayed");
    }

    @Test 
    void largeCarcassGivesLargeFungi() {
        world.delete(carcass);

        carcass = new Carcass(10, true);
        world.setTile(center, carcass);

        for (int i = 0; i < 10; i++) {
            carcass.act(world);
        }

        Object thing = world.getTile(center);

        assertTrue(thing instanceof Fungi, "Ådslet med fungi burde blive til en svamp når ådslet er decayed");

        Fungi fungi = (Fungi) thing;
        assertEquals("fungi", fungi.getInformation().getImageKey(), "Et stort ådsel skal bliv til en stor svamp");
    }

    @Test 
    void smallCarcassGivedSmallFungi() {
        world.delete(carcass);

        carcass = new Carcass(5, true);
        world.setTile(center, carcass);

        for (int i = 0; i < 10; i++) {
            carcass.act(world);
        }

        Object thing = world.getTile(center);

        assertTrue(thing instanceof Fungi, "Ådslet med fungi burde blive til en svamp når ådslet er decayed");

        Fungi fungi = (Fungi) thing;
        assertEquals("fungi-small", fungi.getInformation().getImageKey(), "Et lille ådsel skal bliv til en lille svamp");
    }

    @Test 
    void infectedCarcassBeceomesFungi() {
        carcass.infectCarcass();

        for (int i = 0; i < 10; i++) {
            carcass.act(world);
        }

        Object thing = world.getTile(center);

        assertTrue(thing instanceof Fungi, "Ådsel der er blevet smitte med fungi skal også blive til en svamp når decayed");
    }
}
