package Animals;

import java.util.ArrayList;
import Home.WolfHole;

// en flok er 2 ting:
// - En liste over de ulve, der er medlemmer af flokken
// - Et fælles hul (wolfHole), som alle flokkens ulve bruger
public class WolfPack {
    // Alle ulvene i flokken
    private ArrayList<Wolf> wolfPack = new ArrayList<>();
    // Flokkens fælles hul. Er null, indtil nogen har bygget et
    private WolfHole wolfHole;

    
    // Tilføjer en ulv til flokken
    public void addMember(Wolf wolf) {
        wolfPack.add(wolf);
    }

    // Fjerner en ulv fra flokken, fx når den dør
    public void removeMember(Wolf wolf) {
        wolfPack.remove(wolf);
    }

    // Returnerer listen over alle medlemmer
    public ArrayList<Wolf> getMembers() {
        return wolfPack;
    }


    // Returnerer flokkens hul (null, hvis flokken ikke har et)
    public WolfHole getWolfHole() {
        return wolfHole;
    }

    // Sætter flokkens hul. Bruges, når en ulv bygger et, og i testene
    public void setWolfHole(WolfHole wolfHole) {
        this.wolfHole = wolfHole;
    }
}