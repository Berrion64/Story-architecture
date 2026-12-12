package epic.equipment.application;

import epic.equipment.domain.EquipmentRepository;

import java.util.List;

public class GetEquipmentCatalogUseCase {

    private final EquipmentRepository repository;
    private final EquipmentOutputMapper mapper;

    public GetEquipmentCatalogUseCase(
            EquipmentRepository repository,
            EquipmentOutputMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<EquipmentOutput> execute() {
        return repository.findAll().stream()
                .map(mapper::toOutput)
                .toList();
    }
}
