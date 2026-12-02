package Animals;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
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
void oneMemberTest() {
    assertEquals(1, wolfpack.getMembers().size());

}   
@Test
void removeMemberTest() {
wolfpack.removeMember(wolf);
assertEquals(0, wolfpack.getMembers().size());
}

@Test
void multipleMembersTest() {
Wolf wolf2 = new Wolf(wolfpack);
assertEquals(2, wolfpack.getMembers().size());
}
@Test
void noWolfHoleTest() {
    assertNull(wolfpack.getWolfHole());
}

@Test
void setWolfHoleTest() {
    wolfpack.setWolfHole(wolfhole);
    assertSame(wolfhole, wolfpack.getWolfHole());
}

}