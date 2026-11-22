package epic.recompenses;

import epic.modele.Objet;

/** Objet obtenu à la fin d'une rencontre, en attente d'être attribué à un héros par les joueurs (§15 du PDF). */
public record ButinEnAttente(String id, Objet objet) {}
