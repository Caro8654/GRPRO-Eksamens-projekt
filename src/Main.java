import java.io.FileNotFoundException;

import itumulator.executable.Program;

/**
 * Klasse, som fungerer som programmets startpunkt.
 * Indlæser en inputfil, viser verdenen grafisk
 * og starter simulationen.
 */
public class Main {

    /**
     * Starter programmet ved at indlæse en inputfil gennem WorldLoader.
     * Viser verdenen grafisk og kører simulationen.
     * Hvis inputfilen ikke findes, udskrives en fejlbesked.
     *
     * @param args Kommandolinjeargumenter, som ikke anvendes i programmet.
     */
    public static void main(String[] args) {

        try {
            // Kalder load i WorldLoader, som læser inputfilen og opretter verdenen.
            Program p = WorldLoader.load("week-3/t3-2ab.txt");

            // Åbner vinduet, hvor verdenen vises grafisk
            p.show();

            // Starter simulationen.
            p.simulate();

            // Fanger fejlen, hvis input-filen ikke findes
        } catch (FileNotFoundException e) {
            System.out.println("File not found");
        }
    }
}