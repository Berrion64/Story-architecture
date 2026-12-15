package epic.equipment.application;

import epic.equipment.domain.Equipment;
import epic.equipment.domain.EquipmentId;
import epic.equipment.domain.EquipmentNotFoundException;
import epic.equipment.domain.EquipmentRepository;

public class GetEquipmentByIdUseCase {

    private final EquipmentRepository repository;
    private final EquipmentOutputMapper mapper;

    public GetEquipmentByIdUseCase(
            EquipmentRepository repository,
            EquipmentOutputMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public EquipmentOutput execute(String equipmentId) {
        EquipmentId id = new EquipmentId(equipmentId);

        Equipment equipment = repository.findById(id)
                .orElseThrow(() -> new EquipmentNotFoundException(id));

        return mapper.toOutput(equipment);
    }
}
