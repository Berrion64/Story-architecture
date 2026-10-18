# Projet-Epic — fusion du moteur de combat, des sorts, de l'inventaire et du domaine des héros

Cette version réunit dans un même projet Java :

- le moteur de combat et ses actions (`combat.domain`);
- les sorts et effets temporaires (`rpg.sort`, `rpg.effet`);
- les règles d'inventaire adaptées du projet de Mahdi;
- le domaine fourni par Ayoub (`com.rpg.domaine.heros`, `com.rpg.domaine.joueur`, `com.rpg.domaine.exception`);
- `HerosParticipant`, un adaptateur qui rend un véritable `com.rpg.domaine.heros.Heros` utilisable comme participant au combat et comme lanceur/cible de sorts;
- les créatures de Carlos (`rpg.creature`) : `Creature`, `Gobelin`, `Orc`, `Troll`, `Attaque` et les stratégies de ciblage;
- `CreatureParticipant`, un adaptateur qui relie les créatures au moteur de combat (PV, CA, initiative, équipe et dégâts).


### Avec IntelliJ IDEA

1. Ouvrir le dossier du projet.
2. Configurer un JDK 21 dans **Project Structure**.
3. Pour vérifier une fonctionnalité, ouvrir la classe de test correspondante dans `src/test/` et exécuter sa méthode `main()` avec **Run**.

Les principaux tests d'intégration sont `TestIntegrationAttaque`, `TestIntegrationHeros`, `TestIntegrationCreatures`, `TestIntegrationInventaire` et `TestIntegrationEffetsJournalRencontres`. Les tests du domaine des héros se trouvent dans `src/test/com/heros/` et celui des joueurs dans `src/test/com/joueur/`.


## Limites connues

- Le domaine reçu contient les classes `Heros`, `Joueur`, `Caracteristiques`, `Classe`, `Espece`, `NomHeros` et les exceptions, mais aucune classe de créature/monstre. Les tests utilisent donc une créature fictive locale uniquement pour tester le moteur; aucune fausse classe de monstre n'est ajoutée au domaine de production.
- La progression/XP, les récompenses, le repos et le journal du domaine E de Mahdi ne sont pas tous reliés à `Heros` dans cette étape.
- Les effets temporaires sont stockés par les adaptateurs et leur cycle est maintenant relié au moteur de tours : application au début du tour, expiration à la fin du tour et saut d'un participant tué par un effet.
- Pour le moteur de combat, envelopper chaque créature dans `new CreatureParticipant(new Gobelin())` (ou `Orc`, `Troll`) avant de la placer dans la liste des participants.
- Quand une créature joue, elle utilise son propre profil `Attaque` et choisit automatiquement une cible adverse selon sa stratégie (`CiblePVMinimum`, `CiblePVMaximum` ou `CibleAleatoire`). Les héros gardent le fonctionnement d'attaque existant.

## Corrections de conformité intégrées (version révisée)

- L'inventaire exposé par `HerosParticipant` est désormais une copie non modifiable. Les ajouts et retraits passent par des opérations contrôlées et le plafond de 10 objets est vérifié à deux niveaux.
- L'équipement d'une arme ou d'une armure vérifie que l'objet appartient à l'inventaire, possède le bon type et est autorisé pour la classe du héros.
- Une attaque principale exécutée par un héros utilise désormais les dés de l'arme équipée, le modificateur de Force ou de Dextérité associé à cette arme et le bonus de maîtrise (+2 aux niveaux 1 à 4, +3 à partir du niveau 5). Le document de règles fourni ne précise explicitement que le bonus de +2 au niveau 1; la progression au niveau 5 reste à confirmer avec l'équipe.
- Les créatures conservent leur profil d'attaque propre; les méthodes de test qui exécutent directement `executerAttaque(...)` conservent leur contrat explicite.

## Limites restant à traiter

Cette révision ne prétend pas finaliser toute l'intégration du projet. Le branchement du journal partagé de la personne E et le lien du suivi des rencontres à l'entité Partie de la personne B doivent encore être réalisés dans la fusion d'équipe. Les endpoints/format JSON nécessitent le contrat et le cadre serveur communs. La classe `Combat` conserve encore plusieurs responsabilités; une extraction graduelle des actions (attaque, sort, potion, équipement) est recommandée après validation des tests.

La compilation de production se fait directement avec `javac` en ciblant Java 21. Les tests autonomes existants peuvent être lancés depuis l’IDE.

## Cycle des tours, effets et contrats transversaux

- `ParticipantAvecEffets` définit les opérations de début/fin de tour et le contrôle de l'étourdissement. `Combat` applique les effets au début du tour actif et diminue leur durée à la fin du tour; un participant tué par un effet de début de tour est sauté, et la fin du combat est vérifiée.
- `Empoisonne` inflige ses dégâts au début du tour de la cible; `Etourdi` consomme l'action principale du prochain tour; `DefenseRenforcee` modifie la CA pendant la durée de l'effet.
- `JournalEvenements` expose le contrat `logEvenement(partieId, message)`. Le constructeur historique de `Combat` continue de fonctionner avec un journal local; l'intégration avec une vraie `Partie` peut injecter un callback via `new Combat(participants, partieId, journal)`.
- `rpg.des.LanceurDeDes` est maintenant le contrat partagé indépendant du moteur; les attaques, potions, sorts et dégâts du poison peuvent recevoir un lanceur déterministe pour les tests. `combat.domain.LanceurDeDes` demeure un alias de compatibilité.
- `GestionRencontres` fournit les trois compositions de rencontre du document de règles et le suivi des rencontres gagnées. Une instance doit appartenir à une seule partie; la classe `Partie` n'étant pas présente dans ce ZIP, le branchement au cycle de vie de la partie reste à effectuer par la personne B.
- Les sorts de Mage (Projectile magique, Boule de feu) et de Clerc (Soin, Bénédiction) sont maintenant soumis à la restriction de classe indiquée dans les règles. Les créatures peuvent recevoir des effets et leurs PV sont plafonnés lors des soins.

## Limites qui dépendent d'autres domaines

- Aucun contrôleur HTTP, routeur d'endpoints ni contrat JSON d'API n'est présent dans le ZIP; les endpoints et le format JSON d'erreur ne peuvent pas être ajoutés correctement sans choisir le cadre serveur et le contrat commun de l'équipe.
- `GestionRencontres` est un composant prêt à relier, pas un remplacement de l'entité `Partie` de la personne B. Il faut appeler `marquerGagnee` uniquement après une victoire confirmée.
- Le contrat de journal partagé est maintenant injectable, mais il faut encore fournir à `Combat` l'implémentation réelle du journal de la personne E lors de la fusion.
- Le calcul de progression, la distribution d'XP, les récompenses et le repos ne sont pas inclus dans le domaine présent; ils doivent être intégrés au domaine de la personne E sans restaurer automatiquement les PV/magie entre combats.


---


## Progression, récompenses et repos (GestionProgression)

La classe `combat.domain.GestionProgression` regroupe les opérations de progression du domaine E :

- `distribuerXP(heros, xpTotal)` répartit l'XP entre les héros, avec les points restants distribués un par un;
- `recupererRecompenses(idRencontre, creaturesVaincues, heros, gestionRencontres)` additionne l'XP des créatures vaincues, attribue l'XP et marque la rencontre comme gagnée pour empêcher une seconde réclamation;
- `effectuerRepos(heros, combatEnCours)` refuse le repos pendant un combat, restaure les PV et la magie et retire les effets temporaires.

Le journal est injecté dans le constructeur : `new GestionProgression(partieId, journal)`. Il peut être `null` si aucun journal n'est branché.

**Règles à confirmer avec l'équipe :** le document de planification exige une progression jusqu'au niveau 5 et une augmentation des PV max, mais ne donne pas les seuils d'XP ni la formule exacte des PV gagnés. Pour rendre l'implémentation utilisable, cette version emploie les seuils classiques de D&D 5e (300, 900, 2 700 et 6 500 XP) et un gain de PV basé sur la moitié du PV de base de la classe, arrondie vers le haut, plus le modificateur de Constitution (minimum 1). La magie maximale ne monte pas de niveau, faute de règle chiffrée dans le document. Ces valeurs doivent être confirmées ou remplacées par les règles décidées par l'équipe.
