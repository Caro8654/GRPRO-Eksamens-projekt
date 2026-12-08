package Animals;

import java.util.ArrayList;
import Home.WolfHole;

/**
 * 
 * WolfPack er en klasse der dækker over egenskaberne af en ulveflok. En flok er
 * en liste over de ulve der er med i flokken, og har et fælles ulvehul
 * (wolfHole) som ulvene i flokken bruger.
 */

public class WolfPack {
    private ArrayList<Wolf> wolfPack = new ArrayList<>();
    private WolfHole wolfHole;

    /**
     * Metoden addMember tilføjer en ulv til en flok.
     * @param wolf den ulv der skal tilføjes til flokken.
     */
    public void addMember(Wolf wolf) {
        wolfPack.add(wolf);
    }

    /**
     * Metoden removeMember fjerner en ulv fra flokken.
     * @param wolf den ulv der skal fjernes fra flokken.
     */
    public void removeMember(Wolf wolf) {
        wolfPack.remove(wolf);
    }

    /**
     * Metoden getMembers returnere en liste over alle ulvene i en specifik flok.
     * @return listen med ulve i flokken.
     */
    public ArrayList<Wolf> getMembers() {
        return wolfPack;
    }

    /**
     * Metoden getWolfHole returnere flokkens ulvehul.
     * @return flokkens ulvehul.
     */
    public WolfHole getWolfHole() {
        return wolfHole;
    }

    /**
     * Metoden setWolfHole instantiere et specifikt ulvehul til dens flok.
     * @param wolfHole den specfikke ulvehul flokken skal sættes til.
     */
    public void setWolfHole(WolfHole wolfHole) {
        this.wolfHole = wolfHole;
    }
}