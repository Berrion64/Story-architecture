package epic.equipment;

import epic.equipment.api.EquipmentResource;
import epic.equipment.api.EquipmentResponseMapper;
import epic.equipment.application.EquipmentOutputMapper;
import epic.equipment.application.GetEquipmentCatalogUseCase;
import epic.equipment.domain.EquipmentRepository;
import epic.equipment.infrastructure.InMemoryEquipmentRepository;

import org.glassfish.jersey.server.ResourceConfig;

public class EquipmentInstaller {

    public void install(ResourceConfig resourceConfig) {
        EquipmentRepository repository =
                new InMemoryEquipmentRepository();

        EquipmentOutputMapper outputMapper =
                new EquipmentOutputMapper();

        GetEquipmentCatalogUseCase getEquipmentCatalogUseCase =
                new GetEquipmentCatalogUseCase(
                        repository,
                        outputMapper
                );

        resourceConfig.register(
                new EquipmentResource(
                        getEquipmentCatalogUseCase,
                        new EquipmentResponseMapper()
                )
        );
    }
}
