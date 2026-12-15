package epic.equipment.domain;

import java.util.List;
import java.util.Optional;

public interface EquipmentRepository {

    List<Equipment> findAll();

    Optional<Equipment> findById(EquipmentId id);
}