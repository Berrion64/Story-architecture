package epic.api.inventaire;

import java.util.List;

public record InventaireResponse(List<ObjetResponse> objets, int taille, int capaciteMax,
                                 String armeEquipeeId, String armureEquipeeId) {}
