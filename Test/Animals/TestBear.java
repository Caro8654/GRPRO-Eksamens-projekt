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
import Food.Carcass;

// Tests for Bear. Hver test opretter en ny verden og en ny bjørn i setUp()
public class TestBear {
    private World world;
    private Location center;
    private Bear bear;

    // ------------------- setUp() kører før hver test
    // -------------------------------
    @BeforeEach
    void setUp() {
        // Verden på 10x10, og bjørnen starter midt i den på (5,5)
        world = new World(10);
        center = new Location(5, 5);
        world.setCurrentLocation(center);
        bear = new Bear();
        world.setTile(center, bear);
    }

    // Kaninen står på et nabofelt. Efter ét skridt skal den være væk fra verdenen
    @Test
    void bearHuntsRabbit() {
        Rabbit rabbit = new Rabbit();
        world.setTile(new Location(5, 4), rabbit);
        bear.act(world);

        assertFalse(world.contains(rabbit), "Bjørnen har ikke jagtet og dræbt kaninen");
    }

    // Ulven skal have en flok (WolfPack), før den kan oprettes
    @Test
    void bearHunstWolf() {
        WolfPack pack = new WolfPack();
        Wolf wolf = new Wolf(pack);
        world.setTile(new Location(5, 4), wolf);
        bear.act(world);

        assertFalse(world.contains(wolf), "Bjørnen har ikke jagtet og dræbt ulven");
    }

    @Test
    void bearEatsCarcass() {
        Carcass carcass = new Carcass(5, false);
        world.setTile(new Location(5, 4), carcass);

        bear.eatCarcass(world);

        assertEquals(4, carcass.getMeat(), "Bjørnen burde have taget en bid af ådslet");
    }

    // Græsset skal slettes fra verdenen, når bjørnen har spist det
    @Test
    void bearEatsGrass() {
        Grass grass = new Grass();
        world.setTile(new Location(5, 5), grass);
        bear.act(world);

        assertFalse(world.contains(grass), "Bjørnen har ikke spist græsset");
    }

    // Busken bliver stående i verdenen, men bærrene nulstilles, når bjørnen har
    // spist dem
    @Test
    void bearEatsBerry() {
        Berry berry = new Berry();
        world.setTile(new Location(5, 4), berry);

        // Lad bærrene modne (maxRipe = 10), ellers spiser bjørnen dem ikke
        for (int i = 0; i < 10; i++) {
            berry.act(world);
        }
        assertTrue(berry.hasBerries(), "Bærrene burde være modne, før bjørnen spiser dem");

        bear.act(world);

        assertTrue(world.contains(berry), "Busken burde stadig stå i verdenen");
        assertFalse(berry.hasBerries(), "Bjørnen har ikke spist bærrene");
    }

    // Bjørnen har maxAge 100, så efter 100 skridt skal den være død og fjernet
    @Test
    void bearDies() {
        for (int i = 0; i < 100 && world.contains(bear); i++) {
            bear.act(world);
        }

        assertFalse(world.contains(bear), "Bjørnen er ikke død");
    }

    // Bjørnen skal på et tidspunkt stå et andet sted end midten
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

    // Nat: bjørnen skal sove. Dag: bjørnen skal vågne igen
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

    // Happy test: bear2 aldres 20 skridt langt væk, og flyttes derefter ved siden
    // af bear
    @Test
    void bearCanReproduceWithAdultNeighbour() {
        Bear bear2 = new Bear();
        world.setTile(new Location(0, 0), bear2);
        for (int i = 0; i < 20; i++) {
            bear2.act(world);
        }

        // remove tager den væk fra feltet uden at slette den, så den beholder sin alder
        world.remove(bear2);
        world.setTile(new Location(6, 5), bear2);

        assertTrue(bear.canReproduce(world), "Bjørnen burde kunne formere sig med en voksen nabo");
    }

    // Unhappy test
    // bear2 er nyoprettet og har alder 0, så den er en baby
    @Test
    void bearCannotReproduceWithBabyNeighbour() {
        Bear bear2 = new Bear();
        world.setTile(new Location(6, 5), bear2);

        assertFalse(bear.canReproduce(world), "Bjørnen burde ikke kunne formere sig med en baby nabo");
    }

    // Efter giveBirth skal der være 2 bjørne i verdenen
    @Test
    void bearGivesBirth() {
        bear.giveBirth(world);

        assertEquals(2, countBears(), "Bjørnen bør have født en unge, så der er 2 bjørne");
    }

    // Tæller bjørne ved at gå alle felter i verdenen igennem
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