package epic.equipment.domain;

import java.util.List;

public interface EquipmentRepository {

    List<Equipment> findAll();
}