package epic.modele;

import epic.shared.Contrats;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Structure Héros de l'étape 0 (mock). Sera remplacée par la vraie classe de A.
 * <p>
 * Ce que E exige de la vraie classe : {@code getId, getNom, getClasse, getNiveau/setNiveau, getXp/setXp,
 * getPvActuels/setPvActuels, getPvMax/setPvMax, getMagieActuelle/setMagieActuelle, getMagieMax,
 * getEffetsActifs, getModificateur(Caracteristique)} et un {@link Inventaire} accessible par {@code getInventaire()}
 * (qui remplace l'ancienne liste d'objets + les deux identifiants d'équipement).
 */
public class Heros {
    private String id;
    private String nom;
    private String espece;
    private ClasseHeros classe;
    private final Map<Caracteristique, Integer> caracteristiques = new EnumMap<>(Caracteristique.class);
    private int niveau = 1;
    private int xp = 0;
    private int pvActuels;
    private int pvMax;
    private int magieActuelle;
    private int magieMax;
    private final Inventaire inventaire = new Inventaire();
    private final List<EffetTemporaire> effetsActifs = new ArrayList<>();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEspece() { return espece; }
    public void setEspece(String espece) { this.espece = espece; }
    public ClasseHeros getClasse() { return classe; }
    public void setClasse(ClasseHeros classe) { this.classe = classe; }
    public Map<Caracteristique, Integer> getCaracteristiques() { return caracteristiques; }
    public int getNiveau() { return niveau; }
    public void setNiveau(int niveau) { this.niveau = niveau; }
    public int getXp() { return xp; }
    public void setXp(int xp) { this.xp = xp; }
    public int getPvActuels() { return pvActuels; }
    public void setPvActuels(int pvActuels) { this.pvActuels = pvActuels; }
    public int getPvMax() { return pvMax; }
    public void setPvMax(int pvMax) { this.pvMax = pvMax; }
    public int getMagieActuelle() { return magieActuelle; }
    public void setMagieActuelle(int magieActuelle) { this.magieActuelle = magieActuelle; }
    public int getMagieMax() { return magieMax; }
    public void setMagieMax(int magieMax) { this.magieMax = magieMax; }
    public Inventaire getInventaire() { return inventaire; }
    public List<EffetTemporaire> getEffetsActifs() { return effetsActifs; }

    /** Modificateur de la caractéristique (§3 du PDF). */
    public int getModificateur(Caracteristique caracteristique) {
        return Contrats.getModificateur(caracteristiques.get(caracteristique));
    }
}
