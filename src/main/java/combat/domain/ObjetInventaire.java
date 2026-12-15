package combat.domain;

import java.util.Set;
import java.util.UUID;

public class ObjetInventaire {
    private final String id;
    private final String cle;
    private final String nom;
    private final TypeObjet type;
    private final int nbDes;
    private final int facesDes;
    private final int bonusSoin;
    private final int classeArmure;
    private final String caracteristique;
    private final Set<String> classesAutorisees;

    public ObjetInventaire(String cle, String nom, TypeObjet type, int nbDes, int facesDes,
                           int bonusSoin, int classeArmure, String caracteristique,
                           Set<String> classesAutorisees) {
        if (cle == null || cle.isBlank() || nom == null || nom.isBlank() || type == null) {
            throw new IllegalArgumentException("Les informations de l'objet sont obligatoires.");
        }
        this.id = UUID.randomUUID().toString();
        this.cle = cle;
        this.nom = nom;
        this.type = type;
        this.nbDes = nbDes;
        this.facesDes = facesDes;
        this.bonusSoin = bonusSoin;
        this.classeArmure = classeArmure;
        this.caracteristique = caracteristique;
        this.classesAutorisees = classesAutorisees == null ? Set.of() : Set.copyOf(classesAutorisees);
    }

    public String getId() { return id; }
    public String getCle() { return cle; }
    public String getNom() { return nom; }
    public TypeObjet getType() { return type; }
    public int getNbDes() { return nbDes; }
    public int getFacesDes() { return facesDes; }
    public int getBonusSoin() { return bonusSoin; }
    public int getClasseArmure() { return classeArmure; }
    public String getCaracteristique() { return caracteristique; }
    public Set<String> getClassesAutorisees() { return classesAutorisees; }
}
