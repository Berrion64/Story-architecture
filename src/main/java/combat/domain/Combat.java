package combat.domain;

import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import rpg.sort.Sort;
import rpg.sort.LanceurSort;
import rpg.sort.CibleSort;
import rpg.sort.ProjectileMagique;
import rpg.sort.BouleDeFeu;
import rpg.sort.Soin;
import rpg.sort.Benediction;
import epic.domain.heros.Arme;
import epic.domain.hero.ability.Ability;
import epic.domain.heros.Objet;
import epic.domain.heros.PotionSoin;


public class Combat {

    private final List<Participant> participants;
    private List<Participant> ordreInitiative;
    private final List<String> evenements = new ArrayList<>();
    private final String partieId;
    private final JournalEvenements journalExterne;
    private combat.domain.des.LanceurDeDes lanceurDeDes;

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
        this(participants, "combat-sans-partie", null, new DesAleatoires());
    }

    public Combat(List<Participant> participants, String partieId, JournalEvenements journalExterne) {
        this(participants, partieId, journalExterne, new DesAleatoires());
    }

    public Combat(List<Participant> participants, String partieId, JournalEvenements journalExterne, combat.domain.des.LanceurDeDes lanceurDeDes) {
        if (partieId == null || partieId.isBlank()) {
            throw new IllegalArgumentException("L'identifiant de partie est obligatoire.");
        }
        this.partieId = partieId;
        this.journalExterne = journalExterne;
        if (lanceurDeDes == null) throw new IllegalArgumentException("Le lanceur de dés est obligatoire.");
        this.lanceurDeDes = lanceurDeDes;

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
            preparerTourActif();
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

        Participant actif = getParticipantActif();
        terminerEffetsTour(actif);
        verifierFinCombat();
        if (etat != EtatCombat.EN_COURS) return;

        avancerIndexTour();
        preparerTourActif();
    }

    private void avancerIndexTour() {
        indexTourActif++;
        if (indexTourActif >= ordreInitiative.size()) {
            indexTourActif = 0;
            roundActuel++;
        }
    }

    private void preparerTourActif() {
        int visites = 0;
        while (visites < ordreInitiative.size() && etat == EtatCombat.EN_COURS) {
            Participant candidat = ordreInitiative.get(indexTourActif);
            if (candidat.estCapableDeCombattre()) {
                defensesActives.remove(candidat.getId());
                actionPrincipaleUtilisee = false;
                commencerEffetsTour(candidat);
                verifierFinCombat();
                if (etat != EtatCombat.EN_COURS) return;
                if (candidat.estCapableDeCombattre()) return;
            }
            avancerIndexTour();
            visites++;
        }
        verifierFinCombat();
    }

    private void commencerEffetsTour(Participant participant) {
        if (participant instanceof ParticipantAvecEffets avecEffets) {
            int pvAvant = participant.getPointsDeVieActuels();
            int caAvant = participant.getClasseArmure();
            avecEffets.traiterDebutTourEffets();
            int degatsEffets = Math.max(0, pvAvant - participant.getPointsDeVieActuels());
            if (degatsEffets > 0) {
                logEvenement("Les effets de début de tour infligent " + degatsEffets + " dégâts à " + participant.getNom() + ".");
            }
            if (participant.getClasseArmure() != caAvant) {
                logEvenement("La classe d'armure de " + participant.getNom() + " passe à " + participant.getClasseArmure() + ".");
            }
        }
    }

    private void terminerEffetsTour(Participant participant) {
        if (participant instanceof ParticipantAvecEffets avecEffets) {
            avecEffets.traiterFinTourEffets();
        }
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

    /**
     * Exécute l'attaque H9 contre un autre héros du même combat.
     * Cette exception est volontairement séparée de ATTAQUER : les attaques
     * normales continuent d'interdire les cibles de la même équipe.
     */
    public ResultatAttaque executerAttaqueHerosAllie(String attaquantId, String cibleId) {
        Participant actif = getParticipantActif();
        verifierActionPossible(actif);

        if (!(actif instanceof HerosParticipant herosActif)
                || !actif.getId().equals(attaquantId)) {
            throw new IllegalStateException("Le héros indiqué n'est pas le participant actif.");
        }
        if (cibleId == null || cibleId.isBlank() || cibleId.equals(attaquantId)) {
            throw new IllegalArgumentException("La cible doit être un autre héros.");
        }

        Participant cible = participants.stream()
                .filter(p -> p.getId().equals(cibleId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("La cible ne participe pas à ce combat."));
        if (!(cible instanceof HerosParticipant) || !cible.estCapableDeCombattre()) {
            throw new IllegalArgumentException("La cible doit être un héros capable de combattre.");
        }
        if (!attaqueConfiguree || systemeAttaque == null) {
            throw new IllegalStateException("L'attaque n'est pas configurée.");
        }

        int bonusDefense = defensesActives.contains(cible.getId()) ? 2 : 0;
        ResultatAttaque resultat;
        if (herosActif.getHeros().armeEquipee().isPresent()) {
            Arme arme = herosActif.getHeros().armeEquipee().orElseThrow();
            int modificateurArme = herosActif.getModificateurArmeEquipee();
            resultat = systemeAttaque.attaquer(
                    actif, cible,
                    modificateurArme + herosActif.getBonusMaitrise(),
                    arme.degats().nb(), arme.degats().faces(),
                    modificateurArme + arme.degats().bonus(),
                    bonusDefense, true
            );
        } else {
            int modificateurForce = herosActif.getHeros().getModifier(Ability.STRENGTH);
            resultat = systemeAttaque.attaquer(
                    actif, cible, modificateurForce + herosActif.getBonusMaitrise(),
                    nbDesDegats, facesDegats, modificateurForce + bonusDegats,
                    bonusDefense, true
            );
        }

        actionPrincipaleUtilisee = true;
        logEvenement(actif.getNom() + " attaque le héros allié " + cible.getNom()
                + ". " + resultat.getMessage() + " Dégâts : " + resultat.getDegats() + ".");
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
        this.lanceurDeDes = systemeAttaque.getLanceurDeDes();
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
        if (!actif.estCapableDeCombattre()) {
            throw new IllegalStateException("L'attaquant ne peut plus combattre.");
        }

        verifierActionPossible(actif);

        if (actif instanceof ParticipantAvecEffets avecEffets && avecEffets.estEmpecheDAgir()) {
            actionPrincipaleUtilisee = true;
            String message = actif.getNom() + " est étourdi et perd son action principale.";
            logEvenement(message);
            return new ResultatAction(false, message, 0);
        }

        switch (action.getType()) {


            case ATTAQUER:
                Participant cible = null;

                if (actif instanceof CreatureParticipant creatureActif) {
                    if (systemeAttaque == null) {
                        throw new IllegalStateException("Le système d'attaque n'est pas configuré.");
                    }
                    if (action.getCibleId() != null) {
                        for (Participant participant : participants) {
                            if (participant.getId().equals(action.getCibleId())) {
                                cible = participant;
                                break;
                            }
                        }
                    } else {
                        java.util.List<rpg.creature.CibleCombat> cibles = participants.stream()
                                .filter(p -> p.getEquipe() != actif.getEquipe())
                                .map(p -> (rpg.creature.CibleCombat) p)
                                .toList();
                        rpg.creature.CibleCombat cibleChoisie = creatureActif.getCreature().choisirCible(cibles);
                        if (cibleChoisie instanceof Participant participantChoisi) {
                            cible = participantChoisi;
                        }
                    }
                    if (cible == null) {
                        throw new IllegalArgumentException("La créature n'a trouvé aucune cible valide.");
                    }
                    rpg.creature.Attaque attaqueCreature = creatureActif.getCreature().getAttaque();
                    return executerAttaque(cible, systemeAttaque, attaqueCreature.getBonusAttaque(),
                            attaqueCreature.getNombreDes(), attaqueCreature.getFacesDe(),
                            attaqueCreature.getBonusDegats());
                }

                if (!attaqueConfiguree && !degatsFixesConfigures) {
                    throw new IllegalStateException("L'attaque n'est pas configurée.");
                }

                for (Participant participant : participants) {
                    if (participant.getId().equals(action.getCibleId())) {
                        cible = participant;
                        break;
                    }
                }

                if (cible == null) {
                    throw new IllegalArgumentException("La cible n'existe pas dans ce combat.");
                }
                if (cible.getEquipe() == actif.getEquipe()) {
                    throw new IllegalArgumentException("La cible doit appartenir à l'équipe adverse.");
                }
                if (!cible.estCapableDeCombattre()) {
                    throw new IllegalArgumentException("La cible ne peut plus combattre.");
                }

                if (degatsFixesConfigures) {
                    return executerAttaqueDegatsFixes(cible, systemeAttaque, bonusAttaque, degatsFixes);
                }

                if (actif instanceof HerosParticipant heros
                        && heros.getHeros().armeEquipee().isPresent()) {

                    Arme arme = heros.getHeros()
                            .armeEquipee()
                            .orElseThrow();

                    int modificateurArme =
                            heros.getModificateurArmeEquipee();

                    int bonusAttaqueHeros =
                            modificateurArme + heros.getBonusMaitrise();

                    return executerAttaque(
                            cible,
                            systemeAttaque,
                            bonusAttaqueHeros,
                            arme.degats().nb(),
                            arme.degats().faces(),
                            modificateurArme + arme.degats().bonus()
                    );
                }

                return executerAttaque(cible, systemeAttaque, bonusAttaque, nbDesDegats, facesDegats, bonusDegats);

            case DEFENDRE:
                defendre();

                return new ResultatAction(true, "Le participant se défend.", 2);

            case SORT:
                return executerSort(actif, action);

            case POTION:
                return executerPotion(actif, action);

            case CHANGER_ARME:
                return changerArme(actif, action);

            default:
                throw new IllegalArgumentException("Type d'action inconnu.");
        }
    }


    private ResultatAction executerPotion(
            Participant participant,
            ActionCombat action
    ) {
        verifierActionPossible(participant);

        if (!(participant instanceof ParticipantAvecInventaire heros)) {
            throw new IllegalArgumentException(
                    "Ce participant ne prend pas en charge l'inventaire."
            );
        }

        Objet objet = GestionInventaire.trouver(
                heros,
                action.getCibleId()
        );

        if (!(objet instanceof PotionSoin potion)) {
            return new ResultatAction(
                    false,
                    "« " + objet.nom() + " » n'est pas une potion.",
                    0
            );
        }

        int totalSoin = Math.max(
                0,
                lanceurDeDes.roll(
                        potion.soin().nb(),
                        potion.soin().faces(),
                        potion.soin().bonus()
                )
        );

        int pvAvant = heros.getPointsDeVieActuels();

        heros.recevoirSoins(totalSoin);

        int pvSoignes = Math.max(
                0,
                heros.getPointsDeVieActuels() - pvAvant
        );

        GestionInventaire.retirer(heros, potion);

        actionPrincipaleUtilisee = true;

        String message = participant.getNom()
                + " utilise " + potion.nom()
                + " et récupère " + pvSoignes + " PV.";

        logEvenement(message);

        return new ResultatAction(true, message, pvSoignes);
    }

    private ResultatAction changerArme(
            Participant participant,
            ActionCombat action
    ) {
        verifierActionPossible(participant);

        if (!(participant instanceof ParticipantAvecInventaire heros)) {
            throw new IllegalArgumentException(
                    "Ce participant ne prend pas en charge l'inventaire."
            );
        }

        Objet objet = GestionInventaire.trouver(
                heros,
                action.getCibleId()
        );

        if (!(objet instanceof Arme arme)) {
            return new ResultatAction(
                    false,
                    "« " + objet.nom() + " » n'est pas une arme.",
                    0
            );
        }

        heros.setArmeEquipeeId(arme.id());

        nbDesDegats = arme.degats().nb();
        facesDegats = arme.degats().faces();

        if (systemeAttaque == null) {
            systemeAttaque = new SystemeAttaque(lanceurDeDes);
        }

        attaqueConfiguree = true;
        degatsFixesConfigures = false;
        actionPrincipaleUtilisee = true;

        String message = participant.getNom()
                + " équipe " + arme.nom() + ".";

        logEvenement(message);

        return new ResultatAction(true, message, 0);
    }

    private void verifierActionPossible(Participant participant) {
        if (etat != EtatCombat.EN_COURS) throw new IllegalStateException("Le combat est terminé.");
        if (ordreInitiative.isEmpty()) throw new IllegalStateException("L'ordre d'initiative n'a pas été initialisé.");
        if (actionPrincipaleUtilisee) throw new IllegalStateException("L'action principale a déjà été utilisée ce tour-ci.");
        if (!participant.estCapableDeCombattre()) throw new IllegalStateException("Ce participant ne peut plus combattre.");
    }

    private ResultatAction executerSort(Participant lanceurParticipant, ActionCombat action) {
        if (etat != EtatCombat.EN_COURS) {
            throw new IllegalStateException("Le combat est terminé.");
        }
        if (ordreInitiative.isEmpty()) {
            throw new IllegalStateException("L'ordre d'initiative n'a pas été initialisé.");
        }
        if (actionPrincipaleUtilisee) {
            throw new IllegalStateException("L'action principale a déjà été utilisée ce tour-ci.");
        }
        if (!lanceurParticipant.estCapableDeCombattre()) {
            throw new IllegalStateException("Ce participant ne peut plus combattre.");
        }
        if (!(lanceurParticipant instanceof LanceurSort)) {
            throw new IllegalArgumentException("Ce participant ne peut pas lancer de sorts.");
        }
        if (action.getNomSort() == null || action.getNomSort().isBlank()) {
            throw new IllegalArgumentException("Le nom du sort est obligatoire.");
        }

        String nomNormalise = action.getNomSort().trim().toLowerCase();
        String classe = lanceurParticipant instanceof HerosParticipant hp
                ? hp.getClassePersonnage().toLowerCase() : "";
        boolean sortMage = nomNormalise.equals("projectile magique") || nomNormalise.equals("boule de feu");
        boolean sortClerc = nomNormalise.equals("soin") || nomNormalise.equals("bénédiction") || nomNormalise.equals("benediction");
        if (sortMage && !classe.equals("mage")) {
            return new ResultatAction(false, "Seul un Mage peut lancer ce sort.", 0);
        }
        if (sortClerc && !classe.equals("clerc")) {
            return new ResultatAction(false, "Seul un Clerc peut lancer ce sort.", 0);
        }

        Sort sort;
        switch (nomNormalise) {
            case "projectile magique":
                sort = new ProjectileMagique(lanceurDeDes);
                break;
            case "boule de feu":
                sort = new BouleDeFeu(lanceurDeDes);
                break;
            case "soin":
                sort = new Soin(lanceurDeDes);
                break;
            case "bénédiction":
            case "benediction":
                sort = new Benediction(lanceurDeDes);
                break;
            default:
                return new ResultatAction(false, "Sort inconnu : " + action.getNomSort(), 0);
        }

        List<Participant> participantsCibles = new ArrayList<>();
        String nomSort = sort.getNom();

        if (sort instanceof BouleDeFeu) {
            for (Participant p : participants) {
                if (p.getEquipe() == EquipeCombat.CREATURES && p.estCapableDeCombattre()) {
                    participantsCibles.add(p);
                }
            }
        } else if (sort instanceof Benediction) {
            for (Participant p : participants) {
                if (p.getEquipe() == EquipeCombat.HEROS && p.estCapableDeCombattre()) {
                    participantsCibles.add(p);
                }
            }
        } else {
            List<String> ids = action.getCiblesIds();
            if (ids.isEmpty() && action.getCibleId() != null) {
                ids = List.of(action.getCibleId());
            }
            if (ids.size() != 1) {
                return new ResultatAction(false, nomSort + " doit avoir exactement une cible.", 0);
            }
            Participant cible = null;
            for (Participant p : participants) {
                if (p.getId().equals(ids.get(0))) {
                    cible = p;
                    break;
                }
            }
            if (cible == null) {
                return new ResultatAction(false, "La cible n'existe pas dans ce combat.", 0);
            }
            if (sort instanceof ProjectileMagique && cible.getEquipe() != EquipeCombat.CREATURES) {
                return new ResultatAction(false, "Projectile magique doit cibler un ennemi.", 0);
            }
            if (sort instanceof Soin && cible.getEquipe() != EquipeCombat.HEROS) {
                return new ResultatAction(false, "Soin doit cibler un héros.", 0);
            }
            participantsCibles.add(cible);
        }

        if (participantsCibles.isEmpty()) {
            return new ResultatAction(false, "Aucune cible valide pour ce sort.", 0);
        }

        List<CibleSort> ciblesSort = new ArrayList<>();
        for (Participant p : participantsCibles) {
            if (!(p instanceof CibleSort)) {
                throw new IllegalArgumentException("Le participant " + p.getNom()
                        + " doit implémenter CibleSort pour recevoir un sort.");
            }
            ciblesSort.add((CibleSort) p);
        }

        LanceurSort lanceur = (LanceurSort) lanceurParticipant;
        boolean lance = sort.lancer(lanceur, ciblesSort);
        if (!lance) {
            return new ResultatAction(false,
                    "Sort refusé : cible invalide ou magie insuffisante.", 0);
        }

        actionPrincipaleUtilisee = true;
        logEvenement(lanceurParticipant.getNom() + " lance " + nomSort + ".");
        verifierFinCombat();
        return new ResultatAction(true, lanceurParticipant.getNom() + " lance " + nomSort + ".",
                sort.getCoutMagie());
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
        this.lanceurDeDes = systemeAttaque.getLanceurDeDes();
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
        if (journalExterne != null) {
            journalExterne.logEvenement(partieId, message);
        }
    }

    public String getPartieId() { return partieId; }

    public List<String> getEvenements() {
        return List.copyOf(evenements);
    }


}