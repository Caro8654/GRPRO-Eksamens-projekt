package Animals;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Home.WolfHole;

public class TestWolfPack {
    private Wolf wolf;
    private WolfPack wolfpack;
    private WolfHole wolfhole;

    @BeforeEach
    void setUp() {
        wolfpack = new WolfPack();
        wolf = new Wolf(wolfpack);
        wolfhole = new WolfHole();
    }

    @Test
    void oneMember() {
        assertEquals(1, wolfpack.getMembers().size(), "Der bør være 1 ulv i ulveflokken");

    }

    @Test
    void removeMember() {
        wolfpack.removeMember(wolf);
        assertEquals(0, wolfpack.getMembers().size(), "der bør ikke være nogen ulv i flokken da den burde være fjernet");
    }

    @Test
    void multipleMembers() {
        wolf = new Wolf(wolfpack);
        assertEquals(2, wolfpack.getMembers().size(), "Der bør være 2 ulve i flokken, da der er blevet tilføjet 2");
    }

    @Test
    void noWolfHole() {
        assertNull(wolfpack.getWolfHole(), "Der burde ikke være nogle ulvehuller");
    }

    @Test
    void setWolfHole() {
        wolfpack.setWolfHole(wolfhole);
        assertSame(wolfhole, wolfpack.getWolfHole(), "Ulvehullet bør høre til flokken");
    }

}