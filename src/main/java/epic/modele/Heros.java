package epic.modele;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Structure Héros de l'étape 0.1. ⚠ Sera remplacée par la vraie classe de A (garder les mêmes champs). */
public class Heros {
    private String id;
    private String nom;
    private String espece;
    private ClasseHeros classe;
    private Map<Caracteristique, Integer> caracteristiques = new EnumMap<>(Caracteristique.class);
    private int niveau = 1;
    private int xp = 0;
    private int pvActuels;
    private int pvMax;
    private int magieActuelle;
    private int magieMax;
    private List<Objet> inventaire = new ArrayList<>();
    private String armeEquipeeId;
    private String armureEquipeeId;
    private List<EffetTemporaire> effetsActifs = new ArrayList<>();

    public Heros() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEspece() { return espece; }
    public void setEspece(String espece) { this.espece = espece; }
    public ClasseHeros getClasse() { return classe; }
    public void setClasse(ClasseHeros classe) { this.classe = classe; }
    public Map<Caracteristique, Integer> getCaracteristiques() { return caracteristiques; }
    public void setCaracteristiques(Map<Caracteristique, Integer> c) { this.caracteristiques = c; }
    public int getNiveau() { return niveau; }
    public void setNiveau(int niveau) { this.niveau = niveau; }
    public int getXp() { return xp; }
    public void setXp(int xp) { this.xp = xp; }
    public int getPvActuels() { return pvActuels; }
    public void setPvActuels(int pv) { this.pvActuels = pv; }
    public int getPvMax() { return pvMax; }
    public void setPvMax(int pvMax) { this.pvMax = pvMax; }
    public int getMagieActuelle() { return magieActuelle; }
    public void setMagieActuelle(int m) { this.magieActuelle = m; }
    public int getMagieMax() { return magieMax; }
    public void setMagieMax(int m) { this.magieMax = m; }
    public List<Objet> getInventaire() { return inventaire; }
    public void setInventaire(List<Objet> inventaire) { this.inventaire = inventaire; }
    public String getArmeEquipeeId() { return armeEquipeeId; }
    public void setArmeEquipeeId(String id) { this.armeEquipeeId = id; }
    public String getArmureEquipeeId() { return armureEquipeeId; }
    public void setArmureEquipeeId(String id) { this.armureEquipeeId = id; }
    public List<EffetTemporaire> getEffetsActifs() { return effetsActifs; }
    public void setEffetsActifs(List<EffetTemporaire> e) { this.effetsActifs = e; }
}
