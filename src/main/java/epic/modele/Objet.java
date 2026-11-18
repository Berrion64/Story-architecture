package epic.modele;

import java.util.Set;

/** Objet : type (arme/armure/potion), nom, propriétés. Champs inutilisés = null. */
public record Objet(String id, String cle, TypeObjet type, String nom,
                    De degats,            // armes
                    Caracteristique carac,// armes : caractéristique du modificateur
                    Integer ca,           // armures : CA de base
                    De soin,              // potions
                    Set<ClasseHeros> classes) {} // null/vide = toutes les classes
