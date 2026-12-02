package Animals;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.World;
import itumulator.world.Location;
import Home.WolfHole;
import Food.Carcass;

// Tests for Wolf. Hver test opretter en ny verden, en ny flok og en ny ulv i setUp()
public class TestWolf {
    private World world;
    private Location center;
    private Wolf wolf;
    private WolfPack pack;

    // ------------------- setUp() kører før hver test -------------------------------
    @BeforeEach
    void setUp() {
        // Verden på 10x10, og ulven starter midt i den på (5,5)
        world = new World(10);
        center = new Location(5, 5);
        world.setCurrentLocation(center);
        // Ulven skal have en flok (WolfPack), før den kan oprettes
        pack = new WolfPack();
        wolf = new Wolf(pack);
        world.setTile(center, wolf);
    }


    // Kaninen står på et nabofelt. Efter ét skridt skal den være væk fra verdenen
    @Test
    void wolfHuntsRabbit() {
        Rabbit rabbit = new Rabbit();
        world.setTile(new Location(5,4), rabbit);
        wolf.act(world);

        assertFalse(world.contains(rabbit), "Ulven har ikke jagtet og dræbt kaninen");
    }

    @Test 
    void wolfEatsCarcass() {
        Carcass carcass = new Carcass(5, false);
        world.setTile(new Location(5,4), carcass);

        wolf.eatCarcass(world);

        assertEquals(4, carcass.getMeat(), "Ulven burde have taget en bid af ådslet");
    }


    // Ulven har en maxAge, så efter 100 skridt skal den være død og fjernet
    @Test
    void wolfDies() {
        for (int i = 0; i < 100 && world.contains(wolf); i++) {
            wolf.act(world);
        }

        assertFalse(world.contains(wolf), "Ulven er ikke død");
    }

    // Ulven skal på et tidspunkt stå et andet sted end midten
    @Test
    void wolfMoves() {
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


    // Ulven skal have gravet et hul inden for 90 skridt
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

    // Hjælpemetode: tæller ulvehuller ved at gå alle felter i verdenen igennem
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


    // Nat: ulven går ned i sit hul og bliver fjernet fra verdenen (isRemoved)
    @Test
    void wolfGoesIntoHoleAtNight() {
        wolf.buildWolfHole(world);

        world.setNight();
        wolf.act(world);

        assertTrue(wolf.isRemoved(), "Ulven er ikke gået ned i sit hul");
    }

    // Ulven graver et hul, går ned i det om natten og skal komme op igen om dagen
    @Test
    void wolfWakesUpWhenDay() {
        for (int i = 0; i < 90 && countHoles() == 0; i++) {
            wolf.act(world);
        }

        world.setNight();
        wolf.act(world);

        // Tjekker først at ulven er nede i hullet, ellers giver resten af testen ikke mening
        assertTrue(wolf.isRemoved(), "Ulven er ikke gået ned i sit hul, så testen kan ikke foretages");

        world.setDay();
        wolf.act(world);

        assertFalse(wolf.isRemoved(), "Ulven er ikke vågnet om dagen");
    }


    // Happy test: begge ulve aldres 20 skridt, og går derefter ned i flokkens hul
    @Test
    void wolfCanReproduceWithAdultMemberInHole() {
        Wolf wolf2 = new Wolf(pack);

        world.setTile(new Location(6, 5), wolf2);
        
        for (int i = 0; i < 20; i++) {
            wolf.act(world);
            wolf2.act(world);
        }

        // Flokken får et hul, og begge ulve sættes til at være nede i det
        pack.setWolfHole(new WolfHole());

        wolf.setRemoved(true);
        wolf2.setRemoved(true);

        assertTrue(wolf.canReproduce(world), "Ulven burde kunne formere sig med en voksen nabo");
    }

    //Unhappy test
    // wolf2 er nyoprettet og har alder 0, så den er en baby
    @Test
    void wolfCannotReproduceWithBabyMemberInHole() {
        Wolf wolf2 = new Wolf(pack);
        world.setTile(new Location(6, 5), wolf2);

        pack.setWolfHole(new WolfHole());

        wolf.setRemoved(true);
        wolf2.setRemoved(true);

        assertFalse(wolf.canReproduce(world), "Ulven burde ikke kunne formere sig med en baby nabo");
    }

    // Efter giveBirth skal der være 2 ulve i verdenen
    @Test
    void wolfGivesBirth() {
        // Flokken skal have et hul, som ungen kan blive født i
        WolfHole hole = new WolfHole();
        world.setTile(center, hole);
        pack.setWolfHole(hole);

        wolf.giveBirth(world);

        assertEquals(2, countWolfs(), "Kaninen bø have født en unge, så der er 2 kaniner");
    }

    // Hjælpemetode: tæller ulve ved at gå alle felter i verdenen igennem
    private int countWolfs() {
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


    // wolf2 står tæt på (5,4), og wolf3 langt væk (0,0). Den tætteste skal findes
    @Test 
    void nearestPackmemberIsClosest() {
        Wolf wolf2 = new Wolf(pack);
        world.setTile(new Location(5,4), wolf2);

        Wolf wolf3 = new Wolf(pack);
        world.setTile(new Location(0,0), wolf3);

        assertEquals(new Location(5,4), wolf.nearestPackMember(world), "Ulvene finder ikke den tætteste i flokken");
    }

    // Ikke skrevet endnu
    @Test 
    void wolfMovesTowardsClosestPackMember() {

    }

    // Ulve fra to forskellige flokke kæmper, og præcis én af dem skal være væk bagefter
    @Test 
    void wolvesFromDifferentPacksFight() {
        WolfPack pack2 = new WolfPack();
        Wolf wolf2 = new Wolf(pack2);
        world.setTile(new Location(5, 4), wolf2);

        wolf.act(world);

        // != er true, hvis kun den ene af de to stadig er i verdenen
        assertTrue(world.contains(wolf) != world.contains(wolf2), "Ulve fra 2 forskellige flokke kæmper ikke");
    }

    @Test 
    void deadWolfIsRemovedFromPack() {
        for (int i = 0; i < 50; i++) {
            wolf.act(world);
        }

        assertFalse(pack.getMembers().contains(wolf), "Ulven bør fjernes fra flokken når den dør");
    }
}