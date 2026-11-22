package epic.modele;

/** Effet temporaire actif sur un héros (§13 : Empoisonné, Étourdi, Défense renforcée…). Mock : C/D le précisent. */
public record EffetTemporaire(String type, int dureeRestante, int valeur) {}
