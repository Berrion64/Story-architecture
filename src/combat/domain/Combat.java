package combat.domain;

import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;


public class Combat {

    private final List<Participant> participants;
    private List<Participant> ordreInitiative;
    private final List<String> evenements = new ArrayList<>();

    private int roundActuel;
    private int indexTourActif;
    private EtatCombat etat;
    private EquipeCombat equipeGagnante;
    private boolean actionPrincipaleUtilisee = false;
    private final Set<String> defensesActives = new HashSet<>();

    private SystemeAttaque systemeAttaque;
    private int bonusAttaque;
    private int nbDesDegats;
    private int facesDegats;
    private int bonusDegats;
    private boolean attaqueConfiguree = false;

    private boolean degatsFixesConfigures = false;
    private int degatsFixes;

    public Combat(List<Participant> participants) {

        if (participants == null || participants.isEmpty()) {
            throw new IllegalArgumentException("Le combat doit avoir des participants.");
        }

        Set<String> identifiants = new HashSet<>();

        for (Participant participant : participants) {
            if (participant == null) {
                throw new IllegalArgumentException("Un participant ne peut pas être null.");
            }

            if (participant.getId() == null || participant.getId().isBlank()) {
                throw new IllegalArgumentException("Chaque participant doit avoir un identifiant.");
            }

            if (!identifiants.add(participant.getId())) {
                throw new IllegalArgumentException("Les identifiants des participants doivent être uniques.");
            }

            if (participant.getEquipe() == null) {
                throw new IllegalArgumentException("Chaque participant doit appartenir à une équipe.");
            }
        }

        this.participants = new ArrayList<>(participants);
        this.ordreInitiative = new ArrayList<>();

        this.roundActuel = 1;
        this.indexTourActif = 0;
        this.etat = EtatCombat.EN_COURS;
    }


    public List<Participant> getParticipants() {
        return List.copyOf(participants);
    }

    public List<Participant> getOrdreInitiative() {
        return List.copyOf(ordreInitiative);
    }

    public int getRoundActuel() {
        return roundActuel;
    }

    public int getIndexTourActif() {
        return indexTourActif;
    }

    public EtatCombat getEtat() {
        return etat;
    }

    public void initialiserOrdreInitiative(CalculateurInitiative calculateur) {

        if (etat != EtatCombat.EN_COURS) {
            throw new IllegalStateException("Le combat n'est pas en cours.");
        }

        if (participants.isEmpty()) {
            throw new IllegalStateException("Le combat doit avoir des participants.");
        }

        if (!ordreInitiative.isEmpty()) {
            throw new IllegalStateException("L'initiative a déjà été calculée.");
        }

        if (calculateur == null) {
            throw new IllegalArgumentException("Le calculateur d'initiative est obligatoire.");
        }

        List<Participant> ordreCalcule = calculateur.calculerOrdre(List.copyOf(participants));

        if (ordreCalcule == null || ordreCalcule.size() != participants.size()) {
            throw new IllegalStateException("L'ordre d'initiative doit contenir tous les participants.");
        }

        Set<String> identifiantsOrdre = new HashSet<>();

        for (Participant participant : ordreCalcule) {
            if (participant == null || !participants.stream().anyMatch(p -> p.getId().equals(participant.getId())) || !identifiantsOrdre.add(participant.getId())) {
                throw new IllegalStateException("L'ordre d'initiative contient un participant invalide ou en double.");
            }
        }

        ordreInitiative = new ArrayList<>(ordreCalcule);
        indexTourActif = 0;

        verifierFinCombat();

        if (etat == EtatCombat.EN_COURS) {
            while (!ordreInitiative.get(indexTourActif).estCapableDeCombattre()) {
                indexTourActif++;
            }
        }

    }


    public void verifierFinCombat() {
        if (etat == EtatCombat.TERMINE) {
            return;
        }

        boolean herosVivants = false;
        boolean creaturesVivantes = false;

        for (Participant p : participants) {
            if (!p.estCapableDeCombattre()) {
                continue;
            }

            if (p.getEquipe() == EquipeCombat.HEROS) {
                herosVivants = true;
            } else if (p.getEquipe() == EquipeCombat.CREATURES) {
                creaturesVivantes = true;
            }
        }

        if (!herosVivants && !creaturesVivantes) {
            etat = EtatCombat.TERMINE;
            equipeGagnante = null;
            logEvenement("Le combat se termine sans vainqueur.");

        } else if (!herosVivants) {
            etat = EtatCombat.TERMINE;
            equipeGagnante = EquipeCombat.CREATURES;
            logEvenement("Victoire de l'équipe des créatures.");

        } else if (!creaturesVivantes) {
            etat = EtatCombat.TERMINE;
            equipeGagnante = EquipeCombat.HEROS;
            logEvenement("Victoire de l'équipe des héros.");
        }
    }


    public EquipeCombat getEquipeGagnante() {

        return equipeGagnante;
    }


    public Participant getParticipantActif() {
        if (etat != EtatCombat.EN_COURS) {
            throw new IllegalStateException("Le combat est terminé.");
        }

        if (ordreInitiative.isEmpty()) {
            throw new IllegalStateException("L'ordre d'initiative n'a pas été initialisé.");
        }

        return ordreInitiative.get(indexTourActif);
    }


    public void passerAuTourSuivant() {
        if (etat != EtatCombat.EN_COURS) {
            throw new IllegalStateException("Le combat est terminé.");
        }

        if (ordreInitiative.isEmpty()) {
            throw new IllegalStateException("L'ordre d'initiative n'a pas été initialisé.");
        }


        verifierFinCombat();

        if (etat != EtatCombat.EN_COURS) {
            return;
        }

        int nombreParticipants = ordreInitiative.size();


        for (int i = 0; i < nombreParticipants; i++) {
            indexTourActif++;

            if (indexTourActif >= nombreParticipants) {
                indexTourActif = 0;
                roundActuel++;
            }

            Participant candidat = ordreInitiative.get(indexTourActif);

            if (candidat.estCapableDeCombattre()) {
                defensesActives.remove(candidat.getId());
                actionPrincipaleUtilisee = false;
                return;
            }
        }

        verifierFinCombat();


    }


    public ResultatAttaque executerAttaque(Participant cible, SystemeAttaque systeme, int bonusAttaque, int nbDesDegats, int facesDegats, int bonusDegats) {

        if (etat != EtatCombat.EN_COURS) {
            throw new IllegalStateException("Le combat est terminé.");
        }

        if (ordreInitiative.isEmpty()) {
            throw new IllegalStateException("L'ordre d'initiative n'a pas été initialisé.");
        }

        if (actionPrincipaleUtilisee) {
            throw new IllegalStateException("L'action principale a déjà été utilisée ce tour-ci.");
        }

        if (cible == null || systeme == null) {
            throw new IllegalArgumentException("La cible et le système d'attaque sont obligatoires.");
        }

        Participant attaquant = getParticipantActif();


        Participant cibleDuCombat = null;

        for (Participant participant : participants) {
            if (participant.getId().equals(cible.getId())) {
                cibleDuCombat = participant;
                break;
            }
        }

        if (cibleDuCombat == null) {
            throw new IllegalArgumentException("La cible ne participe pas à ce combat.");
        }


        int bonusDefense = defensesActives.contains(cibleDuCombat.getId()) ? 2 : 0;


        ResultatAttaque resultat = systeme.attaquer(attaquant, cibleDuCombat, bonusAttaque, nbDesDegats, facesDegats, bonusDegats, bonusDefense);

        logEvenement(attaquant.getNom() + " attaque " + cibleDuCombat.getNom() + ". " + resultat.getMessage() + " Dégâts : " + resultat.getDegats() + ".");

        actionPrincipaleUtilisee = true;
        verifierFinCombat();
        return resultat;

    }

    public void defendre() {
        if (etat != EtatCombat.EN_COURS) {
            throw new IllegalStateException("Le combat est terminé.");
        }

        if (ordreInitiative.isEmpty()) {
            throw new IllegalStateException("L'ordre d'initiative n'a pas été initialisé.");
        }

        if (actionPrincipaleUtilisee) {
            throw new IllegalStateException("L'action principale a déjà été utilisée ce tour-ci.");
        }

        Participant actif = getParticipantActif();

        if (!actif.estCapableDeCombattre()) {
            throw new IllegalStateException("Ce participant ne peut plus combattre.");
        }

        logEvenement(getParticipantActif().getNom() + " se défend. " + "Sa classe d'armure augmente de 2 jusqu'à son prochain tour.");

        defensesActives.add(actif.getId());
        actionPrincipaleUtilisee = true;
    }


    public void configurerAttaque(SystemeAttaque systemeAttaque, int bonusAttaque, int nbDesDegats, int facesDegats, int bonusDegats) {

        if (systemeAttaque == null) {
            throw new IllegalArgumentException("Le système d'attaque est obligatoire.");
        }

        if (nbDesDegats < 1 || facesDegats < 1) {
            throw new IllegalArgumentException("Les paramètres des dés sont invalides.");
        }

        this.systemeAttaque = systemeAttaque;
        this.bonusAttaque = bonusAttaque;
        this.nbDesDegats = nbDesDegats;
        this.facesDegats = facesDegats;
        this.bonusDegats = bonusDegats;
        this.attaqueConfiguree = true;
        this.degatsFixesConfigures = false;
    }

    public ResultatAction executerActionPrincipale(String participantId, ActionCombat action) {


        if (participantId == null || participantId.isBlank()) {
            throw new IllegalArgumentException("L'identifiant du participant est obligatoire.");
        }

        if (action == null) {
            throw new IllegalArgumentException("L'action est obligatoire.");
        }

        Participant actif = getParticipantActif();

        if (!actif.getId().equals(participantId)) {
            throw new IllegalArgumentException("Ce n'est pas le tour de ce participant.");
        }

        switch (action.getType()) {


            case ATTAQUER:
                if (!attaqueConfiguree && !degatsFixesConfigures) {
                    throw new IllegalStateException("L'attaque n'est pas configurée.");
                }


                Participant cible = null;

                for (Participant participant : participants) {
                    if (participant.getId().equals(action.getCibleId())) {
                        cible = participant;
                        break;
                    }
                }

                if (cible == null) {
                    throw new IllegalArgumentException("La cible n'existe pas dans ce combat.");
                }

                if (degatsFixesConfigures) {
                    return executerAttaqueDegatsFixes(cible, systemeAttaque, bonusAttaque, degatsFixes);
                }

                return executerAttaque(cible, systemeAttaque, bonusAttaque, nbDesDegats, facesDegats, bonusDegats);

            case DEFENDRE:
                defendre();

                return new ResultatAction(true, "Le participant se défend.", 2);

            case SORT:
            case POTION:
            case CHANGER_ARME:
                throw new UnsupportedOperationException("Cette action n'est pas encore intégrée au moteur.");

            default:
                throw new IllegalArgumentException("Type d'action inconnu.");
        }
    }


    public ResultatAttaque executerAttaqueDegatsFixes(Participant cible, SystemeAttaque systeme, int bonusAttaque, int degatsFixes) {

        if (etat != EtatCombat.EN_COURS) {
            throw new IllegalStateException("Le combat est terminé.");
        }

        if (ordreInitiative.isEmpty()) {
            throw new IllegalStateException("L'ordre d'initiative n'a pas été initialisé.");
        }

        if (actionPrincipaleUtilisee) {
            throw new IllegalStateException("L'action principale a déjà été utilisée ce tour-ci.");
        }

        if (cible == null || systeme == null) {
            throw new IllegalArgumentException("La cible et le système d'attaque sont obligatoires.");
        }

        Participant attaquant = getParticipantActif();

        Participant cibleDuCombat = null;

        for (Participant participant : participants) {
            if (participant.getId().equals(cible.getId())) {
                cibleDuCombat = participant;
                break;
            }
        }

        if (cibleDuCombat == null) {
            throw new IllegalArgumentException("La cible ne participe pas à ce combat.");
        }

        int bonusDefense = defensesActives.contains(cibleDuCombat.getId()) ? 2 : 0;


        ResultatAttaque resultat = systeme.attaquerDegatsFixes(attaquant, cibleDuCombat, bonusAttaque, degatsFixes, bonusDefense);

        logEvenement(attaquant.getNom() + " attaque " + cibleDuCombat.getNom() + ". " + resultat.getMessage() + " Dégâts : " + resultat.getDegats() + ".");

        actionPrincipaleUtilisee = true;
        verifierFinCombat();
        return resultat;

    }


    public void configurerAttaqueDegatsFixes(SystemeAttaque systemeAttaque, int bonusAttaque, int degatsFixes) {

        if (systemeAttaque == null) {
            throw new IllegalArgumentException("Le système d'attaque est obligatoire.");
        }

        if (degatsFixes < 0) {
            throw new IllegalArgumentException("Les dégâts fixes ne peuvent pas être négatifs.");
        }

        this.systemeAttaque = systemeAttaque;
        this.bonusAttaque = bonusAttaque;
        this.degatsFixes = degatsFixes;
        this.degatsFixesConfigures = true;
        this.attaqueConfiguree = false;
    }

    private void logEvenement(String message) {
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Le message de l'événement est obligatoire.");
        }

        evenements.add(message);
    }

    public List<String> getEvenements() {
        return List.copyOf(evenements);
    }


}