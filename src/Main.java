import java.io.FileNotFoundException;

import itumulator.executable.Program;

/**
 * Klasse, som fungerer som programmets startpunkt.
 * Indlæser en inputfil, viser verdenen grafisk
 * og starter simulationen.
 */
public class Main {

    public static void main(String[] args){
        
        try{
            Program p = WorldLoader.load("week-3/t3-2ab.txt");

            p.show();

            p.simulate();

        } catch (FileNotFoundException e) {
            System.out.println("File not found");
        }
    }
}