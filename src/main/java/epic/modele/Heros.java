package epic.modele;

import epic.shared.Contrats;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Heros {
    private final String id;
    private final String nom;
    private final String espece;
    private final ClasseHeros classe;
    private final Map<Caracteristique, Integer> caracteristiques = new EnumMap<>(Caracteristique.class);
    private final Inventaire inventaire = new Inventaire();
    private final List<EffetTemporaire> effetsActifs = new ArrayList<>();
    private PointsDeVie pointsDeVie;
    private PointsDeMagie pointsDeMagie;
    private int niveau = 1;
    private int xp = 0;

    public Heros(CreationHeros creation) {
        this.id = creation.id();
        this.nom = creation.nom();
        this.espece = creation.espece();
        this.classe = creation.classe();
        this.caracteristiques.putAll(creation.caracteristiques());
        this.pointsDeVie = PointsDeVie.complets(creation.pvMax());
        this.pointsDeMagie = PointsDeMagie.complets(creation.magieMax());
    }

    public String getId() { return id; }
    public String getNom() { return nom; }
    public String getEspece() { return espece; }
    public ClasseHeros getClasse() { return classe; }
    public int getNiveau() { return niveau; }
    public int getXp() { return xp; }
    public int getPvActuels() { return pointsDeVie.actuels(); }
    public int getPvMax() { return pointsDeVie.max(); }
    public int getMagieActuelle() { return pointsDeMagie.actuels(); }
    public int getMagieMax() { return pointsDeMagie.max(); }
    public List<EffetTemporaire> getEffetsActifs() { return List.copyOf(effetsActifs); }

    public int getModificateur(Caracteristique caracteristique) {
        return Contrats.getModificateur(caracteristiques.get(caracteristique));
    }

    public boolean estHorsCombat() {
        return pointsDeVie.estAZero();
    }

    public int soigner(int soin) {
        int pvAvant = getPvActuels();
        pointsDeVie = pointsDeVie.soigner(soin);
        return getPvActuels() - pvAvant;
    }

    public void subirDegats(int degats) {
        pointsDeVie = pointsDeVie.subirDegats(degats);
    }

    public void depenserMagie(int cout) {
        pointsDeMagie = pointsDeMagie.depenser(cout);
    }

    public void ajouterEffet(EffetTemporaire effet) {
        effetsActifs.add(effet);
    }

    public void seReposer() {
        pointsDeVie = pointsDeVie.restaurer();
        pointsDeMagie = pointsDeMagie.restaurer();
        effetsActifs.clear();
    }

    public void gagnerXp(int gain) {
        xp += gain;
    }

    public int monterDeNiveau() {
        int gain = classe.gainPvMaxParNiveau(getModificateur(Caracteristique.CONSTITUTION));
        niveau++;
        pointsDeVie = pointsDeVie.augmenterMax(gain);
        return gain;
    }

    public int classeArmureBase() {
        int modificateurDexterite = getModificateur(Caracteristique.DEXTERITE);
        return armureEquipee()
                .map(armure -> armure.calculerCA(modificateurDexterite))
                .orElse(Armure.CA_SANS_ARMURE + modificateurDexterite);
    }

    public void ajouterObjet(Objet objet) { inventaire.ajouter(objet); }
    public Objet trouverObjet(String objetId) { return inventaire.trouver(objetId); }
    public Objet retirerObjet(String objetId) { return inventaire.retirer(objetId); }
    public void equiper(Equipable equipable) { equipable.equiperSur(inventaire); }
    public Optional<Arme> armeEquipee() { return inventaire.armeEquipee(); }
    public Optional<Armure> armureEquipee() { return inventaire.armureEquipee(); }
    public List<Objet> objets() { return inventaire.objets(); }
    public int nombreObjets() { return inventaire.taille(); }
}
